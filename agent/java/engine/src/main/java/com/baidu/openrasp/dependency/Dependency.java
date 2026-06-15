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

package com.baidu.openrasp.dependency;

import java.util.Arrays;

/**
 * 依赖信息模型
 *
 * 职责:
 * 保存从 JAR 文件中提取的项目依赖信息, 包含:
 * - product: 依赖名称 (如 spring-core, log4j)
 * - version: 依赖版本号 (如 5.3.0)
 * - vendor: 依赖厂商/组织 (如 org.springframework)
 * - path: JAR 文件路径
 * - source: 信息来源 (pom/manifest_implementation/manifest_specification/manifest_bundle)
 *
 * 用于云控中心的漏洞匹配: 云控根据已知漏洞库检查项目中是否存在有漏洞的依赖
 *
 * 信息提取优先级:
 * 1. pom.properties (Maven 构建的 JAR)
 * 2. MANIFEST.MF implementation-* 属性
 * 3. MANIFEST.MF specification-* 属性
 * 4. MANIFEST.MF bundle-* 属性 (OSGi)
 *
 * @author anyang
 * @create 2019/04/19
 */
public class Dependency {
    /** 依赖名称 (artifactId / implementation-title) */
    public final String product;

    /** 依赖版本号 */
    public final String version;

    /** 依赖厂商/组织 (groupId / implementation-vendor) */
    public final String vendor;

    /** JAR 文件路径 */
    public final String path;

    /** 信息来源标识 */
    public final String source;

    public Dependency(String product, String version, String vendor, String path, String source) {
        this.product = product;
        this.version = version;
        this.vendor = vendor;
        this.path = path;
        this.source = source;
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(new Object[]{this.product, this.version, this.vendor, this.path});
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Dependency dependency = (Dependency) obj;
        if (!product.equals(dependency.product)) return false;
        if (!version.equals(dependency.version)) return false;
        if (!vendor.equals(dependency.vendor)) return false;
        return path.equals(dependency.path);
    }

    @Override
    public String toString() {
        return "Dependency{" +
                "name='" + product + '\'' +
                ", version='" + version + '\'' +
                ", vendor='" + vendor + '\'' +
                ", location='" + path + '\'' +
                '}';
    }
}
