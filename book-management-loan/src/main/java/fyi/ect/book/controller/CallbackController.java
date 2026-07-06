package fyi.ect.book.controller;

import fyi.ect.book.pojo.Ticket;
import fyi.ect.book.service.TicketService;
import fyi.ect.common.result.JSONResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Controller
@RequestMapping("/cb")
@RestController
public class CallbackController {
    @Autowired
    TicketService ticketService;

    @PostMapping("/paymentNotify")
    public JSONResult paymentNotify(@RequestParam int tid) {
        return JSONResult.ok(ticketService.paymentNotify(tid));
    }
}
