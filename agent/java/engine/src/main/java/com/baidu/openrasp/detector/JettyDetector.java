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

package com.baidu.openrasp.detector;

import com.baidu.openrasp.tool.model.ApplicationModel;

import java.lang.reflect.Method;
import java.security.ProtectionDomain;

/**
 * Eclipse Jetty 服务器探测器
 *
 * 标识类: org/eclipse/jetty/server/Server
 * 版本获取: 通过 ClassLoader.getPackage() 获取 org.eclipse.jetty.server 包的实现版本
 *
 * Jetty 是一个轻量级的 Java Web 服务器和 Servlet 容器,
 * 广泛用于嵌入式场景和微服务架构 (如 Eclipse IDE、Hadoop 等)
 */
public class JettyDetector extends ServerDetector {

    /**
     * 判断是否为 Jetty 标识类
     * org.eclipse.jetty.server.Server 是 Jetty 的核心服务器类
     */
    @Override
    public boolean isClassMatched(String className) {
        return "org/eclipse/jetty/server/Server".equals(className);
    }

    /**
     * 提取 Jetty 版本信息
     *
     * 通过反射调用 ClassLoader.getPackage("org.eclipse.jetty.server")
     * 获取 Package 对象, 再读取 implementationVersion 属性
     *
     * @param classLoader Jetty 类的 ClassLoader
     * @param domain      保护域
     * @return true 始终返回 true, 表示成功识别为 Jetty
     */
    @Override
    public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {
        String serverVersion = "";
        try {
            // 通过反射获取 Jetty Server 包信息
            Method getPackageMethod = ClassLoader.class.getDeclaredMethod("getPackage", String.class);
            getPackageMethod.setAccessible(true);
            Package jettyBootPackage = (Package) getPackageMethod.invoke(classLoader,
                    "org.eclipse.jetty.server");
            serverVersion = jettyBootPackage.getImplementationVersion();
        } catch (Throwable e) {
            logDetectError("handle jetty startup failed", e);
        }
        ApplicationModel.setServerInfo("jetty", serverVersion);
        return true;
    }

}
