package com.baidu.openrasp.cloud.model;

/**
 * 中文说明: AppenderMappedLogger 云控注册、心跳、配置同步、统计上报和远程日志通道。
 *
 * 所属位置: agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java。
 * 阅读重点: 关注注册状态、请求重试、线程生命周期和云端配置对本地运行态的影响。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */

public enum AppenderMappedLogger {
    ROOT("root", "RASP", "/logs/rasp/rasp.log"),
    ALARM("com.baidu.openrasp.plugin.checker.alarm", "ALARM", "/logs/alarm/alarm.log"),
    POLICY_ALARM("com.baidu.openrasp.plugin.checker.policy_alarm", "POLICY_ALARM", "/logs/policy_alarm/policy_alarm.log"),
    JS("com.baidu.openrasp.plugin.js.log", "PLUGIN", "/logs/plugin/plugin.log"),
    HTTP_ROOT("root", "HTTPEXCEPTIONAPPENDER", ""),
    HTTP_ALARM("com.baidu.openrasp.plugin.checker.alarm", "HTTPALARMAPPENDER", ""),
    HTTP_POLICY_ALARM("com.baidu.openrasp.plugin.checker.policy_alarm", "HTTPPOLICYAPPENDER", "");
    private String logger;
    private String appender;
    private String targetPath;


    AppenderMappedLogger(String logger, String appender, String targetPath) {
        this.logger = logger;
        this.appender = appender;
        this.targetPath = targetPath;
    }

    public String getLogger() {
        return logger;
    }

    public String getAppender() {
        return appender;
    }

    public String getTargetPath() {
        return targetPath;
    }
}
