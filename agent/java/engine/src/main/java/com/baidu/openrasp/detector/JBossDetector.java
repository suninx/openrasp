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

import java.io.File;
import java.lang.reflect.Method;
import java.net.URLDecoder;
import java.security.ProtectionDomain;

/**
 * JBoss AS 服务器探测器
 *
 * 标识类: org/jboss/Main
 * 版本获取: 通过 ClassLoader.getPackage("org.jboss").getSpecificationVersion()
 *
 * JBoss AS (Application Server) 是 Red Hat 推出的 Java EE 应用服务器,
 * 此探测器用于检测 JBoss AS 4.x/5.x/6.x 版本
 *
 * 特殊处理:
 * - 自动从 JAR 路径推算 JBoss Home 目录并设置系统属性 jboss.home.dir
 * - 路径向上两级 (parentFile.getParentFile()) 因为标识类位于 bin/run.jar 中
 */
public class JBossDetector extends ServerDetector {

    /**
     * 判断是否为 JBoss AS 标识类
     * org.jboss.Main 是 JBoss AS 4.x/5.x/6.x 的启动入口类
     */
    @Override
    public boolean isClassMatched(String className) {
        return "org/jboss/Main".equals(className);
    }

    /**
     * 提取 JBoss AS 版本信息
     *
     * @param classLoader JBoss 类的 ClassLoader
     * @param domain      保护域, 用于推算 JBoss Home 目录
     * @return true 始终返回 true, 表示成功识别为 JBoss
     */
    @Override
    public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {
        String serverVersion = "";
        try {
            // 从代码来源路径推算 JBoss Home 目录
            // 例如: /opt/jboss/bin/run.jar -> /opt/jboss
            String path = domain.getCodeSource().getLocation().getFile();
            path = URLDecoder.decode(path, "UTF-8");
            File runJar = new File(path);
            File homeFile = runJar.getParentFile().getParentFile();
            // 设置 jboss.home.dir 系统属性供后续使用
            System.setProperty("jboss.home.dir", homeFile.getCanonicalPath());
            // 通过包信息获取 JBoss 规范版本
            Method getPackageMethod = ClassLoader.class.getDeclaredMethod("getPackage", String.class);
            getPackageMethod.setAccessible(true);
            Package jbossBootPackage = (Package) getPackageMethod.invoke(classLoader, "org.jboss");
            serverVersion = jbossBootPackage.getSpecificationVersion();
        } catch (Throwable t) {
            logDetectError("handle jboss startup failed", t);
        }
        ApplicationModel.setServerInfo("jboss", serverVersion);
        return true;
    }
}
