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

package com.baidu.rasp.uninstall.windows;

import com.baidu.rasp.uninstall.BaseStandardUninstaller;

import java.util.Scanner;

/**
 * Created by anyang on 2018/4/24.
 *
 * 中文说明: TomcatUnInstaller 按不同服务器和操作系统清理启动参数、恢复备份文件, 并处理重复卸载场景。
 *
 * 所属位置: rasp-install/java/src/main/java/com/baidu/rasp/uninstall/windows/TomcatUnInstaller.java。
 * 阅读重点: 关注启动脚本标记位、备份/恢复逻辑、重复执行时的幂等性和平台差异。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class TomcatUnInstaller extends BaseStandardUninstaller {

    public TomcatUnInstaller(String serverName, String serverRoot) {
        super(serverName, serverRoot);
    }

    @Override
    protected String getInstallPath(String serverRoot) {
        return serverRoot + "\\rasp";
    }

    @Override
    protected String recoverStartScript(String content) {
        return getUninstallContent(content);
    }

    @Override
    protected String getScript(String installPath) {
        return installPath + "\\..\\bin\\catalina.bat";
    }
}
