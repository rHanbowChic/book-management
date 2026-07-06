package fyi.ect.book.service.impl;

import fyi.ect.book.pojo.Book;
import fyi.ect.book.pojo.Record;
import fyi.ect.book.pojo.User;
import fyi.ect.common.login.UserTypeEnum;
import fyi.ect.book.service.*;
import fyi.ect.common.exception.MyCustomException;
import fyi.ect.common.result.ResponseStatusEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class ApplicationServiceTest {

    @InjectMocks
    private ApplicationServiceImpl applicationService;

    @Mock
    private BookService bookService;
    @Mock
    private UserService userService;
    @Mock
    private RecordService recordService;
    @Mock
    private TicketService ticketService;

    @Test
    void testBorrowBook_UserIsNull_ThrowsUserNotEligibleException() {

        when(userService.getUserById(1)).thenReturn(null);

        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            applicationService.borrowBook(1, 1, 30);
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.LOAN_USER_NOT_ELIGIBLE, status);

        verify(userService).getUserById(1);

    }

    @Test
    void testBorrowBook_UserDoNotExists_throwsUserNotEligibleException() {
        User user = new User(
                1,
                "user001",
                "$2a$10$xoxZDaM51nvcl7CUhRhmGe5ehc40/dFpouyPZka3oJnLnpVims7GG",
                UserTypeEnum.ADMIN,
                true
        );

        when(userService.getUserById(1)).thenReturn(user);
        when(userService.userExists(user)).thenReturn(false);

        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            applicationService.borrowBook(1, 1, 30);
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.LOAN_USER_NOT_ELIGIBLE, status);
    }

    @Test
    void testBorrowBook_BookIsNull_ThrowsBookNotAvailableException() {
        User user = new User(
                1,
                "user001",
                "$2a$10$xoxZDaM51nvcl7CUhRhmGe5ehc40/dFpouyPZka3oJnLnpVims7GG",
                UserTypeEnum.ADMIN,
                true
        );

        when(userService.userExists(user)).thenReturn(true);
        when(userService.getUserById(1)).thenReturn(user);
        when(bookService.getBookById(1)).thenReturn(null);

        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            applicationService.borrowBook(1, 1, 30);
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.LOAN_BOOK_NOT_AVAILABLE, status);

        verify(bookService).getBookById(1);
    }

    @Test
    void testBorrowBook_BookDoNotExists_ThrowsBookNotAvailableException() {
        User user = new User(
                1,
                "user001",
                "$2a$10$xoxZDaM51nvcl7CUhRhmGe5ehc40/dFpouyPZka3oJnLnpVims7GG",
                UserTypeEnum.ADMIN,
                true
        );
        Book book = new Book(
                1,
                "水浒传",
                "施耐庵",
                25,
                20

        );

        when(userService.userExists(user)).thenReturn(true);
        when(userService.getUserById(1)).thenReturn(user);
        when(bookService.bookExists(book)).thenReturn(false);
        when(bookService.getBookById(1)).thenReturn(book);

        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            applicationService.borrowBook(1, 1, 0);
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.LOAN_BOOK_NOT_AVAILABLE, status);
    }

    @Test
    void testBorrowBook_DaysIsZero_ThrowsDateException() {
        User user = new User(
                1,
                "user001",
                "$2a$10$xoxZDaM51nvcl7CUhRhmGe5ehc40/dFpouyPZka3oJnLnpVims7GG",
                UserTypeEnum.ADMIN,
                true
        );
        Book book = new Book(
                1,
                "水浒传",
                "施耐庵",
                25,
                20

        );

        when(userService.userExists(user)).thenReturn(true);
        when(userService.getUserById(1)).thenReturn(user);
        when(bookService.bookExists(book)).thenReturn(true);
        when(bookService.getBookById(1)).thenReturn(book);

        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> {
            applicationService.borrowBook(1, 1, 0);
        }).getResponseStatus();
        assertEquals(ResponseStatusEnum.LOAN_DATE_ERROR, status);

    }

    @Test
    void testBorrowBook_HappyPath_ReturnsTrue() {
        User user = new User(
                1,
                "user001",
                "$2a$10$xoxZDaM51nvcl7CUhRhmGe5ehc40/dFpouyPZka3oJnLnpVims7GG",
                UserTypeEnum.ADMIN,
                true
        );
        Book book = new Book(
                1,
                "水浒传",
                "施耐庵",
                25,
                20

        );

        when(userService.userExists(user)).thenReturn(true);
        when(userService.getUserById(1)).thenReturn(user);
        when(bookService.bookExists(book)).thenReturn(true);
        when(bookService.getBookById(1)).thenReturn(book);

        assertTrue(
            applicationService.borrowBook(1, 1, 30)
        );
        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        ArgumentCaptor<Record> recordCaptor = ArgumentCaptor.forClass(Record.class);
        verify(bookService).saveBook(bookCaptor.capture());
        assertEquals(19, bookCaptor.getValue().getAvailableCopies());
        verify(recordService).saveRecord(recordCaptor.capture());
        assertEquals(1, recordCaptor.getValue().getUid());
        assertEquals(1, recordCaptor.getValue().getBid());
    }

    @Test
    void testReturnBook_RecordIsNull_ThrowsRecordException() {

        when(recordService.getRecordById(1)).thenReturn(null);

        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> applicationService.returnBook(1)).getResponseStatus();
        assertEquals(ResponseStatusEnum.LOAN_RECORD_ERROR, status);

        verify(recordService).getRecordById(1);

    }

    @Test
    void testReturnBook_RecordHaveBeenReturned_ThrowsRecordException() {
        Record record = new Record(
                1,
                1,
                1,
                new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis())
        );

        when(recordService.getRecordById(1)).thenReturn(record);

        ResponseStatusEnum status = assertThrows(MyCustomException.class, () -> applicationService.returnBook(1)).getResponseStatus();
        assertEquals(ResponseStatusEnum.LOAN_RECORD_ERROR, status);
        verify(recordService).getRecordById(1);
    }

    @Test
    void testReturnBook_RecordOverdue_ReturnsTrue() {
        Record record = new Record(
                1,
                1,
                1,
                new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() - 24L*60*60*1000),
                null
        );
        Book book = new Book(
                1,
                "水浒传",
                "施耐庵",
                25,
                20

        );

        when(recordService.getRecordById(1)).thenReturn(record);
        when(bookService.getBookById(1)).thenReturn(book);
        when(bookService.bookExists(book)).thenReturn(true);

        assertTrue(applicationService.returnBook(1));

        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        ArgumentCaptor<Record> recordCaptor = ArgumentCaptor.forClass(Record.class);
        ArgumentCaptor<Integer> uidCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> ridCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<BigDecimal> amountCaptor = ArgumentCaptor.forClass(BigDecimal.class);

        verify(bookService).saveBook(bookCaptor.capture());
        assertEquals(21, bookCaptor.getValue().getAvailableCopies());

        verify(recordService).saveRecord(recordCaptor.capture());
        assertNotNull(recordCaptor.getValue().getReturnDate());

        verify(ticketService).addTicket(uidCaptor.capture(), ridCaptor.capture(),
                anyString(), amountCaptor.capture(), anyString());
        assertEquals(0,
                new BigDecimal("50").compareTo(amountCaptor.getValue())
        );
        assertEquals(1, uidCaptor.getValue());
        assertEquals(1, ridCaptor.getValue());
    }

    @Test
    void testReturnBook_HappyPath_ReturnsTrue() {
        Record record = new Record(
                1,
                1,
                1,
                new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() + 24L*60*60*1000),
                null
        );
        Book book = new Book(
                1,
                "水浒传",
                "施耐庵",
                25,
                20

        );

        when(recordService.getRecordById(1)).thenReturn(record);
        when(bookService.getBookById(1)).thenReturn(book);
        when(bookService.bookExists(book)).thenReturn(true);

        assertTrue(applicationService.returnBook(1));

        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        ArgumentCaptor<Record> recordCaptor = ArgumentCaptor.forClass(Record.class);

        verify(bookService).saveBook(bookCaptor.capture());
        assertEquals(21, bookCaptor.getValue().getAvailableCopies());

        verify(recordService).saveRecord(recordCaptor.capture());
        assertNotNull(recordCaptor.getValue().getReturnDate());


    }

    @Test
    void testReturnBook_WithTicket_HappyPath_ReturnsTrue() {
        Record record = new Record(
                1,
                1,
                1,
                new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() + 24L*60*60*1000),
                null
        );
        Book book = new Book(
                1,
                "水浒传",
                "施耐庵",
                25,
                20

        );

        when(recordService.getRecordById(1)).thenReturn(record);
        when(bookService.getBookById(1)).thenReturn(book);
        when(bookService.bookExists(book)).thenReturn(true);

        assertTrue(applicationService.returnBook(1, "书籍有脏污", "100"));

        ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
        ArgumentCaptor<Record> recordCaptor = ArgumentCaptor.forClass(Record.class);
        ArgumentCaptor<Integer> uidCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> ridCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<BigDecimal> amountCaptor = ArgumentCaptor.forClass(BigDecimal.class);
        ArgumentCaptor<String> descCaptor = ArgumentCaptor.forClass(String.class);

        verify(bookService).saveBook(bookCaptor.capture());
        assertEquals(21, bookCaptor.getValue().getAvailableCopies());
        verify(recordService).saveRecord(recordCaptor.capture());
        assertNotNull(recordCaptor.getValue().getReturnDate());

        verify(ticketService).addTicket(uidCaptor.capture(), ridCaptor.capture(),
                descCaptor.capture(), amountCaptor.capture(), anyString());
        assertEquals(0,
                new BigDecimal("100").compareTo(amountCaptor.getValue()));
        assertEquals(1, uidCaptor.getValue());
        assertEquals(1, ridCaptor.getValue());
        assertEquals("书籍有脏污", descCaptor.getValue());
    }

    @Test
    void testRenewBorrow_RecordIsNull_ThrowsRecordException() {
        when(recordService.getRecordById(1)).thenReturn(null);

        ResponseStatusEnum status = assertThrows(MyCustomException.class,
                () -> applicationService.renewBorrow(1, 30)).getResponseStatus();
        assertEquals(ResponseStatusEnum.LOAN_RECORD_ERROR, status);

        verify(recordService).getRecordById(1);
    }

    @Test
    void testRenewBorrow_DaysIsZero_ThrowsDateException() {
        Record record = new Record(
                1,
                1,
                1,
                new Date(System.currentTimeMillis()),
                new Date(System.currentTimeMillis() + 24L*60*60*1000),
                null
        );

        when(recordService.getRecordById(1)).thenReturn(record);

        ResponseStatusEnum status = assertThrows(MyCustomException.class,
                () -> applicationService.renewBorrow(1, 0)).getResponseStatus();
        assertEquals(ResponseStatusEnum.LOAN_DATE_ERROR, status);

        verify(recordService).getRecordById(1);
    }

    @Test
    void testRenewBorrow_HappyPath_ReturnsTrue() {
        Record record = new Record(
                1,
                1,
                1,
                new Date(System.currentTimeMillis()),
                new Date(0),
                null
        );

        when(recordService.getRecordById(1)).thenReturn(record);

        assertTrue(applicationService.renewBorrow(1, 30));

        verify(recordService).getRecordById(1);
        ArgumentCaptor<Record> recordCaptor = ArgumentCaptor.forClass(Record.class);
        verify(recordService).saveRecord(recordCaptor.capture());
        assertThat(recordCaptor.getValue().getDueDate()).isEqualToIgnoringHours(
                Timestamp.valueOf("1970-01-31 00:00:00")
        );

    }



}