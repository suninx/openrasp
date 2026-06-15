/**
 *
 */
package com.baidu.openrasp.detector;

import com.baidu.openrasp.tool.Reflection;
import com.baidu.openrasp.tool.model.ApplicationModel;

import java.lang.reflect.Method;
import java.security.ProtectionDomain;

/**
 * 东方通 TongWeb 应用服务器探测器 (旧版, 6.x 及以下)
 *
 * 标识类: com/tongweb/web/thor/Server
 * 版本获取: 通过反射调用 com.tongweb.web.thor.util.ServerInfo.getServerNumber()
 *
 * TongWeb 是北京东方通科技推出的国产 Java EE 应用服务器,
 * 通过了 Java EE 兼容性认证, 广泛应用于国内政府和金融行业
 *
 * 此探测器适用于 TongWeb 6.x 及以下版本 (基于 Thor 内核)
 *
 * @author baimo
 */
public class TongWebDetector extends ServerDetector {

	/**
	 * 判断是否为 TongWeb (旧版) 标识类
	 * com.tongweb.web.thor.Server 是 TongWeb Thor 内核的服务器接口
	 */
	@Override
	public boolean isClassMatched(String className) {
        return "com/tongweb/web/thor/Server".equals(className);
	}

	/**
	 * 提取 TongWeb 版本信息
	 *
	 * @param classLoader TongWeb 类的 ClassLoader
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
			// 通过反射获取 TongWeb ServerInfo 中的服务器版本号
			Class clazz = classLoader.loadClass("com.tongweb.web.thor.util.ServerInfo");
			version = (String) Reflection.invokeMethod(null, clazz, "getServerNumber", new Class[]{});
			ApplicationModel.setServerInfo("tongweb", version);
			return true;
		} catch (Throwable t) {
			logDetectError("handle Tongweb startup failed", t);
		}
		return false;
	}

}
