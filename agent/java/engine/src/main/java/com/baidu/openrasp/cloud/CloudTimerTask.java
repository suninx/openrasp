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

/**
 * 云控定时任务抽象基类
 *
 * 设计模式: 模板方法模式 (Template Method Pattern)
 *
 * 职责:
 * 1. 提供通用的定时任务执行框架 (独立守护线程)
 * 2. 支持任务的生命周期管理: start/stop/suspend/resume
 * 3. 保证任务执行间隔的稳定性 (execute 失败不影响 sleep)
 * 4. 子类只需实现三个抽象方法: getSleepTime/execute/handleError
 *
 * 子类:
 * - KeepAlive: 心跳上报任务 (接收配置更新、插件更新)
 * - StatisticsReport: 统计数据上报任务 (上报请求量)
 * - DependencyReport: 依赖信息上报任务 (上报项目依赖)
 *
 * 线程安全: 使用 volatile 保证 isAlive 和 isSuspended 的可见性
 *
 * @author tyy
 * @create 2019-05-17
 */
public abstract class CloudTimerTask implements Runnable {

    /** 任务执行线程 */
    private Thread taskThread;

    /** 任务存活标志, 设为 false 时任务线程退出循环 */
    private volatile boolean isAlive = true;

    /** 任务暂停标志, 设为 true 时跳过 execute 但继续 sleep */
    private volatile boolean isSuspended = false;

    /**
     * 构造器, 创建守护线程
     *
     * @param name 线程名称, 用于调试和日志
     */
    public CloudTimerTask(String name) {
        taskThread = new Thread(this);
        taskThread.setName(name);
        taskThread.setDaemon(true);  // 设为守护线程, JVM 退出时自动终止
    }

    /** 启动任务线程 (仅在未启动时有效) */
    public void start() {
        if (!taskThread.isAlive()) {
            taskThread.start();
        }
    }

    /** 中断任务线程 */
    public void interrupt() {
        taskThread.interrupt();
    }

    /** 停止任务 (设置 isAlive=false, 等待当前循环结束后退出) */
    public void stop() {
        this.isAlive = false;
    }

    /** 暂停任务 (跳过 execute 执行, 但线程继续运行) */
    public void suspend() {
        this.isSuspended = true;
    }

    /** 恢复任务执行 */
    public void resume() {
        this.isSuspended = false;
    }

    /**
     * 任务主循环
     *
     * 执行逻辑:
     * 1. 检查 isAlive 标志
     * 2. 如果未暂停, 执行 execute()
     * 3. 执行失败时调用 handleError() 但不退出循环
     * 4. 无论 execute 是否成功, 都执行 Thread.sleep(getSleepTime())
     *    这样设计是为了避免请求失败后立即重试导致的风暴
     * 5. 第一次执行不等待 (sleep 在 execute 之后)
     */
    public void run() {
        while (isAlive) {
            try {
                if (!isSuspended) {
                    try {
                        if (taskThread.isInterrupted()) {
                            Thread.interrupted();
                        }
                        execute();
                    } catch (Throwable t) {
                        handleError(t);
                    }
                }
                try {
                    // 和上面分开处理, 避免心跳失败不走 sleep
                    // 不能放到 execute 之前, 会导致第一次心跳不能马上运行
                    Thread.sleep(getSleepTime() * 1000);
                } catch (Throwable t) {
                    if (!(t instanceof InterruptedException)) {
                        handleError(t);
                    }
                }
            } catch (Throwable t) {
                System.out.println("OpenRASP cloud task failed: " + t.getMessage());
                t.printStackTrace();
            }
        }
    }

    /**
     * 获取任务执行间隔时间 (秒)
     *
     * @return 间隔秒数
     */
    abstract public long getSleepTime();

    /**
     * 执行具体的定时任务逻辑
     * 由子类实现具体业务
     */
    abstract public void execute();

    /**
     * 处理任务执行过程中的异常
     *
     * @param t 捕获的异常
     */
    abstract public void handleError(Throwable t);

    /**
     * 设置任务存活标志
     *
     * @param alive true 表示继续运行, false 表示停止
     */
    public void setAlive(boolean alive) {
        isAlive = alive;
    }
}
