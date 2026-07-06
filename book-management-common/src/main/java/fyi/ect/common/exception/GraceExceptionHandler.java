package fyi.ect.common.exception;

import fyi.ect.common.result.JSONResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 项目全局异常处理器(核心)
 * 作用:统一捕获Controller层抛出的所有指定类型异常,替代try/catch,返回标准化JSON结果
 * 特点:
 * 1. 全局生效:无需在每个Controller中写异常捕获代码
 * 2. 分类处理:可针对不同异常类型(如MyCustomException、NullPointerException)写不同处
 * 理逻辑
 * 3. 友好返回:给前端返回统一格式的JSON,而非默认的错误页面/堆栈信息
 */
@ControllerAdvice // 核心注解:标识为全局控制器增强器,捕获所有Controller层的异常
public class GraceExceptionHandler {
    // 日志对象:用于记录异常信息(生产环境排查问题必备)
    final static Logger logger =
            LoggerFactory.getLogger(GraceExceptionHandler.class);

    /**
     * 自定义业务异常处理器(核心方法)
     * 作用:专门捕获项目中抛出的MyCustomException异常,并统一处理
     *
     * @param e 捕获到的自定义异常对象(Spring自动传入)
     * @return JSONResult 统一的JSON返回格式(包含成功状态、状态码、提示信息)
     * @ExceptionHandler(MyCustomException.class):指定本方法处理的异常类型
     * @ResponseBody:将返回的JSONResult对象转成JSON格式返回给前端
     */
    @ExceptionHandler(MyCustomException.class)
    @ResponseBody
    public JSONResult returnMyException(MyCustomException e) {
// 1. 记录异常日志(生产环境必须做,便于排查问题)
// e.getMessage():就是MyCustomException构造方法中拼接的“异常状态码: XXX; 异常信息: XXX”
        logger.error("【自定义业务异常】{}", e.getMessage());
// 2. 打印异常堆栈(开发/测试环境用,生产环境可注释,避免日志冗余)// 堆栈信息能精准定位异常发生的代码行
        e.printStackTrace();
// 3. 封装异常信息并返回给前端
// e.getResponseStatus():获取异常携带的枚举对象(包含状态码、提示语)
// JSONResult.exception():封装枚举信息为标准化JSON(如{success:false,code:5001, msg:"短信发送频率过高"})
        return JSONResult.exception(e.getResponseStatus());
    }
// 拓展:可添加其他异常的处理方法(比如通用异常、空指针异常)

    @ExceptionHandler(Exception.class) // 捕获所有未指定的异常(兜底)
    @ResponseBody
    public JSONResult returnDefaultException(Exception e) {
        logger.error("【全局默认异常】{}", e.getMessage());
// 返回通用错误信息,避免暴露具体异常细节给前端
        return JSONResult.error();
    }

}