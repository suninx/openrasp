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

package com.baidu.openrasp.cloud;

import com.baidu.openrasp.cloud.model.CloudCacheModel;
import com.baidu.openrasp.cloud.model.CloudRequestUrl;
import com.baidu.openrasp.cloud.model.GenericResponse;
import com.baidu.openrasp.cloud.utils.CloudUtils;
import com.baidu.openrasp.config.Config;
import com.baidu.openrasp.messaging.ErrorType;
import com.baidu.openrasp.messaging.LogTool;
import com.baidu.openrasp.tool.OSUtil;
import com.baidu.openrasp.tool.model.ApplicationModel;
import com.baidu.openrasp.tool.model.BuildRASPModel;
import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

/**
 * 云控注册接口
 *
 * 职责:
 * 1. 在独立线程中向云控中心发送注册请求
 * 2. 注册失败时自动重试 (间隔 300 秒)
 * 3. 注册成功后触发回调, 初始化云控管理器
 *
 * 注册信息包含:
 * - Agent 唯一标识 (rasp_id)
 * - RASP 版本号、主机名、操作系统信息
 * - 服务器类型和版本
 * - 安装目录、本地 IP、心跳间隔
 * - 系统环境变量
 *
 * 调用时机: ServerDetector.sendRegister() 在探测到服务器后触发
 *
 * @author anyang
 * @create 2018/10/08
 */
public class Register {

    /** 注册失败后的重试间隔 (毫秒), 5 分钟 */
    private static final int REGISTER_DELAY = 300 * 1000;

    /** 注册成功后的回调函数 */
    private RegisterCallback callback;

    /**
     * 构造器, 立即启动注册线程
     *
     * @param callback 注册成功后的回调, 通常为 CloudManager.init()
     */
    public Register(RegisterCallback callback) {
        this.callback = callback;
        Thread thread = new Thread(new RegisterThread());
        thread.setName("OpenRASP Register Thread");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * 注册成功回调接口
     */
    public static interface RegisterCallback {
        void call();
    }

    /**
     * 注册线程实现
     * 循环尝试注册直到成功, 每次失败后等待 5 分钟重试
     */
    class RegisterThread implements Runnable {
        private boolean registerFlag = false;

        @Override
        public void run() {
            while (!this.registerFlag) {
                try {
                    String content = new Gson().toJson(generateParameters());
                    String url = CloudRequestUrl.CLOUD_REGISTER_URL;
                    GenericResponse response = new CloudHttp().commonRequest(url, content);
                    if (CloudUtils.checkResponse(response)) {
                        // 注册成功
                        this.registerFlag = true;
                        // 取消全部 Hook 白名单, 启用实际拦截
                        Config.getConfig().setHookWhiteAll("false");
                        System.out.println("[OpenRASP] RASP agent successfully registered, enabling remote management, please refer to rasp logs for details");
                        CloudManager.LOGGER.info("[OpenRASP] RASP agent successfully registered, registration details are as follows: \n" + content);
                        // 触发回调, 初始化云控管理器
                        callback.call();
                    } else {
                        // 注册失败, 记录日志并等待重试
                        System.out.println("[OpenRASP] Failed to register RASP agent, please refer to rasp logs for details");
                        String message = CloudUtils.handleError(ErrorType.REGISTER_ERROR, response);
                        LogTool.warn(ErrorType.REGISTER_ERROR, message);
                    }
                } catch (Throwable e) {
                    LogTool.warn(ErrorType.REGISTER_ERROR, e.getMessage(), e);
                }

                try {
                    Thread.sleep(REGISTER_DELAY);
                } catch (InterruptedException e) {
                    LogTool.warn(ErrorType.REGISTER_ERROR, e.getMessage(), e);
                }
            }
        }
    }

    /**
     * 生成注册请求参数
     *
     * @return 包含 Agent 环境信息的参数 Map
     */
    private static Map<String, Object> generateParameters() {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("id", CloudCacheModel.getInstance().getRaspId());     // Agent 唯一标识
        params.put("version", BuildRASPModel.getRaspVersion());          // RASP 版本号
        params.put("hostname", OSUtil.getHostName());                    // 主机名
        params.put("os", OSUtil.getOs());                                // 操作系统
        params.put("language", "java");                                  // 语言类型
        params.put("language_version", System.getProperty("java.version")); // Java 版本
        params.put("server_type", ApplicationModel.getServerName());     // 服务器类型 (如 tomcat)
        params.put("server_version", ApplicationModel.getVersion());     // 服务器版本
        params.put("rasp_home", Config.getConfig().getBaseDirectory());  // RASP 安装目录
        params.put("register_ip", CloudCacheModel.getInstance().getMasterIp()); // 本地 IP
        params.put("heartbeat_interval", Config.getConfig().getHeartbeatInterval()); // 心跳间隔
        params.put("environ", ApplicationModel.getSystemEnv());          // 系统环境变量
        String VMType = ApplicationModel.getVMType();
        if (VMType != null) {
            params.put("host_type", VMType);                             // 虚拟化类型 (如 docker)
        }
        return params;
    }
}
