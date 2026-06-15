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

/**
 * RASP 错误类型枚举
 *
 * 定义了 RASP 系统中所有可能的错误类型, 每种类型包含:
 * - code: 错误编码 (20001-20016), 用于日志和云控中心识别
 * - message: 错误描述信息
 *
 * 错误分类:
 * - 20001-20002: 基础运行时错误 (文件监控、通用错误)
 * - 20004-20007: 配置和插件相关错误
 * - 20008-20011: 云控通信相关错误 (注册、心跳、统计、日志上传)
 * - 20012-20016: 功能模块错误 (服务器探测、反射、CPU监控、依赖检测)
 *
 * 使用方式:
 *   LogTool.warn(ErrorType.CONFIG_ERROR, "配置加载失败");
 *   // 输出: [E20004] 配置加载失败
 */
public enum ErrorType {

    /** 文件监控错误 */
    FSWATCH_ERROR(20001, "File Watch Error"),

    /** 通用运行时错误 */
    RUNTIME_ERROR(20002, "Common Error"),

    /** 配置加载/解析错误 */
    CONFIG_ERROR(20004, "Config Error"),

    /** 插件执行错误 */
    PLUGIN_ERROR(20005, "Plugin Error"),

    /** HTTP 请求错误 */
    REQUEST_ERROR(20006, "Request Error"),

    /** Hook 点拦截错误 */
    HOOK_ERROR(20007, "Hook Error"),

    /** 云控注册失败 */
    REGISTER_ERROR(20008, "Cloud Control Registered Failed"),

    /** 云控心跳发送失败 */
    HEARTBEAT_ERROR(20009, "Cloud Control Send HeartBeat Failed"),

    /** 云控统计上报失败 */
    STATISTICSREPORT_ERROR(20010, "Cloud Control Statistics,Report Failed"),

    /** 云控日志上传失败 */
    HTTPAPPENDER_ERROR(20011, "Cloud Control Log Upload Failed"),

    /** 服务器探测错误 */
    DETECT_SERVER_ERROR(20012, "Detect Server Error"),

    /** 反射调用失败 */
    REFLECTION_ERROR(20013, "Reflex Failed"),

    /** CPU 使用率计算错误 */
    CPU_ERROR(20014, "Count Cpu Usage Failed"),

    /** 依赖信息查找失败 */
    DEPENDENCY_ERROR(20015, "Find Dependency Information Failed"),

    /** 依赖信息上报失败 */
    DEPENDENCY_REPORT_ERROR(20016, "Dependency Report Failed");

    /** 错误编码 */
    private int code;

    /** 错误描述 */
    private String message;

    ErrorType(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    /**
     * 返回格式化的错误信息: "编码:描述"
     * 例如: "20004:Config Error"
     */
    @Override
    public String toString() {
        return code + ":" + message;
    }
}
