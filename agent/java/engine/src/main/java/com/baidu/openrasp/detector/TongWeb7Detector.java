package com.baidu.openrasp.detector;

import com.baidu.openrasp.tool.Reflection;
import com.baidu.openrasp.tool.model.ApplicationModel;

import java.security.ProtectionDomain;

/**
 * 东方通 TongWeb 7.x 应用服务器探测器
 *
 * 标识类: com/tongweb/catalina/Server
 * 版本获取: 通过反射调用 com.tongweb.catalina.util.ServerInfo.getServerNumber()
 *
 * TongWeb 7.x 采用了与 Tomcat 类似的 Catalina 架构,
 * 因此标识类路径与 TongWeb 6.x (Thor 内核) 不同
 *
 * 与 TongWebDetector 的区别:
 * - TongWebDetector: 适用于 6.x (Thor 内核, com.tongweb.web.thor)
 * - TongWeb7Detector: 适用于 7.x (Catalina 内核, com.tongweb.catalina)
 */
public class TongWeb7Detector extends ServerDetector{

    /**
     * 判断是否为 TongWeb 7.x 标识类
     * com.tongweb.catalina.Server 基于 Catalina 架构的服务器接口
     */
    @Override
    public boolean isClassMatched(String className) {
        return "com/tongweb/catalina/Server".equals(className);
    }

    /**
     * 提取 TongWeb 7.x 版本信息
     *
     * @param classLoader TongWeb 7.x 类的 ClassLoader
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
            // 通过反射获取 TongWeb 7.x Catalina 架构下的 ServerInfo 版本号
            Class clazz = classLoader.loadClass("com.tongweb.catalina.util.ServerInfo");
            version = (String) Reflection.invokeMethod(null, clazz, "getServerNumber", new Class[]{});
            ApplicationModel.setServerInfo("tongweb", version);
            return true;
        } catch (Throwable t) {
            logDetectError("handle Tongweb startup failed", t);
        }
        return false;
    }

}
