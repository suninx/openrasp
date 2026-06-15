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
 * Oracle WebLogic 服务器探测器
 *
 * 标识类: weblogic/servlet/internal/WebAppServletContext
 * 版本获取: 通过 ClassLoader.getPackage("weblogic").getImplementationVersion()
 *
 * WebLogic 是 Oracle 推出的商业 Java EE 应用服务器,
 * 广泛用于企业级大型应用部署
 */
public class WeblogicDetector extends ServerDetector {

    /**
     * 判断是否为 WebLogic 标识类
     * WebAppServletContext 是 WebLogic Servlet 容器的核心上下文类
     */
    @Override
    public boolean isClassMatched(String className) {
        return "weblogic/servlet/internal/WebAppServletContext".equals(className);
    }

    /**
     * 提取 WebLogic 版本信息
     *
     * @param classLoader WebLogic 类的 ClassLoader
     * @param domain      保护域
     * @return true 始终返回 true, 表示成功识别为 WebLogic
     */
    @Override
    public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {
        String serverVersion = "";
        try {
            // 通过 weblogic 包的实现版本获取服务器版本号
            Method getPackageMethod = ClassLoader.class.getDeclaredMethod("getPackage", String.class);
            getPackageMethod.setAccessible(true);
            Package weblogicBootPackage = (Package) getPackageMethod.invoke(classLoader, "weblogic");
            serverVersion = weblogicBootPackage.getImplementationVersion();
        } catch (Throwable t) {
            logDetectError("handle weblogic startup failed", t);
        }
        ApplicationModel.setServerInfo("weblogic", serverVersion);
        return true;
    }
}
