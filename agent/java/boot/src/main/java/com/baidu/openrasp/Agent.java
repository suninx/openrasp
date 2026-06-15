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

package com.baidu.openrasp;

import org.apache.commons.cli.*;

import java.io.IOException;
import java.lang.instrument.Instrumentation;
import java.lang.management.ManagementFactory;
import java.net.URL;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

import static com.baidu.openrasp.Module.START_ACTION_INSTALL;
import static com.baidu.openrasp.Module.START_MODE_NORMAL;

/**
 * RASP Agent 入口类
 *
 * 职责:
 * 作为 Java Agent 的入口, 在应用启动时先于主函数加载,
 * 负责初始化 RASP 安全防护系统
 *
 * 两种加载模式:
 * 1. premain: JVM 启动时通过 -javaagent 参数加载 (标准模式)
 *    命令: java -javaagent:rasp.jar -jar app.jar
 * 2. agentmain: 运行时通过 Attach API 动态加载
 *    用于已运行的 JVM 进程
 *
 * 启动流程:
 *   JVM 启动 -> premain()
 *     -> JarFileHelper.addJarToBootstrap() (将 RASP JAR 加入 Bootstrap ClassPath)
 *     -> readVersion() (读取版本信息和 PID)
 *     -> ModuleLoader.load() (加载引擎模块)
 *       -> ModuleContainer (加载 rasp-engine.jar)
 *         -> Engine.start() (初始化 Hook、配置、检测引擎)
 *
 * @author tyy
 * @create 2017-03-27
 */
public class Agent {

    /** 项目版本号 (从 MANIFEST.MF 读取) */
    public static String projectVersion;

    /** 构建时间 (从 MANIFEST.MF 读取) */
    public static String buildTime;

    /** Git 提交哈希 (从 MANIFEST.MF 读取) */
    public static String gitCommit;

    /** 当前 JVM 进程 PID */
    public static int pid;

    public static void main(String[] args) {
        try {
            Options options = new Options();
            options.addOption("h", "help", false, "print options information");
            options.addOption("v", "version", false, "print the version of rasp");
            HelpFormatter helpFormatter = new HelpFormatter();
            CommandLineParser parser = new DefaultParser();
            CommandLine cmd = parser.parse(options, args);
            if (cmd.hasOption("v")) {
                readVersion();
                System.out.println("Version:       " + projectVersion + "\n" +
                        "Build Time:    " + buildTime + "\n" +
                        "Git Commit ID: " + gitCommit);
            } else if (cmd.hasOption("h")) {
                helpFormatter.printHelp("java -jar rasp.jar", options, true);
            } else {
                helpFormatter.printHelp("java -jar rasp.jar", options, true);
            }
        } catch (Throwable e) {
            System.out.println("failed to parse options\n" + e.getMessage());
        }
    }

    /**
     * 启动时加载的agent入口方法
     *
     * @param agentArg 启动参数
     * @param inst     {@link Instrumentation}
     */
    public static void premain(String agentArg, Instrumentation inst) {
        init(START_MODE_NORMAL, START_ACTION_INSTALL, inst);
    }

    /**
     * attach 机制加载 agent
     *
     * @param agentArg 启动参数
     * @param inst     {@link Instrumentation}
     */
    public static void agentmain(String agentArg, Instrumentation inst) {
        init(Module.START_MODE_ATTACH, agentArg, inst);
    }

    /**
     * attack 机制加载 agent
     *
     * @param mode 启动模式
     * @param inst {@link Instrumentation}
     */
    public static synchronized void init(String mode, String action, Instrumentation inst) {
        try {
            JarFileHelper.addJarToBootstrap(inst);
            readVersion();
            ModuleLoader.load(mode, action, inst);
        } catch (Throwable e) {
            System.err.println("[OpenRASP] Failed to initialize, will continue without security protection.");
            e.printStackTrace();
        }
    }

    public static void readVersion() throws IOException {
        Class clazz = Agent.class;
        String className = clazz.getSimpleName() + ".class";
        String classPath = clazz.getResource(className).toString();
        String manifestPath = classPath.substring(0, classPath.lastIndexOf("!") + 1) + "/META-INF/MANIFEST.MF";
        Manifest manifest = new Manifest(new URL(manifestPath).openStream());
        Attributes attr = manifest.getMainAttributes();
        projectVersion = attr.getValue("Project-Version");
        buildTime = attr.getValue("Build-Time");
        gitCommit = attr.getValue("Git-Commit");

        projectVersion = (projectVersion == null ? "UNKNOWN" : projectVersion);
        buildTime = (buildTime == null ? "UNKNOWN" : buildTime);
        gitCommit = (gitCommit == null ? "UNKNOWN" : gitCommit);

        // [死锁导致应用启动异常 #435]前置获取PID，解决死锁导致启动异常的问题
        try {
            pid = Integer.parseInt(ManagementFactory.getRuntimeMXBean().getName().split("@")[0]);
        } catch (Throwable e) {
            pid = -1;
        }

    }

}
