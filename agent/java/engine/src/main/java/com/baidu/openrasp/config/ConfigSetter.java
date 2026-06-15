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

package com.baidu.openrasp.config;

/**
 * 配置设置器抽象基类
 *
 * <p>职责说明：</p>
 * <ul>
 *   <li>定义配置项的设置接口（setValue）</li>
 *   <li>提供默认值设置逻辑（setDefaultValue）</li>
 *   <li>每个配置项通过匿名内部类实现具体的校验和设置逻辑</li>
 * </ul>
 *
 * <p>设计模式：模板方法模式（Template Method Pattern）</p>
 * <p>setDefaultValue() 是模板方法，调用子类实现的 setValue() 和 getDefaultValue()</p>
 *
 * @param <T> 配置值类型（通常为 String，部分为 Map 或 List）
 * @see ConfigItem
 */
public abstract class ConfigSetter<T> {

    /** 配置项名称（对应 openrasp.yml 中的 key） */
    String itemName;

    /**
     * 构造函数
     *
     * @param itemName 配置项名称
     */
    public ConfigSetter(String itemName) {
        this.itemName = itemName;
    }

    /**
     * 设置配置值
     *
     * <p>实现要求：</p>
     * <ul>
     *   <li>进行类型转换（String -> 目标类型）</li>
     *   <li>进行值范围校验</li>
     *   <li>校验失败抛出 ConfigLoadException</li>
     * </ul>
     *
     * @param value 配置值
     */
    abstract void setValue(T value);

    /**
     * 设置默认值
     *
     * @return 是否设置成功
     */
    boolean setDefaultValue() {
        try {
            setValue(getDefaultValue());
        } catch (Throwable t) {
            Config.LOGGER.warn("set default value of " + itemName + " failed:" + t.getMessage(), t);
            return false;
        }
        return true;
    }

    /**
     * 获取默认值
     *
     * @return 默认配置值
     */
    abstract T getDefaultValue();
}
