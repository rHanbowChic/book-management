package fyi.ect.book.service.impl;

import fyi.ect.book.mapper.TicketMapper;
import fyi.ect.book.pojo.Book;
import fyi.ect.book.pojo.Record;
import fyi.ect.book.pojo.Ticket;
import fyi.ect.book.pojo.User;
import fyi.ect.book.service.*;
import fyi.ect.common.exception.MyCustomException;
import fyi.ect.common.result.JSONResult;
import fyi.ect.common.result.ResponseStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.Collections;
import java.util.List;

@Service
public class ApplicationServiceImpl implements ApplicationService {
    @Autowired
    BookService bookService;
    @Autowired
    UserService userService;
    @Autowired
    RecordService recordService;
    @Autowired
    TicketService ticketService;


    private boolean checkUserEligibility(User user) {
        if (user == null) return false;
        if (!userService.userExists(user)) return false;
        if (user.isActive() == false) return false;
        return true;
    }
    private boolean checkBookAvailability(Book book) {
        if (book == null) return false;
        if (!bookService.bookExists(book)) return false;
        if (book.getAvailableCopies() <= 0) return false;
        return true;
    }
    private boolean checkRecordValidity(Record record) {
        if (record == null) return false;
        return true;
    }
    @Override
    @Transactional
    public Boolean borrowBook(int uid, int bid, int days) {
        User user = userService.getUserById(uid);
        Book book = bookService.getBookById(bid);
        if (!checkUserEligibility(user)) throw new MyCustomException(ResponseStatusEnum.LOAN_USER_NOT_ELIGIBLE);
        if (!checkBookAvailability(book)) throw new MyCustomException(ResponseStatusEnum.LOAN_BOOK_NOT_AVAILABLE);
        if (days <= 0) throw new MyCustomException(ResponseStatusEnum.LOAN_DATE_ERROR);

        Record record = new Record();
        record.setUid(user.getId());
        record.setBid(book.getId());
        record.setBorrowDate(new Date(System.currentTimeMillis()));
        record.setDueDate(new Date(System.currentTimeMillis() + days * 24L * 60 * 60 * 1000));
        recordService.saveRecord(record);

        book.setAvailableCopies(book.getAvailableCopies() - 1);  // 竞争条件　TODO: 乐观锁（也许出问题了再修）不修复不存在的问题
        bookService.saveBook(book);

        return true;
    }

    @Override
    @Transactional
    public Boolean returnBook(int rid, String ticketDesc, String ticketAmount) {
        Record record = recordService.getRecordById(rid);
        if (!checkRecordValidity(record))
            throw new MyCustomException(ResponseStatusEnum.LOAN_RECORD_ERROR);
        if(record.getReturnDate() != null)
            throw new MyCustomException(ResponseStatusEnum.LOAN_RECORD_ERROR);

        /* 处理借阅记录 */
        record.setReturnDate(new Date(System.currentTimeMillis()));
        if (record.checkOverdue()) {
            ticketService.addTicket(record.getUid(), record.getId(),
                    "逾期未还", new BigDecimal("50"), "");
        }

        if (ticketDesc != null && ticketAmount != null) {
            ticketService.addTicket(record.getUid(), record.getId(),
                    ticketDesc, new BigDecimal(ticketAmount), "");
        }


        /* 处理书籍数 */

        Book book = bookService.getBookById(record.getBid());
        if (book == null || !bookService.bookExists(book))
            // 只有系统有故障，数据库有错时才会
            throw new MyCustomException(ResponseStatusEnum.FAILED);

        book.setAvailableCopies(book.getAvailableCopies() + 1);

        recordService.saveRecord(record);
        bookService.saveBook(book);

        return true;

    }

    @Override
    @Transactional
    public Boolean returnBook(int rid) {
        return returnBook(rid, null, null);
    }

    @Override
    @Transactional
    public Boolean renewBorrow(int rid, int days) {
        Record record = recordService.getRecordById(rid);
        if (!checkRecordValidity(record)) throw new MyCustomException(ResponseStatusEnum.LOAN_RECORD_ERROR);
        if (days <= 0) throw new MyCustomException(ResponseStatusEnum.LOAN_DATE_ERROR);

        Date dueDate = record.getDueDate();
        dueDate = Date.valueOf(dueDate.toLocalDate().plusDays(days));
        record.setDueDate(dueDate);
        recordService.saveRecord(record);

        return true;
    }



}
