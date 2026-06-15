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
 * Alibaba Dubbo RPC 框架探测器
 *
 * 标识类: com/alibaba/dubbo/rpc/filter/GenericFilter
 * 版本获取: 通过 ClassLoader.getPackage("com.alibaba.dubbo.rpc").getImplementationVersion()
 *
 * Dubbo 是阿里巴巴开源的高性能 RPC 框架,
 * 此探测器用于检测 Dubbo 框架的存在和版本, 作为扩展信息记录
 *
 * 注意: Dubbo 不是 Web 服务器, 探测结果通过 setExtraInfo() 记录,
 * 而非 setServerInfo(), 不会影响主服务器类型的判定
 */
public class DubboDetector extends ServerDetector {

    /**
     * 判断是否为 Dubbo 标识类
     * com.alibaba.dubbo.rpc.filter.GenericFilter 是 Dubbo RPC 过滤器的通用实现类
     * 在 Dubbo 服务启动时会被加载
     */
    @Override
    public boolean isClassMatched(String className) {
        return "com/alibaba/dubbo/rpc/filter/GenericFilter".equals(className);
    }

    /**
     * 提取 Dubbo 版本信息
     *
     * @param classLoader Dubbo 类的 ClassLoader
     * @param domain      保护域
     * @return true 始终返回 true, 表示成功识别 Dubbo 框架
     */
    @Override
    public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {
        String serverVersion = "";
        try {
            // 通过反射获取 Dubbo RPC 包的实现版本
            Method getPackageMethod = ClassLoader.class.getDeclaredMethod("getPackage", String.class);
            getPackageMethod.setAccessible(true);
            Package dubboBootPackage = (Package) getPackageMethod.invoke(classLoader,
                    "com.alibaba.dubbo.rpc");
            if (dubboBootPackage != null) {
                serverVersion = dubboBootPackage.getImplementationVersion();
            }
        } catch (Throwable e) {
            logDetectError("handle dubbo startup failed", e);
        }
        // Dubbo 作为扩展信息记录, 不设置为主服务器类型
        ApplicationModel.setExtraInfo("dubbo", serverVersion);
        return true;
    }
}
