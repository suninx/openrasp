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

package com.baidu.rasp;

import java.io.File;

/**
 * 中文说明: Util 解析安装/卸载命令行参数, 调度平台相关安装器或卸载器并输出结果码。
 *
 * 所属位置: rasp-install/java/src/main/java/com/baidu/rasp/Util.java。
 * 阅读重点: 关注公开入口、关键字段、调用方约束和失败时的降级行为。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */

public class Util {
    public static String getJavaPath() {
        return System.getProperty("java.home") + "/bin/java";
    }
}

