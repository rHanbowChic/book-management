package fyi.ect.book.service;

import fyi.ect.book.pojo.Ticket;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public interface ApplicationService {
    Boolean borrowBook(int uid, int bid, int days);

    Boolean returnBook(int rid, String ticketDesc, String ticketAmount);

    Boolean returnBook(int rid);

    Boolean renewBorrow(int rid, int days);


}

