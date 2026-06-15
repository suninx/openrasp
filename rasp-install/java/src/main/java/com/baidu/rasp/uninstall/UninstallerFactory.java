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

package com.baidu.rasp.uninstall;


import com.baidu.rasp.App;
import com.baidu.rasp.RaspError;
import com.baidu.rasp.install.InstallerFactory;

import java.io.File;

import static com.baidu.rasp.RaspError.E10002;

/**
 * @author anyang
 * @Description:
 * @date 2018/4/25 19:38
 *
 * 中文说明: UninstallerFactory 按不同服务器和操作系统清理启动参数、恢复备份文件, 并处理重复卸载场景。
 *
 * 所属位置: rasp-install/java/src/main/java/com/baidu/rasp/uninstall/UninstallerFactory.java。
 * 阅读重点: 关注启动脚本标记位、备份/恢复逻辑、重复执行时的幂等性和平台差异。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public abstract class UninstallerFactory {

    protected abstract Uninstaller getUninstaller(String serverName, String serverRoot);

    public Uninstaller getUninstaller(File serverRoot) throws RaspError {
        if (!serverRoot.exists()) {
            throw new RaspError(E10002 + serverRoot.getPath());
        }

        String serverName = InstallerFactory.detectServerName(serverRoot.getAbsolutePath());
        if (serverName == null) {
            App.listServerSupport(serverRoot.getPath());
        }

        System.out.println("Detected application server type: " + serverName);
        return getUninstaller(serverName, serverRoot.getAbsolutePath());
    }

}
