package fyi.ect.book.controller;


import fyi.ect.book.pojo.*;
import fyi.ect.book.service.ApplicationService;
import fyi.ect.book.service.RecordService;
import fyi.ect.book.service.TicketService;
import fyi.ect.common.result.JSONResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/bookBusiness")
@RestController
public class BookBusinessController {
    @Autowired
    RecordService recordService;
    @Autowired
    TicketService ticketService;
    @Autowired
    ApplicationService applicationService;

    @Operation(summary = "列出借阅记录")
    @GetMapping("/list")
    public JSONResult list(@Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
                           @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int size) {
        List<RecordDTO> records = recordService.getAllRecordDTOs(page, size);
        return JSONResult.ok(records);
    }

    @Operation(summary = "通过记录ID获取借阅记录")
    @GetMapping("/getById")
    public JSONResult getById(@Parameter(description = "用户ID") @RequestParam int id) {
        return JSONResult.ok(recordService.getRecordById(id));
    }

    @Operation(summary = "借书")
    @PostMapping("/borrowBook")
    public JSONResult borrowBook(@Parameter(description = "用户ID") @RequestParam int uid,
                                 @Parameter(description = "图书ID") @RequestParam int bid,
                                 @Parameter(description = "借阅天数") @RequestParam int days) {
        return JSONResult.ok(applicationService.borrowBook(uid, bid, days));
    }

    @Operation(summary = "还书")
    @PostMapping("/returnBook")
    public JSONResult returnBook(@Parameter(description = "记录ID") @RequestParam int rid) {
        return JSONResult.ok(applicationService.returnBook(rid));
    }

    @Operation(summary = "还书，追加罚单")
    @PostMapping("/returnBookWithAdditionalTicket")
    public JSONResult returnBookWithAddtionalTicket(@Parameter(description = "记录ID") @RequestParam int rid,
                                                    @RequestParam String ticketDesc,
                                                    @RequestParam String ticketAmount) {
        return JSONResult.ok(applicationService.returnBook(rid, ticketDesc, ticketAmount));
    }

    @Operation(summary = "续借")
    @PostMapping("/renewBorrow")
    public JSONResult renewBorrow(@Parameter(description = "记录ID") @RequestParam int rid,
                                  @Parameter(description = "借阅天数") @RequestParam int days) {
        return JSONResult.ok(applicationService.renewBorrow(rid, days));
    }

    @Operation(summary = "通过用户ID查找借阅记录")
    @GetMapping("/listByUserId")
    public JSONResult listByUserId(@Parameter(description = "用户ID") @RequestParam int uid,
                                   @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
                                   @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int size) {
        return JSONResult.ok(recordService.listRecordDTOsByUserId(uid, page, size));
    }

    @Operation(summary = "历史借阅统计", description = "前端建议使用柱状图")
    @GetMapping("/dailyRecordStatistics")
    public JSONResult dailyRecordStatistics(@Parameter(description = "追溯到过去多少天") @RequestParam int pastDays) {
        return JSONResult.ok(recordService.listDailyStatistics(pastDays));
    }

    @Operation(summary = "设置备注")
    @PostMapping("/setNoteForTicket")
    public JSONResult setNoteForTicket(@Parameter(description = "罚单ID") @RequestParam int id,
                                       @Parameter(description = "要设置的备注") @RequestParam String description) {
        return JSONResult.ok(ticketService.setNoteForTicket(id, description));
    }

    @Operation(summary = "通过ID查询罚单信息")
    @GetMapping("/getTicket")
    public JSONResult getTicket(@Parameter(description = "罚单ID") @RequestParam int id) {
        return JSONResult.ok(ticketService.getTicket(id));
    }

    @Operation(summary = "查询所有积压的未支付罚单")
    @GetMapping("/listAllUnpaidTickets")
    public JSONResult listAllUnpaidTickets() {
        return JSONResult.ok(ticketService.listAllUnpaidTickets());
    }

}
