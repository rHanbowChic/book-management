package fyi.ect.book.service.impl;

import fyi.ect.book.mapper.BookMapper;
import fyi.ect.book.pojo.Book;
import fyi.ect.common.exception.MyCustomException;
import fyi.ect.common.result.ResponseStatusEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest {
    @InjectMocks
    private BookServiceImpl bookService;

    @Mock
    private BookMapper bookMapper;

    @Test
    void testSaveBook_BookAlreadyExists_ReturnsTrue() {
        Book book = new Book(
                1,
                "水浒传",
                "施耐庵",
                25,
                20

        );
        Mockito.when(bookMapper.updateBook(book)).thenReturn(1);
        Mockito.when(bookMapper.selectBookCountById(1)).thenReturn(1);

        assertTrue(bookService.saveBook(book));

        Mockito.verify(bookMapper).updateBook(book);
        Mockito.verify(bookMapper).selectBookCountById(1);

    }

    @Test
    void testSaveBook_NoBookExists_ReturnsTrue() {
        Book book = new Book(
                1,
                "水浒传",
                "施耐庵",
                25,
                0

        );
        Mockito.when(bookMapper.insertBook(book)).thenReturn(1);
        Mockito.when(bookMapper.selectBookCountById(1)).thenReturn(0);

        assertTrue(bookService.saveBook(book));

        Mockito.verify(bookMapper).insertBook(book);
        Mockito.verify(bookMapper).selectBookCountById(1);
    }

    @Test
    void testSaveBook_BookAlreadyExists_DatabaseErrorWhenUpdating_ReturnsFalse() {
        Book book = new Book(
                1,
                "水浒传",
                "施耐庵",
                25,
                20

        );
        Mockito.when(bookMapper.updateBook(book)).thenReturn(0);
        Mockito.when(bookMapper.selectBookCountById(1)).thenReturn(1);

        assertFalse(bookService.saveBook(book));

        Mockito.verify(bookMapper).updateBook(book);
        Mockito.verify(bookMapper).selectBookCountById(1);
    }

    @Test
    void testSaveBookAndFillAvailableCopies_TitleIsEmpty_ThrowsEmptyFieldError() {
        Book book = new Book(
                1,
                "",
                "施耐庵",
                25,
                20

        );

        MyCustomException e = assertThrows(MyCustomException.class, () -> {
            bookService.saveBookAndFillAvailableCopies(book);
        });
        assertEquals(ResponseStatusEnum.EMPTY_FIELD_ERROR, e.getResponseStatus());

    }

    @Test
    void testSaveBookAndFillAvailableCopies_NoBookExists_ReturnsTrue() {
        Book book = new Book(
                1,
                "水浒传",
                "施耐庵",
                25,
                0

        );

        Mockito.when(bookMapper.insertBook(Mockito.any())).thenReturn(1);
        Mockito.when(bookMapper.selectBookCountById(1)).thenReturn(0);

        assertTrue(bookService.saveBookAndFillAvailableCopies(book));

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        Mockito.verify(bookMapper).insertBook(captor.capture());
        assertEquals(25, captor.getValue().getAvailableCopies());
        Mockito.verify(bookMapper).selectBookCountById(1);
    }

    @Test
    void testSaveBookAndFillAvailableCopies_BookAlreadyExists_ReturnsTrue() {
        Book book = new Book(
                1,
                "水浒传",
                "施耐庵",
                50,
                0

        );
        Book oldBook = new Book(
                1,
                "水浒传",
                "施耐庵",
                25,
                20

        );

        Mockito.when(bookMapper.updateBook(Mockito.any())).thenReturn(1);
        Mockito.when(bookMapper.selectBookById(1)).thenReturn(oldBook);
        Mockito.when(bookMapper.selectBookCountById(1)).thenReturn(1);

        assertTrue(bookService.saveBookAndFillAvailableCopies(book));

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        Mockito.verify(bookMapper).updateBook(captor.capture());
        assertEquals(45, captor.getValue().getAvailableCopies());
        Mockito.verify(bookMapper).selectBookCountById(1);
        Mockito.verify(bookMapper).selectBookById(1);


    }
}
