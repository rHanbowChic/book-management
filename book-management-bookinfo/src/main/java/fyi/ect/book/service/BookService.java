package fyi.ect.book.service;

import fyi.ect.book.pojo.Book;
import fyi.ect.book.pojo.BookRecordStatisticsItem;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface BookService {
    List<Book> getAllBooks(int page, int size);

    boolean bookExists(@NotNull Book book);

    boolean bookWithThisTitleExists(@NotNull String title);

    Book getBookById(int id);
    
    List<Book> searchBookByTitle(@NotNull String title);

    boolean saveBook(@NotNull Book book);

    boolean saveBookAndFillAvailableCopies(@NotNull Book book);

    boolean removeBook(@NotNull Book book);

    List<BookRecordStatisticsItem> listBookRecordStatistics();
}
