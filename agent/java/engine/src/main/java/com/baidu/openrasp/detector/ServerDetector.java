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
import com.baidu.openrasp.cloud.CloudManager;
import com.baidu.openrasp.cloud.Register;
import com.baidu.openrasp.cloud.utils.CloudUtils;
import com.baidu.openrasp.messaging.ErrorType;
import com.baidu.openrasp.messaging.LogTool;
import com.baidu.openrasp.plugin.checker.CheckParameter;
import com.baidu.openrasp.tool.cpumonitor.CpuMonitorManager;
import com.baidu.openrasp.tool.model.ApplicationModel;
import org.apache.commons.io.IOUtils;
import org.apache.log4j.Logger;

import java.io.File;
import java.io.FileFilter;
import java.io.FileReader;
import java.net.URLDecoder;
import java.security.ProtectionDomain;

/**
 * 服务器探测器抽象基类
 *
 * 设计模式: 模板方法模式 (Template Method Pattern)
 *
 * 职责:
 * 1. 定义服务器探测的统一接口规范 (isClassMatched + handleServerInfo)
 * 2. 在探测到目标服务器后, 自动完成以下初始化流程:
 *    - 启用 Hook 钩子拦截 (HookHandler.enableHook)
 *    - 向云控中心注册当前 Agent (sendRegister)
 *    - 启动 CPU 监控线程 (CpuMonitorManager.start)
 * 3. 根据服务器类型执行对应的基线安全检测 (checkServerPolicy)
 * 4. 提供 Wildfly 与 JBoss EAP 的鉴别能力 (isWildfly)
 *
 * 子类职责:
 * - isClassMatched(): 判断给定类名是否为该服务器的标识类
 * - handleServerInfo(): 提取服务器版本信息并注册到 ApplicationModel
 *
 * 探测流程:
 *   ClassTransformer.transform()
 *     -> ServerDetectorManager.detectServer()
 *       -> 遍历所有 Detector 子类
 *         -> isClassMatched(className) 匹配标识类
 *         -> handleServer() 触发初始化
 *           -> handleServerInfo() 获取版本
 *           -> enableHook = true
 *           -> sendRegister() 云控注册或基线检测
 *           -> CpuMonitorManager.start()
 */
public abstract class ServerDetector {

    private static final Logger LOGGER = Logger.getLogger(ServerDetector.class.getName());

    /**
     * 处理服务器探测的统一入口方法
     *
     * 工作流程:
     * 1. 调用子类实现的 handleServerInfo 获取服务器信息
     * 2. 探测成功后, 启用 Hook 拦截、发送注册请求、启动 CPU 监控
     *
     * @param className   被 JVM 加载的类的全限定名
     * @param classLoader 加载该类的 ClassLoader
     * @param domain      该类的保护域, 包含代码来源位置信息
     * @return true 表示成功识别并初始化了目标服务器
     */
    public synchronized boolean handleServer(String className, ClassLoader classLoader, ProtectionDomain domain) {
        boolean isDetected = handleServerInfo(classLoader, domain);
        if (isDetected) {
            // 探测成功, 启用所有 Hook 点拦截
            HookHandler.enableHook.set(true);
            // 向云控中心注册或执行本地基线检测
            sendRegister();
            // 启动 CPU 使用率监控
            CpuMonitorManager.start();
        }
        return isDetected;
    }

    /**
     * 判断给定类名是否为当前服务器的标识类
     * 例如 Tomcat 标识类为 "org/apache/catalina/Server"
     *
     * @param className 类的全限定名 (以 / 分隔的内部名格式)
     * @return true 表示该类是目标服务器的标识类
     */
    public abstract boolean isClassMatched(String className);

    /**
     * 处理服务器信息提取的核心逻辑, 由子类实现
     * 负责获取服务器版本号并通过 ApplicationModel.setServerInfo() 注册
     *
     * @param classLoader 服务器核心类的 ClassLoader
     * @param domain      保护域信息
     * @return true 表示成功识别该服务器
     */
    public abstract boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain);

    /**
     * 发送注册请求或执行本地基线检测
     *
     * 两种模式:
     * 1. 云控模式 (cloud.enable=true): 创建 Register 对象向云控中心注册,
     *    注册成功后回调 CloudManager.init() 初始化心跳和统计上报
     * 2. 本地模式: 在独立守护线程中执行服务器基线安全检测,
     *    避免在 Transformer 线程中提前加载需要 Hook 的类导致死锁
     */
    protected void sendRegister() {
        if (CloudUtils.checkCloudControlEnter()) {
            // 云控模式: 异步注册, 成功后初始化云控管理器
            new Register(new Register.RegisterCallback() {
                @Override
                public void call() {
                    CloudManager.init();
                }
            });
        } else {
            // 本地模式: 避免基线检测在 transformer 线程中造成提前加载需要 hook 的类
            Thread policyThread = new Thread() {
                @Override
                public void run() {
                    checkServerPolicy();
                }
            };
            policyThread.setDaemon(true);
            policyThread.start();
        }
    }

    /**
     * 服务器基线安全检测
     *
     * 根据已识别的服务器名称, 触发对应的基线检测规则:
     * - 检查服务器配置是否符合安全规范
     * - 检测是否存在已知的安全风险配置
     *
     * 支持的服务器类型:
     * tomcat, jboss, jetty, resin, websphere, weblogic,
     * undertow (wildfly), jboss eap, tongweb, bes
     */
    public synchronized static void checkServerPolicy() {
        try {
            String serverName = ApplicationModel.getServerName();
            if ("tomcat".equals(serverName)) {
                HookHandler.doRealCheckWithoutRequest(CheckParameter.Type.POLICY_SERVER_TOMCAT, CheckParameter.EMPTY_MAP);
            } else if ("jboss".equals(serverName)) {
                HookHandler.doRealCheckWithoutRequest(CheckParameter.Type.POLICY_SERVER_JBOSS, CheckParameter.EMPTY_MAP);
            } else if ("jetty".equals(serverName)) {
                HookHandler.doRealCheckWithoutRequest(CheckParameter.Type.POLICY_SERVER_JETTY, CheckParameter.EMPTY_MAP);
            } else if ("resin".equals(serverName)) {
                HookHandler.doRealCheckWithoutRequest(CheckParameter.Type.POLICY_SERVER_RESIN, CheckParameter.EMPTY_MAP);
            } else if ("websphere".equals(serverName)) {
                HookHandler.doRealCheckWithoutRequest(CheckParameter.Type.POLICY_SERVER_WEBSPHERE, CheckParameter.EMPTY_MAP);
            } else if ("weblogic".equals(serverName)) {
                HookHandler.doRealCheckWithoutRequest(CheckParameter.Type.POLICY_SERVER_WEBLOGIC, CheckParameter.EMPTY_MAP);
            } else if ("undertow".equals(serverName)) {
                HookHandler.doRealCheckWithoutRequest(CheckParameter.Type.POLICY_SERVER_WILDFLY, CheckParameter.EMPTY_MAP);
            } else if ("jboss eap".equals(serverName)) {
                HookHandler.doRealCheckWithoutRequest(CheckParameter.Type.POLICY_SERVER_JBOSSEAP, CheckParameter.EMPTY_MAP);
            } else if ("tongweb".equals(serverName)) {
                HookHandler.doRealCheckWithoutRequest(CheckParameter.Type.POLICY_SERVER_TONGWEB, CheckParameter.EMPTY_MAP);
            } else if ("bes".equals(serverName)) {
                HookHandler.doRealCheckWithoutRequest(CheckParameter.Type.POLICY_SERVER_BES, CheckParameter.EMPTY_MAP);
            }
        } catch (Throwable t) {
            LogTool.warn(ErrorType.HOOK_ERROR, "failed to do server policy checking: " + t.getMessage(), t);
        }
    }

    /**
     * 记录服务器探测过程中的错误日志
     *
     * @param message 错误描述信息
     * @param t       异常对象
     */
    public void logDetectError(String message, Throwable t) {
        LogTool.warn(ErrorType.DETECT_SERVER_ERROR, message, t);
    }

    /**
     * 判断当前环境是否为 Wildfly 服务器 (而非 JBoss EAP)
     *
     * 鉴别策略:
     * 1. 先检查 bin/init.d 目录下是否存在包含 "wildfly" 的文件
     * 2. 若不存在, 则读取根目录下 README.txt 文件内容检查是否包含 "wildfly"
     *
     * @param domain 保护域, 用于获取代码所在路径
     * @return true 表示当前是 Wildfly 服务器
     */
    public boolean isWildfly(ProtectionDomain domain) {
        try {
            String path = domain.getCodeSource().getLocation().getFile();
            path = URLDecoder.decode(path, "UTF-8");
            File runJar = new File(path);
            File homeFile = runJar.getParentFile();
            // 检查 bin/init.d 目录下是否有 wildfly 相关文件
            File dir = new File(homeFile.getCanonicalPath() + File.separator + "bin" + File.separator + "init.d");
            if (dir.exists() && dir.isDirectory()) {
                File[] files = dir.listFiles(new FileFilter() {
                    @Override
                    public boolean accept(File file) {
                        return file.getName().contains("wildfly");
                    }
                });
                return files != null && files.length > 0;
            } else {
                // 回退方案: 检查 README.txt 中是否包含 wildfly 关键字
                return detectWildfly(homeFile.getCanonicalPath());
            }
        } catch (Exception e) {
            logDetectError("identified wildfly and jboss eap failed", e);
        }
        return false;
    }

    /**
     * 通过 README.txt 内容检测是否为 Wildfly 服务器
     *
     * @param severRoot 服务器根目录路径
     * @return true 表示 README.txt 中包含 "wildfly" 关键字
     */
    private boolean detectWildfly(String severRoot) throws Exception {
        File baseDir = new File(severRoot);
        if (baseDir.exists() && baseDir.isDirectory()) {
            String content = IOUtils.toString(new FileReader(new File(baseDir.getCanonicalPath() + File.separator + "README.txt")));
            return content != null && content.toLowerCase().contains("wildfly");
        }
        return false;
    }
}
