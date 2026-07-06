package fyi.ect.book.mapper;

import fyi.ect.book.pojo.*;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface RecordMapper {
    @Select("select * from records order by id desc")
    List<Record> selectAllRecords();

    @Select("select * from records where id = #{id}")
    Record selectRecordById(@Param("id") int id);

    @Select("select COUNT(*) from records where id = #{id}")
    int selectRecordCountById(@Param("id") int id);

    @Select("select * from records where uid = #{uid}")
    List<Record> listRecordsByUserId(@Param("uid") int uid);

    @Select("select * from records where uid = #{id} order by id desc")
    List<Record> listRecordsByUser(User user);

    @Select("select * from records where bid = #{bid}")
    List<Record> listRecordsByBookId(@Param("bid") int bid);

    @Select("select * from records where bid = #{id}")
    List<Record> listRecordsByBook(Book book);

    @Insert("insert into records (bid, uid, borrow_date, due_date, return_date) " +
            "values(#{bid}, #{uid}, #{borrowDate}, #{dueDate}, #{returnDate})")
    int insertRecord(Record record);

    @Update("update records set bid=#{bid}, uid=#{uid}," +
            "borrow_date=#{borrowDate}, due_date=#{dueDate}, return_date=#{returnDate} where id = #{id}")
    int updateRecord(Record record);

    @Delete("delete from records where id = #{id}")
    int deleteRecord(Record record);


    @Select("select r.id, r.bid, r.uid, u.username as uname, b.title as bname, r.borrow_date, r.due_date, r.return_date " +
            "from records r " +
            "join users u on r.uid = u.id " +
            "join books b on r.bid = b.id order by r.id desc")
    List<RecordDTO> selectAllRecordDTOs();

    @Select("select r.id, r.bid, r.uid, u.username as uname, b.title as bname, r.borrow_date, r.due_date, r.return_date " +
            "from records r " +
            "join users u on r.uid = u.id " +
            "join books b on r.bid = b.id " +
            "where r.uid = #{uid} order by r.id desc"
    )
    List<RecordDTO> listRecordDTOsByUserId(@Param("uid") int uid);

    @Select("select DATEDIFF(CURDATE(), borrow_date) as pastDay, COUNT(*) as count " +
            "from records where borrow_date >= DATE_SUB(CURDATE(), INTERVAL 14 DAY) " +
            "group by borrow_date;")
    List<DailyLoanRecordStatisticsItem> listDailyLoanRecordStatistics(
            @Param("pastDays") int pastDays
    );


}
