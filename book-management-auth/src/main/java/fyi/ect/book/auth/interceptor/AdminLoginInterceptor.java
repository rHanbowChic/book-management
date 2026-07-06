package fyi.ect.book.auth.interceptor;

import fyi.ect.common.login.LoginUser;
import fyi.ect.common.login.UserTypeEnum;
import fyi.ect.common.result.JSONResult;
import fyi.ect.common.result.ResponseStatusEnum;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

@Component
public class AdminLoginInterceptor implements HandlerInterceptor {
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //拦截未登录的请求
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        LoginUser user = (LoginUser) request.getSession().getAttribute("user");

        if (user==null){
            PrintWriter out = response.getWriter();
            JSONResult result = new JSONResult(ResponseStatusEnum.UN_LOGIN);
            out.write(objectMapper.writeValueAsString(result));
            out.flush();
            return false;
        }

        if (user.isActive() == false) {
            PrintWriter out = response.getWriter();
            JSONResult result = new JSONResult(ResponseStatusEnum.USER_FROZEN);
            out.write(objectMapper.writeValueAsString(result));
            out.flush();
            return false;
        }
        if (user.getUserType() != UserTypeEnum.ADMIN) {
            PrintWriter out = response.getWriter();
            JSONResult result = new JSONResult(ResponseStatusEnum.NO_AUTH);
            out.write(objectMapper.writeValueAsString(result));
            out.flush();
            return false;
        }

        return true; //登录 放行
    }
}