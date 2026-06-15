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

import java.lang.instrument.Instrumentation;

/**
 * RASP 模块接口
 *
 * 职责:
 * 定义 RASP 子模块的统一生命周期接口
 * 每个子模块 (如 engine) 的入口类都需要实现此接口
 *
 * 模块入口类配置方式:
 * 在子模块 JAR 包的 MANIFEST.MF 中配置:
 *   Rasp-Module-Name: engine
 *   Rasp-Module-Class: com.baidu.openrasp.engine.Engine
 *
 * 启动模式:
 * - normal: JVM 启动时通过 -javaagent 加载 (premain)
 * - attach: 运行时通过 Attach API 动态加载 (agentmain)
 *
 * 启动动作:
 * - install: 安装 Agent (初始化 Hook 和防护)
 * - uninstall: 卸载 Agent (移除 Hook 和清理资源)
 *
 * @author tyy
 * @create 2018-02-01
 */
public interface Module {

    /** Attach 模式标识 */
    String START_MODE_ATTACH = "attach";

    /** 标准启动模式标识 */
    String START_MODE_NORMAL = "normal";

    /** 安装动作标识 */
    String START_ACTION_INSTALL = "install";

    /** 卸载动作标识 */
    String START_ACTION_UNINSTALL = "uninstall";

    /**
     * 启动模块
     *
     * @param mode 启动模式 (normal/attach)
     * @param inst Instrumentation 实例, 用于类转换和字节码操作
     */
    void start(String mode, Instrumentation inst) throws Throwable;

    /**
     * 释放模块资源
     *
     * @param mode 启动模式
     */
    void release(String mode) throws Throwable;

}
