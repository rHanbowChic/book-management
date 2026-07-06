package fyi.ect.book.controller;


import fyi.ect.book.pojo.User;
import fyi.ect.book.service.UserService;
import fyi.ect.common.login.LoginContext;
import fyi.ect.common.result.JSONResult;
import fyi.ect.common.result.ResponseStatusEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;


import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Controller
@RequestMapping("/userManagement")
@RestController
public class UserManagementController {
    @Autowired
    UserService userService;

    @Operation(summary = "列出所有用户")
    @GetMapping("/list")
    public JSONResult list(@Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
                           @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int size) {
        return JSONResult.ok(userService.getAllUsers(page, size));
    }

    @Operation(summary = "以用户名的一部分搜索用户")
    @GetMapping("/searchUsersByName")
    public JSONResult searchUsersByName(@Parameter(description = "匹配字符串") @RequestParam String name,
                                        @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
                                        @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int size) {
        return JSONResult.ok(userService.searchUsersByNamePattern(name, page, size));
    }

    @Operation(summary = "通过ID找到用户")
    @GetMapping("/getById")
    public JSONResult getById(@RequestParam int id) {
        return JSONResult.ok(userService.getUserById(id));
    }

    @Operation(summary = "保存一个用户")
    @PostMapping("/save")
    public JSONResult save(User user, HttpServletRequest request) {
        int currentUid = LoginContext.userId(request);
        if (userService.saveUser(currentUid, user)) {
            return JSONResult.ok();
        }
        else {
            return JSONResult.errorCustom(ResponseStatusEnum.SAVE_USER_ERROR);
        }
    }

    @Operation(summary = "修改密码")
    @PostMapping("/changePassword")
    public JSONResult changePassword(
            @Parameter(description = "用户ID") @RequestParam int id,
            @Parameter(description = "新密码") @RequestParam String password) {
        if (userService.changePassword(id, password)) {
            return JSONResult.ok();
        }
        else {
            return JSONResult.error();
        }
    }




}
