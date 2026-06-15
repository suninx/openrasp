/**
 *
 */
package com.baidu.openrasp.detector;

import com.baidu.openrasp.tool.Reflection;
import com.baidu.openrasp.tool.model.ApplicationModel;

import java.security.ProtectionDomain;

/**
 * 宝兰德 BES (BES Application Server) 探测器
 *
 * 标识类: com/bes/enterprise/webtier/Server
 * 版本获取: 通过反射调用 com.bes.enterprise.webtier.util.ServerInfo.getServerNumber()
 *
 * BES 是北京宝兰德软件推出的国产 Java EE 应用服务器,
 * 兼容 Java EE 规范, 主要应用于国内电信、金融等行业
 *
 * @author bes
 * @create 2020/03/20
 */
public class BESDetector extends ServerDetector {

    /**
     * 判断是否为 BES 标识类
     * com.bes.enterprise.webtier.Server 是 BES Web 容器的服务器接口
     */
    @Override
    public boolean isClassMatched(String className) {
        return "com/bes/enterprise/webtier/Server".equals(className);
    }

    /**
     * 提取 BES 版本信息
     *
     * @param classLoader BES 类的 ClassLoader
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
            // 通过反射获取 BES ServerInfo 中的服务器版本号
            Class clazz = classLoader.loadClass("com.bes.enterprise.webtier.util.ServerInfo");
            version = (String) Reflection.invokeMethod(null, clazz, "getServerNumber", new Class[]{});
            ApplicationModel.setServerInfo("bes", version);
            return true;
        } catch (Throwable t) {
            logDetectError("handle Tongweb startup failed", t);
        }
        return false;
    }

}
