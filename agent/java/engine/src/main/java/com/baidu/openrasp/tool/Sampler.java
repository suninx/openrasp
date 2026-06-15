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

package com.baidu.openrasp.tool;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 请求采样器
 *
 * <p>职责说明：</p>
 * <ul>
 *   <li>实现基于时间窗口的请求采样</li>
 *   <li>限制每个时间窗口内的最大采样数量（burst）</li>
 *   <li>用于控制日志上报频率，避免高频日志导致的性能问题</li>
 * </ul>
 *
 * <p>工作原理：</p>
 * <ol>
 *   <li>每个时间窗口（interval 秒）重置计数器</li>
 *   <li>在窗口内，每次 check() 调用计数器加 1</li>
 *   <li>当计数器超过 burst 阈值时，返回 false（不采样）</li>
 *   <li>当时间窗口过期时，重置计数器</li>
 * </ol>
 *
 * <p>设计模式：令牌桶算法</p>
 *
 * @see Config#getResponseSamplerInterval()
 * @see Config#getResponseSamplerBurst()
 */
public class Sampler {

    /** 读写锁 */
    private Lock lock = new ReentrantLock();
    /** 下次重置计数器的时间戳（秒） */
    private long nextClearTime = 0;
    /** 当前窗口内的采样计数 */
    private int count = 0;
    /** 时间窗口大小（秒） */
    private int interval;
    /** 每个窗口最大采样数量 */
    private int burst;

    public Sampler() {
        update(0, 0);
    }

    public Sampler(int interval, int burst) {
        update(interval, burst);
    }

    public void update(int interval, int burst) {
        if (this.interval != interval || this.burst != burst) {
            lock.lock();
            if (this.interval != interval || this.burst != burst) {
                this.interval = interval;
                this.burst = burst;
                this.nextClearTime = 0;
                this.count = 0;
            }
            lock.unlock();
        }
    }

    public boolean check() {
        if (interval == 0 || burst == 0) {
            return false;
        }
        long time = System.currentTimeMillis() / 1000;
        if (time >= nextClearTime) {
            lock.lock();
            if (time >= nextClearTime) {
                count = 0;
                nextClearTime = time + interval;
                nextClearTime -= nextClearTime % interval;
            }
            lock.unlock();
        }
        if (count >= burst) {
            return false;
        }
        lock.lock();
        count++;
        lock.unlock();
        return true;
    }

}