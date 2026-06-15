/*
 * Copyright 2017-2021 Baidu Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.baidu.openrasp.messaging;

import com.baidu.openrasp.cloud.syslog.DynamicConfigAppender;
import com.baidu.openrasp.config.Config;

import java.net.URI;

/**
 * 日志配置管理器
 *
 * 职责:
 * 1. 初始化 Log4j 日志系统, 创建四种日志文件的 Appender:
 *    - rasp.log: RASP 运行日志
 *    - alarm.log: 攻击告警日志
 *    - policy_alarm.log: 策略违规告警日志
 *    - plugin.log: 插件运行日志
 * 2. 为所有 Appender 添加限速过滤器 (BurstFilter)
 * 3. 管理 Syslog 远程日志功能的开启和关闭
 *
 * 调用时机: Engine 模块初始化时调用 ConfigFileAppender()
 *
 * @author lxk
 * @create 2017-04-10
 */
public class LogConfig {

    /**
     * 初始化 Log4j 的 Logger 和 FileAppender
     *
     * 工作流程:
     * 1. 为四种日志类型创建 FileAppender (基于日期滚动)
     * 2. 为所有 Appender 添加令牌桶限速过滤器
     *
     * @throws Exception 初始化失败时抛出异常
     */
    public static void ConfigFileAppender() throws Exception {
        DynamicConfigAppender.initLog4jLogger();
        DynamicConfigAppender.fileAppenderAddBurstFilter();
        System.out.println("[OpenRASP] Log4j initialized successfully");
    }

    /**
     * 管理 Syslog 远程日志功能
     *
     * 工作流程:
     * 1. 先移除已有的 Syslog Appender (避免重复)
     * 2. 如果配置启用了 Syslog, 则解析 URL 获取地址和端口
     * 3. 创建新的 Syslog TCP Appender 连接远程日志服务器
     *
     * Syslog URL 格式: tcp://host:port
     */
    public static void syslogManager() {
        DynamicConfigAppender.removeSyslogAppender();
        if (Config.getConfig().getSyslogSwitch()) {
            String syslogUrl = Config.getConfig().getSyslogUrl();
            try {
                URI url = new URI(syslogUrl);
                String syslogAddress = url.getHost();
                int syslogPort = url.getPort();
                if (syslogAddress != null && !syslogAddress.trim().isEmpty() && syslogPort >= 0 && syslogPort <= 65535) {
                    DynamicConfigAppender.createSyslogAppender(syslogAddress, syslogPort);
                } else {
                    LogTool.warn(ErrorType.CONFIG_ERROR, "syslog url: " + syslogUrl + " is invalid");
                }
            } catch (Throwable t) {
                LogTool.warn(ErrorType.CONFIG_ERROR, "syslog url: " +
                        syslogUrl + " is invalid: " + t.getMessage(), t);
            }
        }
    }
}
