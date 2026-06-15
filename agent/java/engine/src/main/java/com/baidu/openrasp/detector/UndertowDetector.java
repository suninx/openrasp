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

import com.baidu.openrasp.tool.Reflection;
import com.baidu.openrasp.tool.model.ApplicationModel;

import java.security.ProtectionDomain;

/**
 * Undertow / Wildfly 服务器探测器
 *
 * 标识类: io/undertow/server/HttpHandler
 * 版本获取: 通过反射调用 io.undertow.Version.getVersionString()
 *
 * Undertow 是 JBoss 开发的轻量级高性能 Web 服务器,
 * 作为 Wildfly 应用服务器的默认 HTTP 处理引擎
 *
 * 与 JBoss EAP 的关系:
 * - Wildfly 使用 Undertow 作为 Web 容器, JBoss EAP 使用传统 Web 容器
 * - JBossEAPDetector 通过 isWildfly() 鉴别后, Wildfly 由此探测器负责
 */
public class UndertowDetector extends ServerDetector {

    /**
     * 判断是否为 Undertow 标识类
     * io.undertow.server.HttpHandler 是 Undertow HTTP 请求处理的核心接口
     */
    @Override
    public boolean isClassMatched(String className) {
        return "io/undertow/server/HttpHandler".equals(className);
    }

    /**
     * 提取 Undertow 版本信息
     *
     * @param classLoader Undertow 类的 ClassLoader
     * @param domain      保护域
     * @return true 始终返回 true, 表示成功识别为 Undertow
     */
    @Override
    public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {
        String version = "";
        try {
            if (classLoader == null) {
                classLoader = ClassLoader.getSystemClassLoader();
            }
            // 通过反射加载 io.undertow.Version 类获取版本字符串
            Class clazz = classLoader.loadClass("io.undertow.Version");
            version = (String) Reflection.invokeMethod(null, clazz, "getVersionString", new Class[]{});
        } catch (Exception e) {
            logDetectError("handle undertow startup failed", e);
        }
        ApplicationModel.setServerInfo("undertow", version);
        return true;
    }
}
