package fyi.ect.book.controller;

import fyi.ect.book.pojo.Book;
import fyi.ect.book.service.BookService;
import fyi.ect.common.result.JSONResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/bookManagement")
@RestController
public class BookManagementController {
    @Autowired
    BookService bookService;

    @Operation(summary = "查询图书列表", description = "分页查询图书数据")
    @Parameters({
            @Parameter(name = "page", description = "页码", example = "1"),
            @Parameter(name = "size", description = "每页条数", example = "10")
    })
    @GetMapping("/list")
    public JSONResult list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        return JSONResult.ok(bookService.getAllBooks(page, size));
    }

    @Operation(summary = "通过ID获取图书信息", description = "通过ID获取图书信息")
    @GetMapping("/getById")
    public JSONResult getById(@Parameter(description = "ID") @RequestParam int id) {
        return JSONResult.ok(bookService.getBookById(id));
    }

    @Operation(summary = "保存图书", description = "将图书数据添加到系统")
    @PostMapping("/save")
    public JSONResult save(Book book) {
        if (bookService.saveBookAndFillAvailableCopies(book)) {
            return JSONResult.ok();
        }
        else {
            return JSONResult.error();
        }
    }


    @Operation(summary = "书籍借阅统计", description = "每种书籍被借阅的数量")
    @GetMapping("/statistics")
    public JSONResult statistics() {
        return JSONResult.ok(bookService.listBookRecordStatistics());
    }


}
