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

import com.baidu.openrasp.HookHandler;
import org.apache.log4j.Logger;

import java.security.ProtectionDomain;
import java.util.ArrayList;

/**
 * 服务器探测器管理器 (单例模式)
 *
 * 职责:
 * 1. 统一管理和持有所有服务器探测器实例
 * 2. 在 JVM 加载新类时, 遍历所有探测器检查是否匹配目标服务器的标识类
 * 3. 一旦匹配成功, 触发对应探测器的初始化流程
 *
 * 支持的服务器类型 (共 14 种):
 * - 主流服务器: Tomcat, Jetty, JBoss, JBoss EAP, WebLogic, WebSphere, Resin
 * - 轻量级/嵌入式: Undertow, Spring Boot (内嵌 Tomcat 标识)
 * - 国产服务器: TongWeb, TongWeb7, BES, PasWeb
 * - RPC 框架: Dubbo
 *
 * 调用入口: ClassTransformer.transform() -> ServerDetectorManager.detectServer()
 */
public class ServerDetectorManager {

    private static final Logger LOGGER = Logger.getLogger(ServerDetectorManager.class.getName());

    /** 单例实例 */
    private static final ServerDetectorManager instance = new ServerDetectorManager();

    /** 探测器列表, 按注册顺序依次检查 */
    private ArrayList<ServerDetector> detectors = new ArrayList<ServerDetector>();

    /**
     * 私有构造器, 注册所有内置的服务器探测器
     * 探测顺序会影响首次匹配结果 (Tomcat 优先, 因为 Spring Boot 内嵌 Tomcat 也使用相同标识类)
     */
    private ServerDetectorManager() {
        detectors.add(new TomcatDetector());      // Apache Tomcat
        detectors.add(new JBossDetector());       // JBoss AS
        detectors.add(new JBossEAPDetector());    // JBoss EAP (排除 Wildfly)
        detectors.add(new JettyDetector());       // Eclipse Jetty
        detectors.add(new WeblogicDetector());    // Oracle WebLogic
        detectors.add(new ResinDetector());       // Caucho Resin
        detectors.add(new WebsphereDetector());   // IBM WebSphere
        detectors.add(new UndertowDetector());    // JBoss Undertow / WildFly
        detectors.add(new DubboDetector());       // Alibaba Dubbo RPC
        detectors.add(new SpringbootDetector());  // Spring Boot 内置 Tomcat 标识
        detectors.add(new TongWebDetector());     // 东方通 TongWeb (旧版)
        detectors.add(new TongWeb7Detector());    // 东方通 TongWeb 7.x
        detectors.add(new BESDetector());         // 宝兰德 BES 应用服务器
        detectors.add(new PasWebDetector());      // 普元 PasWeb 应用服务器
    }

    /**
     * 获取单例实例
     *
     * @return ServerDetectorManager 单例
     */
    public static ServerDetectorManager getInstance() {
        return instance;
    }

    /**
     * 探测给定类是否为某个服务器的标识类
     *
     * 工作流程:
     * 1. 遍历所有已注册的探测器
     * 2. 调用 isClassMatched() 检查类名是否匹配
     * 3. 匹配成功则调用 handleServer() 完成服务器初始化
     *
     * @param className   被 JVM 加载的类名 (内部格式, 如 "org/apache/catalina/Server")
     * @param classLoader 加载该类的 ClassLoader
     * @param domain      该类的保护域, 包含代码来源 JAR 路径
     */
    public void detectServer(String className, ClassLoader classLoader, ProtectionDomain domain) {
        try {
            for (ServerDetector detector : detectors) {
                if (detector.isClassMatched(className) && detector.handleServer(className, classLoader, domain)) {
                    HookHandler.LOGGER.info("detect server class: " + className);
                }
            }
        } catch (Throwable e) {
            e.printStackTrace();
            LOGGER.warn("detect class " + className + " failed", e);
        }
    }

    /**
     * 检查给定类名是否被任何探测器匹配
     * 用于 Transformer 中快速判断是否需要进一步处理
     *
     * @param className 类的内部名格式
     * @return true 表示至少有一个探测器匹配该类名
     */
    public boolean isClassMatched(String className) {
        for (ServerDetector detector : detectors) {
            if (detector.isClassMatched(className)) {
                return true;
            }
        }
        return false;
    }

}
