package fyi.ect.book.controller;


import fyi.ect.common.login.LoginContext;
import fyi.ect.book.pojo.RecordDTO;
import fyi.ect.book.service.RecordService;
import fyi.ect.book.service.TicketService;
import fyi.ect.common.result.JSONResult;
import fyi.ect.common.result.ResponseStatusEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/student")
@RestController
public class StudentController {
    @Autowired
    RecordService recordService;
    @Autowired
    TicketService ticketService;

    @Operation(summary = "获取与自己相关的借阅记录")
    @GetMapping("/listRelevantRecords")
    public JSONResult listRelevantRecords(@Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
                                          @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int size,
                                          HttpSession session) {
        if (!LoginContext.userLoggedIn(session)) return JSONResult.ok(new ArrayList<>());
        List<RecordDTO> list = recordService.listRecordDTOsByUserId(
                LoginContext.userId(session), page, size
        );
        return JSONResult.ok(list);

    }

    @Operation(summary = "获取当前用户的罚单列表")
    @GetMapping("/getPersonalTickets")
    public JSONResult getPersonalTickets(HttpServletRequest request) {
        if (!LoginContext.userLoggedIn(request))
            return JSONResult.errorCustom(ResponseStatusEnum.UN_LOGIN);
        int uid = LoginContext.userId(request);
        return JSONResult.ok(ticketService.listTicketsByUserId(uid));
    }

    @Operation(summary = "发起某个罚单的支付请求，获取支付URL")
    @PostMapping("/requestPayment")
    public JSONResult requestPayment(@Parameter(description = "罚单ID") @RequestParam int ticketId,
                                     HttpServletRequest request) {
        if (!LoginContext.userLoggedIn(request))
            return JSONResult.errorCustom(ResponseStatusEnum.UN_LOGIN);
        int uid = LoginContext.userId(request);
        return JSONResult.ok(ticketService.requestPaymentThenGetUrl(uid, ticketId));

    }

    @Operation(summary = "通过ID获取登录用户的借阅记录，带鉴权")
    @GetMapping("/getById")
    public JSONResult getPersonalRecordById(@Parameter(description = "用户ID") @RequestParam int id,
                                            HttpServletRequest request) {
        int uid = LoginContext.userId(request);
        return JSONResult.ok(recordService.getRecordById(uid, id));
    }

    @Operation(summary = "通过ID查询罚单信息，带鉴权")
    @GetMapping("/getPersonalTicket")
    public JSONResult getPersonalTicket(@Parameter(description = "罚单ID") @RequestParam int id,
                                HttpServletRequest request) {
        int uid = LoginContext.userId(request);
        return JSONResult.ok(ticketService.getTicket(uid, id));
    }
}
