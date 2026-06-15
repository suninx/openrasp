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

package com.baidu.openrasp.config;

import com.baidu.openrasp.exceptions.ConfigLoadException;
import com.baidu.openrasp.messaging.ErrorType;
import com.baidu.openrasp.messaging.LogTool;
import com.baidu.openrasp.tool.filemonitor.FileScanListener;
import com.baidu.openrasp.tool.filemonitor.FileScanMonitor;
import com.fuxi.javaagent.contentobjects.jnotify.JNotifyException;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;

/**
 * 自定义响应 HTML 注入管理类
 *
 * <p>职责说明：</p>
 * <ul>
 *   <li>管理需要注入到 HTML 页面中的 JavaScript 脚本内容</li>
 *   <li>监控 assets/inject.html 文件变化，支持热更新</li>
 *   <li>提供单例访问接口</li>
 * </ul>
 *
 * <p>使用场景：</p>
 * <p>当配置了 inject.urlprefix 后，匹配的 HTML 响应会自动注入
 * assets/inject.html 中的 JavaScript 代码，用于客户端安全检测。</p>
 *
 * <p>设计模式：单例模式 + 观察者模式</p>
 *
 * @see Config#getInjectUrlPrefix()
 * @see Config#getCustomResponseScript()
 */
public class CustomResponseHtml extends FileScanListener {

    public static final String CUSTOM_RESPONSE_BASE_DIR = "assets";

    private static final String CUSTOM_RESPONSE_DEFAULT_NAME = "inject.html";

    private static CustomResponseHtml instance = new CustomResponseHtml("");

    private static Object watchId = null;

    private String content;

    /**
     * 加载自定义要插入 html 页面的 js 检测脚本脚本
     * 监控自定义文件的更新
     *
     * @param basePath 安装目录
     */
    public static synchronized void load(String basePath) {
        File file = new File(basePath + File.separator + CUSTOM_RESPONSE_BASE_DIR +
                File.separator + CUSTOM_RESPONSE_DEFAULT_NAME);
        try {
            if (file.exists()) {
                instance.setContent(FileUtils.readFileToString(file));
            } else {
                instance.setContent("");
            }
            if (file.getParentFile().exists()) {
                if (watchId != null) {
                    FileScanMonitor.removeMonitor(watchId);
                }
                watchId = FileScanMonitor.addMonitor(
                        file.getParent(), instance);
            }
        } catch (JNotifyException e) {
            throw new ConfigLoadException("add listener on " + file.getAbsolutePath() + " failed because:" + e.getMessage());
        } catch (IOException e) {
            throw new ConfigLoadException("Fail to extract " + CUSTOM_RESPONSE_DEFAULT_NAME
                    + ", because of: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            throw new ConfigLoadException("Fail to init custom html " + CUSTOM_RESPONSE_DEFAULT_NAME
                    + ", because of: " + e.getMessage());
        }
    }

    /**
     * constructor
     *
     * @param content 自定义页面内容
     */
    private CustomResponseHtml(String content) {
        this.content = content;
    }

    /**
     * 获取单例
     *
     * @return 单例
     */
    public static CustomResponseHtml getInstance() {
        return instance;
    }

    /**
     * 获取自定义脚本内容
     *
     * @return 脚本内容
     */
    public synchronized String getContent() {
        return content;
    }

    /**
     * 设置自定义HTML注入
     *
     * @param content html注入内容
     */
    public synchronized void setContent(String content) {
        this.content = content;
        Config.LOGGER.info("custom html injection content changed to \"" + content + "\"");
    }

    /**
     * 通过文件设置自定义js脚本
     * 如果文件存在设置为文件内容,如果文件不存在脚本内容设置为空字符串
     *
     * @param file
     */
    public void updateContentFormFile(File file) {
        if (file.getName().equals(CUSTOM_RESPONSE_DEFAULT_NAME)) {
            if (file.exists()) {
                try {
                    setContent(FileUtils.readFileToString(file));
                } catch (IOException e) {
                    LogTool.warn(ErrorType.CONFIG_ERROR,
                            file.getAbsoluteFile() + " update failed: " + e.getMessage(), e);
                }
            } else {
                setContent("");
            }
        }
    }

    @Override
    public void onFileCreate(File file) {
        instance.updateContentFormFile(file);
    }

    @Override
    public void onFileChange(File file) {
        instance.updateContentFormFile(file);
    }

    @Override
    public void onFileDelete(File file) {
        instance.updateContentFormFile(file);
    }
}
