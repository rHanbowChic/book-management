package fyi.ect.book.mapper;

import fyi.ect.book.pojo.Ticket;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface TicketMapper {

    @Insert("insert into tickets (id, uid, rid, created_at, description, amount, paid, " +
            "payment_method, transaction_id, note) " +
            "values(#{id}, #{uid}, #{rid}, #{createdAt}, #{description}, #{amount}, " +
            "#{paid}, #{paymentMethod}, #{transactionId}, #{note})")
    int insertTicket(Ticket ticket);

    @Update("update tickets set note=#{note} where id=#{id}")
    int updateTicketNoteById(@Param("id") int id, @Param("note") String note);

    @Select("select * from tickets where id=#{id}")
    Ticket selectTicketById(@Param("id") int id);

    @Select("select * from tickets where uid=#{id}")
    List<Ticket> selectTicketsByUserId(@Param("id") int id);

    @Select("select * from tickets where paid=0")
    List<Ticket> selectUnpaidTickets();

    @Update("update tickets set paid=1 where id=#{id}")
    int setPaid(@Param("id") int tid);
}
