package fyi.ect.book.mapper;

import fyi.ect.book.pojo.Book;
import fyi.ect.book.pojo.BookRecordStatisticsItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface BookMapper {
    @Select("select * from books")
    List<Book> selectAllBooks();

    @Select("select * from books where id = #{id}")
    Book selectBookById(@Param("id") Integer id);

    @Select("select COUNT(*) from books where id = #{id}")
    int selectBookCountById(@Param("id") Integer id);

    @Select("select * from books where title like CONCAT('%', #{titlePattern}, '%')")
    List<Book> selectBooksByTitle(@Param("titlePattern") String titlePattern);

    @Select("select * from books where title like CONCAT('%', #{titlePattern}, '%')")
    int selectBookCountByTitle(@Param("titlePattern") String titlePattern);

    @Insert("insert into books (title, author, total_copies, available_copies) " +
            "values(#{title}, #{author}, #{totalCopies}, #{availableCopies})")
    int insertBook(Book book);

    @Update("update books set title=#{title}, author=#{author}," +
            "total_copies=#{totalCopies}, available_copies=#{availableCopies} where id = #{id}")
    int updateBook(Book book);

    @Delete("delete from books where id = #{id}")
    int deleteBook(Book book);

    @Select("select b.title as title, COUNT(r.id) as recordAmount from books b join records r " +
            "on r.bid = b.id group by b.id, b.title order by recordAmount desc")
    List<BookRecordStatisticsItem> listBookRecordStatistics();
}