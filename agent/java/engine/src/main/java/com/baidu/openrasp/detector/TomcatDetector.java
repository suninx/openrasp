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

import java.lang.reflect.Method;
import java.security.ProtectionDomain;

/**
 * Tomcat 服务器探测器
 *
 * 标识类: org/apache/catalina/Server
 * 版本获取: 通过反射调用 org.apache.catalina.util.ServerInfo.getServerNumber()
 *
 * 特殊处理:
 * - JBoss/Wildfly 底层也使用 Tomcat 的 Catalina 容器, 因此需要额外判断
 *   是否运行在 JBoss 环境中 (通过检查 ClassLoader 中是否存在 org.jboss 包)
 * - 如果检测到 JBoss 环境, 则不将当前实例标记为 Tomcat, 避免误报
 */
public class TomcatDetector extends ServerDetector {

    /**
     * 判断是否为 Tomcat 标识类
     * org.apache.catalina.Server 是 Tomcat Catalina 容器的核心接口
     */
    @Override
    public boolean isClassMatched(String className) {
        return "org/apache/catalina/Server".equals(className);
    }

    /**
     * 提取 Tomcat 版本信息
     *
     * @param classLoader 加载 Catalina 类的 ClassLoader
     * @param domain      保护域
     * @return true 表示成功识别为 Tomcat (且非 JBoss 环境)
     */
    @Override
    public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {
        String version = "";
        try {
            if (classLoader == null) {
                classLoader = ClassLoader.getSystemClassLoader();
            }
            // 通过反射加载 ServerInfo 工具类获取版本号
            Class clazz = classLoader.loadClass("org.apache.catalina.util.ServerInfo");
            if (!isJboss(classLoader)) {
                version = (String) Reflection.invokeMethod(null, clazz, "getServerNumber", new Class[]{});
            }
        } catch (Throwable t) {
            logDetectError("handle tomcat startup failed", t);
        }
        // 只有非 JBoss 环境才标记为 Tomcat
        if (!isJboss(classLoader)) {
            ApplicationModel.setServerInfo("tomcat", version);
            return true;
        }
        return false;
    }

    /**
     * 判断当前 ClassLoader 是否属于 JBoss 环境
     *
     * 检测原理: 通过反射检查 ClassLoader 中是否存在 "org.jboss" 或
     * "org.jboss.modules" 包。JBoss/Wildfly 虽然底层使用 Tomcat 的
     * Catalina 引擎, 但它们是独立的服务器, 需要由专门的探测器处理。
     *
     * @param classLoader 待检查的 ClassLoader
     * @return true 表示当前运行在 JBoss 环境中
     */
    private boolean isJboss(ClassLoader classLoader) {
        Package jbossBootPackage = null;
        try {
            Method getPackageMethod = ClassLoader.class.getDeclaredMethod("getPackage", String.class);
            getPackageMethod.setAccessible(true);
            jbossBootPackage = (Package) getPackageMethod.invoke(classLoader, "org.jboss");
            if (jbossBootPackage == null) {
                jbossBootPackage = (Package) getPackageMethod.invoke(classLoader, "org.jboss.modules");
            }
        } catch (Throwable e) {
            // 反射失败时忽略, 认为不是 JBoss 环境
        }
        return jbossBootPackage != null;
    }

}
