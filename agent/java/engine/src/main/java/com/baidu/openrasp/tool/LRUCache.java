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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * LRU（最近最少使用）缓存实现
 *
 * <p>职责说明：</p>
 * <ul>
 *   <li>基于 LinkedHashMap 实现 LRU 淘汰策略</li>
 *   <li>使用 ReentrantLock 保证线程安全</li>
 *   <li>主要用于 SQL 检测结果缓存，避免重复检测相同 SQL</li>
 * </ul>
 *
 * <p>设计模式：装饰器模式</p>
 * <p>在 LinkedHashMap 基础上添加线程安全和容量限制功能。</p>
 *
 * <p>使用场景：</p>
 * <ul>
 *   <li>SQL 注入检测结果缓存</li>
 *   <li>其他需要去重的检测场景</li>
 * </ul>
 *
 * @param <K> 缓存键类型
 * @param <V> 缓存值类型
 * @see Config#getSqlCacheCapacity()
 */
public class LRUCache<K, V> {

    /** HashMap 负载因子 */
    private static final float HASH_TABLE_LOAD_FACTOR = 0.75f;

    /** 底层 LinkedHashMap（accessOrder=true 实现 LRU） */
    private LinkedHashMap<K, V> map;
    /** 缓存最大容量 */
    private int cacheSize;
    /** 读写锁，保证线程安全 */
    private final Lock lock = new ReentrantLock();

    /**
     * Creates a new LRU cache.
     *
     * @param cacheSize the maximum number of entries that will be kept in this cache.
     */
    public LRUCache(int cacheSize) {
        this.cacheSize = cacheSize;
        int hashTableCapacity = (int) Math.ceil(cacheSize / HASH_TABLE_LOAD_FACTOR) + 1;
        map = new LinkedHashMap<K, V>(hashTableCapacity, HASH_TABLE_LOAD_FACTOR, true) {

            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > LRUCache.this.cacheSize;
            }
        };
    }

    /**
     * get an entry from the cache.
     *
     * @param key the key whose associated value is to be returned.
     * @return the value associated to this key, or null if no value with this key exists in the cache.
     */
    public V get(K key) {

        try {
            lock.lock();
            return map.get(key);
        } finally {
            lock.unlock();
        }

    }

    /**
     * Add an entry to this cache.
     *
     * @param key   the key with which the specified value is to be associated.
     * @param value a value to be associated with the specified key.
     */
    public void put(K key, V value) {
        try {
            lock.lock();
            map.put(key, value);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Clear the cache.
     */
    public void clear() {

        try {
            lock.lock();
            map.clear();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Return the existence of  in the cache.
     *
     * @param key the key with which the specified value is to be associated.
     */
    public boolean isContainsKey(K key) {

        try {
            lock.lock();
            return map.containsKey(key);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Return the Set of keys in the cache.
     */
    public Set<K> getKeySet() {

        try {
            lock.lock();
            return map.keySet();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Return the Set of Entries in the cache.
     */
    public Set<Map.Entry<K, V>> getEntrySet() {
        try {
            lock.lock();
            return map.entrySet();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Return the real size of the cache.
     */
    public int realSize() {
        try {
            lock.lock();
            return map.size();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Return the max size of the cache.
     */
    public int maxSize() {
        try {
            lock.lock();
            return this.cacheSize;
        } finally {
            lock.unlock();
        }
    }

    /**
     * remove element from the cache.
     */
    public void remove(K key) {
        try {
            lock.lock();
            map.remove(key);
        } finally {
            lock.unlock();
        }
    }


}
