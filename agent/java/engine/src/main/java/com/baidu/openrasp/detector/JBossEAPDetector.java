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
 * JBoss EAP (Enterprise Application Platform) 探测器
 *
 * 标识类: org/jboss/modules/Main
 * 版本获取: 通过 ClassLoader.getPackage("org.jboss.modules").getSpecificationVersion()
 *
 * JBoss EAP 是 JBoss AS 的商业版本, 基于 JBoss Modules 模块化系统启动
 *
 * 特殊处理:
 * - JBoss EAP 和 Wildfly 共享相同的启动标识类 org/jboss/modules/Main
 * - 需要通过 isWildfly() 方法区分: 如果是 Wildfly 则返回 false, 不做处理
 * - Wildfly 由 UndertowDetector 负责处理
 */
public class JBossEAPDetector extends ServerDetector {

    /**
     * 判断是否为 JBoss EAP 标识类
     * org.jboss.modules.Main 是 JBoss Modules 框架的启动入口
     * JBoss EAP 6.x+ 和 Wildfly 都使用此入口类
     */
    @Override
    public boolean isClassMatched(String className) {
        return "org/jboss/modules/Main".equals(className);
    }

    /**
     * 提取 JBoss EAP 版本信息
     *
     * @param classLoader JBoss Modules 类的 ClassLoader
     * @param domain      保护域, 用于 Wildfly 鉴别
     * @return true 表示识别为 JBoss EAP; false 表示识别为 Wildfly (跳过)
     */
    @Override
    public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {
        // 如果是 Wildfly 服务器, 交给 UndertowDetector 处理, 此处跳过
        if (isWildfly(domain)){
            return false;
        }
        String serverVersion = "";
        try {
            // 通过 org.jboss.modules 包获取 EAP 版本
            Method getPackageMethod = ClassLoader.class.getDeclaredMethod("getPackage", String.class);
            getPackageMethod.setAccessible(true);
            Package jbossBootPackage = (Package) getPackageMethod.invoke(classLoader, "org.jboss.modules");
            serverVersion = jbossBootPackage.getSpecificationVersion();
        } catch (Throwable t) {
            logDetectError("handle jboss eap startup failed", t);
        }
        ApplicationModel.setServerInfo("jboss eap", serverVersion);
        return true;
    }

}