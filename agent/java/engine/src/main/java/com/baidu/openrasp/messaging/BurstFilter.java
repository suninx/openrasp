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

import org.apache.log4j.spi.Filter;
import org.apache.log4j.spi.LoggingEvent;


/**
 * 日志限速过滤器 (令牌桶算法)
 *
 * 职责:
 * 使用令牌桶 (Token Bucket) 算法限制日志输出频率,
 * 防止在攻击高峰期产生过多日志导致磁盘空间或网络带宽耗尽
 *
 * 工作原理:
 * 1. 初始化时创建容量为 maxBurst 的令牌桶
 * 2. 每条日志消费一个令牌
 * 3. 当令牌用尽时, 后续日志被拒绝 (返回 DENY)
 * 4. 经过 refillInterval 秒后, 令牌桶自动重置为满容量
 *
 * 配置参数:
 * - maxBurst: 令牌桶最大容量 (即每个周期内允许的最大日志数)
 * - refillInterval: 令牌补充间隔 (秒)
 * - refillAmount: 每次补充的令牌数 (当前未使用, 采用全量重置策略)
 *
 * @author lxk
 * @create 2017-04-10
 */
public class BurstFilter extends Filter {

    private long refillAmount;
    private long refillInterval;
    private long maxBurst;
    private TokenBucket tokenBucket;

    public long getRefillAmount() {
        return refillAmount;
    }

    public void setRefillAmount(long refillAmount) {
        this.refillAmount = refillAmount;
    }

    public long getRefillInterval() {
        return refillInterval;
    }

    public void setRefillInterval(long refillInterval) {
        this.refillInterval = refillInterval;
    }

    public long getMaxBurst() {
        return maxBurst;
    }

    public void setMaxBurst(long maxBurst) {
        this.maxBurst = maxBurst;
    }

    static class TokenBucket {

        private long refillInterval;
        private long capacity;
        private long currentTokenAmount;
        private long lastConsumedTime;

        /**
         * @param refillInterval
         * @param capacity
         */
        public TokenBucket(long refillInterval, long capacity) {
            this.refillInterval = refillInterval;
            this.capacity = capacity;
            this.currentTokenAmount = capacity;
            lastConsumedTime = System.currentTimeMillis();
        }

        /**
         * 消费一个Token
         *
         * @return
         */
        public synchronized boolean consume() {
            refill();
            boolean isEmpty = currentTokenAmount <= 0;

            if (!isEmpty) {
                currentTokenAmount--;
                lastConsumedTime = System.currentTimeMillis();
            }

            return isEmpty;
        }

        /**
         * 重新分配Token
         */
        private void refill() {
            long currentTime = System.currentTimeMillis();
            long elapsedTimeFromLastConsumed = (currentTime - lastConsumedTime) / 1000;

            if (elapsedTimeFromLastConsumed >= refillInterval) {
                currentTokenAmount = capacity;
            }
        }
    }

    /**
     * @param event 需进行裁决的loggingEvent
     * @return 裁决结果
     */
    @Override
    public int decide(LoggingEvent event) {
        if (tokenBucket == null) {
            tokenBucket = new TokenBucket(refillInterval, maxBurst);
        }

        return tokenBucket.consume() ? Filter.DENY : Filter.NEUTRAL;
    }
}
