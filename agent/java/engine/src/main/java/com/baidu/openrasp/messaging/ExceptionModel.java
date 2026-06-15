package com.baidu.openrasp.messaging;

/**
 * 异常信息模型
 *
 * 职责:
 * 封装 RASP 系统中的结构化错误信息, 包含:
 * - errorType: 错误类型枚举, 包含错误编码
 * - message: 具体的错误描述信息
 *
 * 用途:
 * 1. 作为 Log4j LoggingEvent 的 message 对象
 * 2. HttpAppender 在上传日志时, 从此对象提取错误编码和消息
 * 3. toString() 输出格式: [E编码] 消息
 *
 * 使用示例:
 *   LOGGER.warn(new ExceptionModel(ErrorType.HOOK_ERROR, "拦截失败"));
 *   // 输出: [E20007] 拦截失败
 *
 * @author anyang
 * @create 2019/01/18
 */
public class ExceptionModel {

    /** 错误描述信息 */
    private String message;

    /** 错误类型 (包含编码) */
    private ErrorType errorType;

    public ExceptionModel(ErrorType errorType, String message) {
        this.message = message;
        this.errorType = errorType;
    }

    public String getMessage() {
        return message;
    }

    public ErrorType getErrorType() {
        return errorType;
    }

    /**
     * 格式化输出: [E编码] 消息
     */
    @Override
    public String toString() {
        return "[E" + errorType.getCode() + "] " + message + ": ";
    }
}
