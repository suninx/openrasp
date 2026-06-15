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

package com.baidu.openrasp.tool.model;

/**
 * 中文说明: NicModel 引擎通用工具、反射、采样、缓存和系统信息辅助能力。
 *
 * 所属位置: agent/java/engine/src/main/java/com/baidu/openrasp/tool/model/NicModel.java。
 * 阅读重点: 关注公开入口、关键字段、调用方约束和失败时的降级行为。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */

public class NicModel {
    private String name;
    private String ip;

    public NicModel(String name, String ip) {
        this.name = name;
        this.ip = ip;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

}
