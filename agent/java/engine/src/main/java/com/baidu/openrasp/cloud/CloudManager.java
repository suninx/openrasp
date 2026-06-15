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

package com.baidu.openrasp.cloud;

import com.baidu.openrasp.cloud.model.AppenderMappedLogger;
import com.baidu.openrasp.cloud.syslog.DynamicConfigAppender;
import com.baidu.openrasp.dependency.DependencyReport;
import com.baidu.openrasp.detector.ServerDetector;
import org.apache.log4j.Logger;

import java.util.LinkedList;

/**
 * 云控管理器
 *
 * 职责:
 * 1. 在 Agent 注册成功后, 初始化云控相关的 HTTP 日志上传通道 (HttpAppender)
 * 2. 启动后台定时任务: 心跳上报 (KeepAlive) 和统计数据上报 (StatisticsReport)
 * 3. 提供停止所有云控任务的能力 (stop)
 *
 * 初始化流程:
 *   ServerDetector.sendRegister()
 *     -> Register (异步注册)
 *       -> 注册成功回调
 *         -> CloudManager.init()
 *           -> 创建 HTTP Appender (用于将日志上传到云控中心)
 *           -> 启动 KeepAlive 心跳线程
 *           -> 启动 StatisticsReport 统计上报线程
 *
 * @author anyang
 * @create 2018/09/18
 */
public class CloudManager {

    /** 云控模块专用日志记录器 */
    public static final Logger LOGGER = Logger.getLogger(CloudManager.class.getPackage().getName() + ".log");

    /** 所有云控定时任务列表 */
    private static LinkedList<CloudTimerTask> tasks = new LinkedList<CloudTimerTask>();

    /**
     * 初始化云控配置
     *
     * 在 Agent 注册到云控中心成功后调用, 完成以下初始化:
     * 1. 创建根 HTTP Appender - 用于上传 RASP 运行异常日志
     * 2. 创建攻击告警 HTTP Appender - 用于上传攻击检测日志
     * 3. 创建策略告警 HTTP Appender - 用于上传策略违规日志
     * 4. 启动心跳线程 - 定期向云控中心发送心跳并接收配置更新
     * 5. 启动统计上报线程 - 定期上报请求处理统计信息
     */
    public static void init() {
        // 注册成功之后初始化创建 HTTP Appender
        // 根 Appender: 上传 RASP 运行异常日志到云控
        DynamicConfigAppender.createRootHttpAppender();
        // 攻击告警 Appender: 上传攻击检测日志到云控
        DynamicConfigAppender.createHttpAppender(AppenderMappedLogger.HTTP_ALARM.getLogger(),
                AppenderMappedLogger.HTTP_ALARM.getAppender());
        // 策略告警 Appender: 上传策略违规检测日志到云控
        DynamicConfigAppender.createHttpAppender(AppenderMappedLogger.HTTP_POLICY_ALARM.getLogger(),
                AppenderMappedLogger.HTTP_POLICY_ALARM.getAppender());
        // 创建并启动定时任务
        tasks.add(new KeepAlive());           // 心跳任务: 保活 + 配置同步
        tasks.add(new StatisticsReport());    // 统计任务: 请求量上报
        for (CloudTimerTask task : tasks) {
            task.start();
        }
    }

    /**
     * 停止所有云控定时任务
     * 在 Agent 卸载或关闭时调用
     */
    public static void stop() {
        for (CloudTimerTask task : tasks) {
            task.stop();
        }
    }

}
