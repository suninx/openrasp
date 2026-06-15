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

package com.baidu.openrasp;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.lang.instrument.Instrumentation;
import java.net.URL;
import java.net.URLDecoder;
import java.util.jar.JarFile;


/**
 * JAR 文件操作工具类
 *
 * 职责:
 * 1. 将 RASP Agent JAR 添加到 Bootstrap ClassPath, 确保优先加载
 * 2. 获取 Agent JAR 文件的路径和所在目录路径
 *
 * 为什么需要添加到 Bootstrap ClassPath:
 * - RASP 需要 Hook Java 核心类 (如 java.lang.Runtime, java.io.File 等)
 * - 这些核心类由 Bootstrap ClassLoader 加载
 * - 如果 RASP 的 Hook 类不在 Bootstrap ClassPath 中,
 *   会导致 ClassNotFoundException 或 LinkageError
 *
 * @author tyy
 * @create 2017-03-29
 */
public class JarFileHelper {

    /**
     * 将 RASP Agent JAR 添加到 Bootstrap ClassLoader 的搜索路径
     *
     * @param inst Instrumentation 实例
     */
    public static void addJarToBootstrap(Instrumentation inst) throws IOException {
        String localJarPath = getLocalJarPath();
        inst.appendToBootstrapClassLoaderSearch(new JarFile(localJarPath));
    }

    /**
     * 获取当前 Agent JAR 文件的绝对路径
     *
     * 通过 Agent 类的 ProtectionDomain 获取代码来源位置,
     * 并处理 URL 编码 (如 + 号需要特殊处理)
     *
     * @return JAR 文件的绝对路径
     */
    public static String getLocalJarPath() {
        URL localUrl = Agent.class.getProtectionDomain().getCodeSource().getLocation();
        String path = null;
        try {
            path = URLDecoder.decode(
                    localUrl.getFile().replace("+", "%2B"), "UTF-8");
        } catch (UnsupportedEncodingException e) {
            System.err.println("[OpenRASP] Failed to get jarFile path.");
            e.printStackTrace();
        }
        return path;
    }

    /**
     * 获取 Agent JAR 文件所在的目录路径
     *
     * @return JAR 文件所在目录的绝对路径
     */
    public static String getLocalJarParentPath() {
        String jarPath = getLocalJarPath();
        return jarPath.substring(0, jarPath.lastIndexOf("/"));
    }

}
