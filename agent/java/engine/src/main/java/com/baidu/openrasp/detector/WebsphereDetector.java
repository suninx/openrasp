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

import com.baidu.openrasp.tool.model.ApplicationModel;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.security.ProtectionDomain;

/**
 * IBM WebSphere Application Server 探测器
 *
 * 标识类: org/eclipse/core/launcher/Main (WebSphere 使用 Eclipse OSGi 框架启动)
 * 版本获取: 解析 {WAS_INSTALL_ROOT}/properties/version/WAS.product XML 文件中的版本号
 *
 * WebSphere 是 IBM 推出的企业级 Java EE 应用服务器
 *
 * 版本信息来源:
 * - 读取系统属性 was.install.root 获取安装根目录
 * - 解析 WAS.product XML 配置文件获取 <product><version> 节点内容
 * - 使用自定义 EntityResolver 忽略 DTD 校验, 避免网络请求
 */
public class WebsphereDetector extends ServerDetector {

    /** WebSphere 安装根目录的系统属性名 */
    private static final String WAS_INSTALL_ROOT = "was.install.root";

    /** WAS.product 版本配置文件的相对路径 */
    private static final String WAS_VERSION_ROOT = File.separator + "properties" + File.separator + "version" + File.separator + "WAS.product";

    /**
     * 判断是否为 WebSphere 标识类
     * WebSphere 基于 Eclipse OSGi 框架, 使用 org.eclipse.core.launcher.Main 作为入口
     */
    @Override
    public boolean isClassMatched(String className) {
        return "org/eclipse/core/launcher/Main".equals(className);
    }

    /**
     * 提取 WebSphere 版本信息
     *
     * @param classLoader WebSphere 类的 ClassLoader
     * @param domain      保护域
     * @return true 始终返回 true, 表示成功识别为 WebSphere
     */
    @Override
    public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {
        String version = "";
        try {
            String wasInstallRoot = System.getProperty(WAS_INSTALL_ROOT);
            if (wasInstallRoot != null) {
                // 解析 WAS.product XML 配置文件
                Document root = getXMLDocument(wasInstallRoot + WAS_VERSION_ROOT);
                if (root != null) {
                    NodeList product = root.getElementsByTagName("product");
                    if (product != null && product.getLength() > 0) {
                        Element element = (Element) product.item(0);
                        NodeList versions = element.getElementsByTagName("version");
                        if (versions != null && versions.getLength() > 0) {
                            version = versions.item(0).getTextContent();
                        }
                    }
                }
            }
        } catch (Throwable t) {
            logDetectError("handle websphere startup failed", t);
        }
        ApplicationModel.setServerInfo("websphere", version);
        return true;
    }

    /**
     * 解析 XML 文档, 使用自定义 EntityResolver 忽略 DTD 校验
     *
     * @param path XML 文件路径
     * @return 解析后的 Document 对象, 失败返回 null
     */
    private Document getXMLDocument(String path) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setValidating(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            // 使用自定义 EntityResolver 忽略 DTD, 避免因网络不通导致解析失败
            builder.setEntityResolver(new IgnoreDTDEntityResolver());
            return builder.parse(new File(path));
        } catch (Exception e) {
            logDetectError("parse websphere xml failed", e);
        }
        return null;
    }

    /**
     * 自定义 EntityResolver, 将所有 DTD 引用替换为空的 XML 声明
     * 防止在离线环境中因无法访问 DTD 而导致 XML 解析失败
     */
    class IgnoreDTDEntityResolver implements EntityResolver {
        @Override
        public InputSource resolveEntity(String publicId, String systemId) {
            return new InputSource(new ByteArrayInputStream("<?xml version='1.0' encoding='UTF-8'?>".getBytes()));
        }
    }

}
