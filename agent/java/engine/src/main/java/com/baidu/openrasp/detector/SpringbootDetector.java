package com.baidu.openrasp.detector;

import com.baidu.openrasp.tool.model.ApplicationModel;

import java.security.ProtectionDomain;

/**
 * Spring Boot 启动方式标识探测器
 *
 * 标识类: org/apache/catalina/startup/Bootstrap
 *
 * 作用说明:
 * - 此探测器不负责识别具体的服务器类型, 而是用于区分 Tomcat 的启动方式
 * - 当检测到 Bootstrap 类时, 说明是 Tomcat 标准启动方式 (通过 catalina.sh)
 * - 如果此探测器未被触发 (即未加载 Bootstrap 类), 则说明是 Spring Boot
 *   内嵌 Tomcat 启动 (通过 java -jar 方式直接启动)
 *
 * 区分逻辑:
 * - 标准启动: TomcatDetector 先匹配 -> SpringbootDetector 设置 startUpInfo="true"
 * - 内嵌启动: TomcatDetector 匹配 -> SpringbootDetector 未触发 -> startUpInfo 保持默认值
 */
public class SpringbootDetector extends ServerDetector{

    /**
     * 判断是否为 Tomcat Bootstrap 启动类
     * org.apache.catalina.startup.Bootstrap 是 Tomcat 标准启动的入口类
     * Spring Boot 内嵌 Tomcat 不使用此类
     */
    @Override
    public boolean isClassMatched(String className) {
        return "org/apache/catalina/startup/Bootstrap".equals(className);
    }

    /**
     * 标记为标准 Tomcat 启动方式
     *
     * @param classLoader 类加载器 (未使用)
     * @param domain      保护域 (未使用)
     * @return false 始终返回 false, 不触发后续初始化流程 (由 TomcatDetector 负责)
     */
    @Override
    public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {
        // 标记为 Tomcat 标准启动方式 (而非 Spring Boot 内嵌 Tomcat)
        ApplicationModel.setStartUpInfo("true");
        return false;
    }
}
