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

import java.util.concurrent.*;

/**
 * 异步 HTTP 请求线程池
 *
 * 职责:
 * 为 HttpAppender 提供异步发送日志到云控中心的线程池
 * 使用 CachedThreadPool, 根据请求量自动伸缩线程数
 *
 * 所有线程设置为守护线程, JVM 退出时自动终止
 *
 * @author anyang
 * @create 2018/09/19
 */
public class ThreadPool {

    /** 缓存线程池, 空闲线程 60 秒后自动回收 */
    private final ExecutorService threadPool;

    public ThreadPool() {
        threadPool = Executors.newCachedThreadPool(new CustomThreadFactory());
    }

    /**
     * 获取线程池实例
     *
     * @return ExecutorService 线程池
     */
    public ExecutorService getThreadPool() {
        return threadPool;
    }

    /**
     * 自定义线程工厂, 创建守护线程
     */
    class CustomThreadFactory implements ThreadFactory {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = Executors.defaultThreadFactory().newThread(r);
            t.setDaemon(true);
            return t;
        }
    }
}