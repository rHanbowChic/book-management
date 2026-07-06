package fyi.ect.book.auth.controller;


import fyi.ect.book.auth.model.CheckUserDTO;
import fyi.ect.common.login.LoginContext;
import fyi.ect.common.login.LoginUser;
import fyi.ect.book.pojo.User;
import fyi.ect.book.service.UserService;
import fyi.ect.common.result.JSONResult;
import fyi.ect.common.result.ResponseStatusEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/loginService")
@RestController
public class LoginServiceController {
    @Autowired
    UserService userService;

    private static final Logger log = LoggerFactory.getLogger(LoginServiceController.class);

    @Operation(summary = "登录")
    @PostMapping("/login")
    public JSONResult login(
            @Parameter(description = "用户名", example = "user1") @RequestParam String username,
            @Parameter(description = "密码", example = "123456") @RequestParam String password,
            HttpSession session)
    {
        log.info("用户尝试登录：{} {}", username, password);
        if (!userService.verifyUser(username, password)) {
            return JSONResult.errorCustom(ResponseStatusEnum.CAN_NOT_LOGIN);
        }
        User user = userService.searchUserByName(username);
        LoginUser userDto = new LoginUser(user.getUserType(), user.isActive(), user.getId());
        LoginContext.setLoginUser(session, userDto);
        return JSONResult.ok();
    }

    @Operation(summary = "登出")
    @PostMapping("/logout")
    public JSONResult logout(HttpSession session) {
        session.invalidate();
        return JSONResult.ok();
    }

    @Operation(summary = "检查登录状态")
    @GetMapping("/check")
    public JSONResult check(HttpSession session) {
        LoginUser user = (LoginUser) session.getAttribute("user");
        if (session.getAttribute("user") != null) {
            return JSONResult.ok(
                    new CheckUserDTO(true, user.getUserType(), user.isActive())
            );
        }
        else {
            return JSONResult.ok(
                    new CheckUserDTO(false, null, false)
            );
        }
    }

    @Operation(summary = "注册")
    @PostMapping("/register")
    public JSONResult register(@Parameter(description = "用户名") @RequestParam String username,
                               @Parameter(description = "密码")@RequestParam String password) {
        boolean result = userService.registerNewUser(username, password);
        if (result) {
            return JSONResult.ok();
        }
        return JSONResult.error();
    }

}
