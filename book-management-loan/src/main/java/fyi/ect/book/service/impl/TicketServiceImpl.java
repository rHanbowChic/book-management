package fyi.ect.book.service.impl;

import fyi.ect.book.mapper.TicketMapper;
import fyi.ect.book.pojo.Ticket;
import fyi.ect.book.service.TicketService;
import fyi.ect.common.exception.MyCustomException;
import fyi.ect.common.result.ResponseStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

@Service
public class TicketServiceImpl implements TicketService {
    @Autowired
    TicketMapper ticketMapper;

    @Override
    public Boolean addTicket(int uid, int rid, String description, BigDecimal amount, String note) {
        Ticket ticket = new Ticket(
                0, uid, rid, new Date(System.currentTimeMillis()), description, amount,
                false, null, null, note
        );
        Boolean success = ticketMapper.insertTicket(ticket) > 0;
        return success;
    }

    @Override
    public Boolean setNoteForTicket(int id, String note) {
        if (id <= 0) throw new MyCustomException(ResponseStatusEnum.INT_OUT_OF_BOUNDS);
        return ticketMapper.updateTicketNoteById(id, note) > 0;
    }

    @Override
    public Ticket getTicket(int id) {
        return getTicket(null, id);
    }

    @Override
    public Ticket getTicket(Integer uid, int id) {
        Ticket ticket = ticketMapper.selectTicketById(id);
        if (uid != null && ticket.getUid() != uid) {
            throw new MyCustomException(ResponseStatusEnum.NO_AUTH);
        }
        return ticket;
    }

    @Override
    public List<Ticket> listTicketsByUserId(int id) {
        return ticketMapper.selectTicketsByUserId(id);
    }

    @Override
    public List<Ticket> listAllUnpaidTickets() {
        return ticketMapper.selectUnpaidTickets();
    }

    @Override
    public String requestPaymentThenGetUrl(int uid, int ticketId) {
        Ticket ticket = ticketMapper.selectTicketById(ticketId);
        if (ticket.getUid() != uid)
            throw new MyCustomException(ResponseStatusEnum.NO_AUTH);
        return "The URL will be here";
    }

    @Override
    public Boolean paymentNotify(int ticket_id) {
        return ticketMapper.setPaid(ticket_id) > 0;
    }

}
