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
 * 配置加载异常类
 *
 * 职责:
 * 在加载 RASP 配置文件 (openrasp.yml) 或云控下发配置时发生的错误
 *
 * 常见异常场景:
 * - 配置文件格式错误 (YAML 语法不合法)
 * - 配置项值类型不匹配
 * - 必要配置项缺失
 * - 配置文件读取权限不足
 *
 * @author tyy
 * @create 2017-09-21
 */
public class ConfigLoadException extends RuntimeException {

    /**
     * 构造器 (带消息和原始异常)
     *
     * @param message 异常描述
     * @param cause   原始异常
     */
    public ConfigLoadException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * 构造器 (仅原始异常)
     *
     * @param cause 原始异常
     */
    public ConfigLoadException(Throwable cause) {
        super(cause);
    }

    /**
     * 构造器 (仅消息)
     *
     * @param message 加载配置异常描述信息
     */
    public ConfigLoadException(String message) {
        super(message);
    }

}
