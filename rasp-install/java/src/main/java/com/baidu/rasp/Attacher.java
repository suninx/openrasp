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

package com.baidu.rasp;

import com.sun.tools.attach.VirtualMachine;

import java.io.File;

/**
 * Created by tyy on 19-2-26.
 *
 * 中文说明: Attacher 只负责通过 Attach API 连接目标 JVM, 调用 loadAgent 注入或卸载 rasp.jar。
 *
 * 所属位置: rasp-install/java/src/main/java/com/baidu/rasp/Attacher.java。
 * 阅读重点: 关注 pid/baseDir 入参、VirtualMachine.attach/loadAgent/detach 调用顺序和失败时的错误码封装。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class Attacher {

    public static final String MODE_INSTALL = "install";
    public static final String MODE_UNINSTALL = "uninstall";

    private String pid;

    private String baseDir;

    public Attacher(String pid, String baseDir) {
        this.pid = pid;
        this.baseDir = baseDir;
    }

    public void doAttach(String action) throws RaspError {
        try {
            VirtualMachine virtualMachine = VirtualMachine.attach(pid);
            virtualMachine.loadAgent(baseDir + File.separator + "rasp" + File.separator + "rasp.jar", action);
            virtualMachine.detach();
        } catch (Throwable t) {
            throw new RaspError(RaspError.E10006 + "Failed to attach rasp.jar: " + t.getMessage());
        }

        if (MODE_UNINSTALL.equals(action)) {
            System.out.println("Successfully attached OpenRASP agent");
        } else if (MODE_INSTALL.equals(action)) {
            System.out.println("Successfully detached OpenRASP agent");
        }

    }

}
