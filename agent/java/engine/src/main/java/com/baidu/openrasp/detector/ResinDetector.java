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

import java.security.ProtectionDomain;

/**
 * Caucho Resin 服务器探测器
 *
 * 标识类: com/caucho/server/resin/Resin
 * 版本获取: 读取 com.caucho.Version 类的静态字段 VERSION
 *
 * Resin 是 Caucho Technology 开发的高性能 Java 应用服务器,
 * 以其高并发处理能力著称
 */
public class ResinDetector extends ServerDetector {

    /**
     * 判断是否为 Resin 标识类
     * com.caucho.server.resin.Resin 是 Resin 服务器的主类
     */
    @Override
    public boolean isClassMatched(String className) {
        return "com/caucho/server/resin/Resin".equals(className);
    }

    /**
     * 提取 Resin 版本信息
     *
     * 通过加载 com.caucho.Version 类并读取其 VERSION 静态字段获取版本号
     *
     * @param classLoader Resin 类的 ClassLoader
     * @param domain      保护域
     * @return true 始终返回 true, 表示成功识别为 Resin
     */
    @Override
    public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {
        String serverVersion = "";
        try {
            // 通过反射读取 com.caucho.Version.VERSION 静态字段
            Class versionClass = classLoader.loadClass("com.caucho.Version");
            serverVersion = (String) versionClass.getField("VERSION").get(null);
        } catch (Throwable t) {
            logDetectError("handle jetty startup failed", t);
        }
        ApplicationModel.setServerInfo("resin", serverVersion);
        return true;
    }
}
