package fyi.ect.common.exception;

import fyi.ect.common.result.ResponseStatusEnum;

/**
 * 项目核心自定义业务异常类
 * 设计目的:
 * 1. 统一管理所有业务异常(如:短信发送频率过高、验证码错误、登录失效等),避免散落在代码中的
 硬编码异常
 * 2. 解耦Service层和Controller层:Service层抛出异常,Controller层无需关注Service返回值
 类型,只需捕获异常即可
 * 3. 无侵入性:继承RuntimeException(运行时异常),无需在方法上声明throws,代码更简洁;若
 继承Exception则必须try/catch,侵入性强
 */
public class MyCustomException extends RuntimeException {
    /**
     * 核心字段:存储异常的状态枚举(包含状态码、提示信息、业务说明等)
     * 作用:替代传统的“状态码+字符串提示”硬编码,通过枚举统一管理所有异常信息
     */
    private ResponseStatusEnum responseStatus;
    /**
     * 构造方法:接收异常状态枚举,初始化异常信息
     * @param responseStatus 异常状态枚举(如:SMS_SEND_FREQUENT(5001, "短信发送频率过高"))
     */
    public MyCustomException(ResponseStatusEnum responseStatus) {
// 调用父类(RuntimeException)的构造方法,设置异常的默认提示信息
// 格式:异常状态码: XXX; 异常信息: XXX → 便于日志排查问题
        super("异常状态码: " +
                responseStatus.status() + "; 异常信息: " +
                responseStatus.msg());
// 将枚举对象赋值给当前类的字段,供全局异常处理器获取状态码/提示信息
        this.responseStatus = responseStatus;
    }
    /**
     * Getter方法:供全局异常处理器获取枚举对象
     * 全局异常处理器拿到后,可提取枚举中的status(状态码)、msg(提示信息),返回统一格式的
     JSON给前端
     * @return 异常状态枚举
     */
    public ResponseStatusEnum getResponseStatus() {
        return responseStatus;
    }/**
     * Setter方法:预留扩展(比如需要动态修改异常信息时使用)
     * 实际业务中很少用,主要是满足JavaBean规范
     * @param responseStatus 异常状态枚举
     */
    public void setResponseStatus(ResponseStatusEnum responseStatus) {
        this.responseStatus = responseStatus;
    }
}