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
 * 安全异常类 - 用于 Hook 点拦截
 *
 * 职责:
 * 当 RASP 检测到恶意请求时, 通过抛出此异常来阻断攻击操作
 *
 * 设计特点:
 * 1. 继承 RuntimeException, 无需显式捕获
 * 2. 重写 getStackTrace() 返回空数组, 避免生成堆栈信息的性能开销
 *    (安全拦截是高频操作, 堆栈生成代价较大)
 * 3. 被 HookHandler 在检测到攻击时抛出, 由应用服务器的错误处理机制捕获
 *
 * 使用场景:
 *   HookHandler.doCheck() -> 检测到 SQL 注入 -> throw new SecurityException("SQL injection detected")
 *   -> 应用服务器返回 403/500 错误页面
 *
 * @author tyy
 * @create 2017-04-10
 */
public class SecurityException extends RuntimeException {

    /**
     * 默认构造器
     */
    public SecurityException() {
        super();
    }

    /**
     * 带消息的构造器
     *
     * @param message 安全异常描述信息
     */
    public SecurityException(String message) {
        super(message);
    }

    /**
     * 重写 getStackTrace, 返回空数组
     * 避免在高频拦截场景下生成堆栈信息的性能开销
     */
    @Override
    public StackTraceElement[] getStackTrace() {
        return new StackTraceElement[0];
    }
}
