package com.baidu.openrasp.detector;

import com.baidu.openrasp.tool.Reflection;
import com.baidu.openrasp.tool.model.ApplicationModel;
import java.security.ProtectionDomain;

/**
 * 普元 PasWeb 应用服务器探测器
 *
 * 标识类: com/primeton/pas/container/Server
 * 版本获取: 通过反射调用 com.primeton.pas.container.util.ServerInfo.getServerNumber()
 *
 * PasWeb 是普元信息技术推出的国产 Java EE Web 应用服务器,
 * 主要应用于国内企业级 SOA 和微服务架构场景
 *
 * @Author LiuJM
 * @Date 2023-10-12
 * @Version 1.0
 */
public class PasWebDetector extends ServerDetector {

    /**
     * 判断是否为 PasWeb 标识类
     * com.primeton.pas.container.Server 是 PasWeb 容器的服务器接口
     */
    @Override
    public boolean isClassMatched(String className) {
        return "com/primeton/pas/container/Server".equals(className);
    }

    /**
     * 提取 PasWeb 版本信息
     *
     * @param classLoader PasWeb 类的 ClassLoader
     * @param domain      保护域
     * @return true 表示成功识别; false 表示版本提取失败
     */
    @Override
    public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {
        String version = "";
        try {
            if (classLoader == null) {
                classLoader = ClassLoader.getSystemClassLoader();
            }
            // 通过反射获取 PasWeb ServerInfo 中的服务器版本号
            Class clazz = classLoader.loadClass("com.primeton.pas.container.util.ServerInfo");
            version = (String) Reflection.invokeMethod(null, clazz, "getServerNumber", new Class[]{});
            ApplicationModel.setServerInfo("pasweb", version);
            return true;
        } catch (Throwable t) {
            logDetectError("handle pasweb startup failed", t);
        }
        return false;
    }


}