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
 * 注解扫描异常类
 *
 * 职责:
 * 在扫描 Java 类中的特定注解时, 如果发生异常则抛出此异常
 *
 * 使用场景:
 * 当 RASP 需要扫描应用中的注解 (如 Servlet 注解) 时,
 * 如果类加载或注解解析失败, 抛出此异常
 *
 * @author anyang
 * @create 2018/08/30
 */
public class AnnotationScannerException extends RuntimeException {
    /**
     * 构造器, 包装原始异常
     *
     * @param cause 原始异常
     */
    public AnnotationScannerException(Throwable cause) {
        super(cause);
    }
}
