package fyi.ect.book.service;

import fyi.ect.book.pojo.Ticket;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public interface TicketService {
    Boolean addTicket(int uid, int rid, @NotNull String description, @NotNull BigDecimal amount, String note);

    Boolean setNoteForTicket(int id, @NotNull String note);

    Ticket getTicket(int id);

    Ticket getTicket(Integer uid, int id);

    List<Ticket> listTicketsByUserId(int id);

    List<Ticket> listAllUnpaidTickets();

    // 我们需要一些流程来支付...它们以后会在单独的模块里，可能。

    // 需要两个服务，一个给用户订单信息和支付链接，一个处理来自微信官方的支付成功通知
    // 注意：前端不可信！
    // 但这里没有接入真实商户，只是一个示例，所以支付成功通知就先让前端发...
    String requestPaymentThenGetUrl(int uid, int ticketId);

    Boolean paymentNotify(int ticket_id);
}
