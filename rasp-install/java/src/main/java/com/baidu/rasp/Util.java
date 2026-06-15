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
 * 中文说明: Util 提供安装器共享的小型工具方法, 当前用于定位当前 JVM 的 java 可执行文件。
 *
 * 所属位置: rasp-install/java/src/main/java/com/baidu/rasp/Util.java。
 * 阅读重点: 关注 java.home 到 bin/java 的路径拼接方式, 以及调用方对本机 JRE/JDK 布局的假设。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */

public class Util {
    public static String getJavaPath() {
        return System.getProperty("java.home") + "/bin/java";
    }
}
