package com.baidu.openrasp.messaging;

import com.baidu.openrasp.config.Config;
import org.apache.log4j.Logger;

/**
 * 日志工具类
 *
 * 职责:
 * 1. 提供统一的日志记录接口, 封装 Log4j Logger
 * 2. 区分两种日志级别:
 *    - trace 系列: 仅在 debug 模式下输出, 用于调试信息
 *    - warn/error 系列: 始终输出, 用于生产环境错误记录
 * 3. 将错误信息封装为 ExceptionModel 对象, 包含错误类型编码
 *
 * 日志流向:
 *   LogTool.warn/error()
 *     -> Log4j Logger (ExceptionModel 作为 message)
 *       -> FileAppender -> 日志文件 (rasp.log)
 *       -> HttpAppender -> 云控中心 (错误日志上传)
 *       -> SyslogTcpAppender -> 远程 Syslog 服务器
 *
 * @author tyy
 * @create 2019-07-17
 */
public class LogTool {

    /** 日志记录器 */
    public static Logger LOGGER = Logger.getLogger(LogTool.class);

    // ========== trace 系列: 仅在 debug 模式下输出 ==========

    /**
     * 调试级别警告日志 (带异常堆栈)
     */
    public static void traceWarn(ErrorType errorType, String message, Throwable t) {
        if (Config.getConfig().isDebugEnabled()) {
            warn(errorType, message, t);
        }
    }

    /**
     * 调试级别错误日志 (带异常堆栈)
     */
    public static void traceError(ErrorType errorType, String message, Throwable t) {
        if (Config.getConfig().isDebugEnabled()) {
            error(errorType, message, t);
        }
    }

    /**
     * 调试级别信息日志
     */
    public static void traceInfo(String message) {
        if (Config.getConfig().isDebugEnabled()) {
            LOGGER.info(message);
        }
    }

    /**
     * 调试级别警告日志 (无异常堆栈)
     */
    public static void traceWarn(ErrorType errorType, String message) {
        if (Config.getConfig().isDebugEnabled()) {
            warn(errorType, message);
        }
    }

    /**
     * 调试级别错误日志 (无异常堆栈)
     */
    public static void traceError(ErrorType errorType, String message) {
        if (Config.getConfig().isDebugEnabled()) {
            error(errorType, message);
        }
    }

    /**
     * Hook 点调试警告日志
     */
    public static void traceHookWarn(String message, Throwable t) {
        traceError(ErrorType.HOOK_ERROR, message, t);
    }

    // ========== 生产级别日志: 始终输出 ==========

    /**
     * 记录警告级别日志 (带异常堆栈)
     */
    public static void warn(ErrorType errorType, String message, Throwable t) {
        LOGGER.warn(new ExceptionModel(errorType, message), t);
    }

    /**
     * 记录错误级别日志 (带异常堆栈)
     */
    public static void error(ErrorType errorType, String message, Throwable t) {
        LOGGER.error(new ExceptionModel(errorType, message), t);
    }

    /**
     * 记录警告级别日志 (无异常堆栈)
     */
    public static void warn(ErrorType errorType, String message) {
        LOGGER.warn(new ExceptionModel(errorType, message));
    }

    /**
     * 记录错误级别日志 (无异常堆栈)
     */
    public static void error(ErrorType errorType, String message) {
        LOGGER.error(new ExceptionModel(errorType, message));
    }

}
