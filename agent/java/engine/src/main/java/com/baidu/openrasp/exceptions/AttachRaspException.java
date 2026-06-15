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

package com.baidu.openrasp.exceptions;

/**
 * Attach 模式启动异常类
 *
 * 职责:
 * 处理 RASP Agent 通过 Attach 机制动态加载到运行中的 JVM 时发生的异常
 *
 * Attach 模式 vs Premain 模式:
 * - Premain: JVM 启动时通过 -javaagent 参数加载, 是标准方式
 * - Attach: JVM 运行时通过 Attach API 动态加载, 用于已运行的应用
 *
 * 常见异常场景:
 * - 目标 JVM 不支持 Attach API
 * - Agent JAR 路径无效
 * - 权限不足无法 Attach
 *
 * @author tyy
 * @create 2019-01-24
 */
public class AttachRaspException extends RuntimeException {

    /**
     * 构造器
     *
     * @param message Attach 启动异常描述信息
     */
    public AttachRaspException(String message) {
        super(message);
    }

}
