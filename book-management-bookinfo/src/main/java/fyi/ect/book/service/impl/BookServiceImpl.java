package fyi.ect.book.service.impl;

import com.github.pagehelper.PageHelper;
import fyi.ect.book.mapper.BookMapper;
import fyi.ect.book.pojo.Book;
import fyi.ect.book.pojo.BookRecordStatisticsItem;
import fyi.ect.book.service.BookService;
import fyi.ect.common.RedisKeys;
import fyi.ect.common.exception.MyCustomException;
import fyi.ect.common.result.ResponseStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class BookServiceImpl implements BookService {
    @Autowired
    BookMapper bookMapper;
    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Override
    public List<Book> getAllBooks(int page, int size) {
        PageHelper.startPage(page, size);
        return bookMapper.selectAllBooks();
    }

    @Override
    public boolean bookExists(@NotNull Book book) {
        return bookMapper.selectBookCountById(book.getId()) > 0;
    }

    @Override
    public boolean bookWithThisTitleExists(@NotNull String title) {
        return bookMapper.selectBookCountByTitle(title) > 0;
    }

    @Override
    public Book getBookById(int id) {
        return bookMapper.selectBookById(id);
    }

    @Override
    public List<Book> searchBookByTitle(@NotNull String title) {
        return bookMapper.selectBooksByTitle(title);
    }

    @Override
    @Transactional
    public boolean saveBook(@NotNull Book book) {

        if (bookExists(book)) {
            return bookMapper.updateBook(book) > 0;
        }
        else {
            book.setAvailableCopies(book.getTotalCopies());
            return bookMapper.insertBook(book) > 0;
        }
    }

    /**
     * 校准书籍数量。擦屁股方法，下次一定要写lentAmount
     * 一定要指定totalCopies，不需要availableCopies
     * @param book book
     * @return
     */
    @Override
    @Transactional
    public boolean saveBookAndFillAvailableCopies(@NotNull Book book) {
        if (book.getTitle().isEmpty() || book.getAuthor().isEmpty())
            throw new MyCustomException(ResponseStatusEnum.EMPTY_FIELD_ERROR);
        if (!bookExists(book)) {
            book.setAvailableCopies(book.getTotalCopies());
            return bookMapper.insertBook(book) > 0;
        }
        Book oldBook = bookMapper.selectBookById(book.getId());
        int lentBookAmount = oldBook.getTotalCopies() - oldBook.getAvailableCopies();
        book.setAvailableCopies(book.getTotalCopies() - lentBookAmount);
        return bookMapper.updateBook(book) > 0;
    }

    @Override
    public boolean removeBook(@NotNull Book book) {
        return bookMapper.deleteBook(book) > 0;
    }

    @Override
    public List<BookRecordStatisticsItem> listBookRecordStatistics() {
        List<BookRecordStatisticsItem> list =
                (List<BookRecordStatisticsItem>)
                        redisTemplate.opsForValue().get(RedisKeys.STATISTICS_PREFIX+"book_record");

        if (list != null) return list;

        list = bookMapper.listBookRecordStatistics();
        redisTemplate.opsForValue().set(RedisKeys.STATISTICS_PREFIX+"book_record",
                list, 5, TimeUnit.MINUTES);
        return list;
    }

}
