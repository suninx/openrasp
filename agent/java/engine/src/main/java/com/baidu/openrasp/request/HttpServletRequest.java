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

package com.baidu.openrasp.request;

import com.baidu.openrasp.config.Config;
import com.baidu.openrasp.messaging.LogTool;
import com.baidu.openrasp.tool.Reflection;
import com.baidu.openrasp.tool.model.ApplicationModel;

import java.net.URL;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Servlet HTTP 请求适配器
 *
 * <p>职责说明：</p>
 * <ul>
 *   <li>适配 javax.servlet.http.HttpServletRequest 接口</li>
 *   <li>通过反射调用原始请求对象的方法，避免直接依赖 Servlet API</li>
 *   <li>处理 WebLogic 等特殊服务器的兼容性问题</li>
 *   <li>合并普通参数和 multipart 表单参数</li>
 * </ul>
 *
 * <p>反射调用设计：</p>
 * <p>由于 OpenRASP 运行在 Java Agent 中，无法直接引用 Servlet API 类，
 * 所有方法调用都通过 {@link Reflection} 工具类以反射方式执行，
 * 实现与 Servlet API 的解耦。</p>
 *
 * @see AbstractRequest
 * @see Reflection
 */
public final class HttpServletRequest extends AbstractRequest {
    /** 空参数 Map 常量 */
    private static final Map<String, String[]> EMPTY_PARAM = new HashMap<String, String[]>();
    /** 版本号匹配正则 */
    private static final Pattern PATTERN = Pattern.compile("\\d+(\\.\\d+)*");

    /**
     * 请求实体
     *
     * @param request 类型为javax.servlet.http.HttpServletRequest的请求实体
     */
    public HttpServletRequest(Object request) {
        super(request);
    }

    /**
     * 请求实体
     *
     * @param request 类型为javax.servlet.http.HttpServletRequest的请求实体
     */
    public HttpServletRequest(Object request, String requestId) {
        super(request, requestId);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getLocalAddr()
     */
    @Override
    public String getLocalAddr() {
        return Reflection.invokeStringMethod(request, "getLocalAddr", EMPTY_CLASS);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getMethod()
     */
    @Override
    public String getMethod() {
        return Reflection.invokeStringMethod(request, "getMethod", EMPTY_CLASS);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getProtocol()
     */
    @Override
    public String getProtocol() {
        return Reflection.invokeStringMethod(request, "getProtocol", EMPTY_CLASS);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getAuthType()
     */
    @Override
    public String getAuthType() {
        return Reflection.invokeStringMethod(request, "getAuthType", EMPTY_CLASS);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getContentType()
     */
    @Override
    public String getContentType() {
        return Reflection.invokeStringMethod(request, "getContentType", EMPTY_CLASS);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getContextPath()
     */
    @Override
    public String getContextPath() {
        return Reflection.invokeStringMethod(request, "getContextPath", EMPTY_CLASS);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getRemoteAddr()
     */
    @Override
    public String getRemoteAddr() {
        return Reflection.invokeStringMethod(request, "getRemoteAddr", EMPTY_CLASS);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getRequestURI()
     */
    @Override
    public String getRequestURI() {
        return Reflection.invokeStringMethod(request, "getRequestURI", EMPTY_CLASS);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getRequestURL()
     */
    @Override
    public StringBuffer getRequestURL() {
        try {
            Object ret = Reflection.invokeMethod(request, "getRequestURL", EMPTY_CLASS);
            return ret != null ? (StringBuffer) ret : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getServerName()
     */
    @Override
    public String getServerName() {
        return Reflection.invokeStringMethod(request, "getServerName", EMPTY_CLASS);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getParameter(String)
     */
    @Override
    public String getParameter(String key) {
        if (!canGetParameter) {
            if (!setCharacterEncodingFromConfig()) {
                return null;
            }
        }
        return Reflection.invokeStringMethod(request, "getParameter", STRING_CLASS, key);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getParameterNames()
     */
    @Override
    public Enumeration<String> getParameterNames() {
        if (!canGetParameter) {
            if (!setCharacterEncodingFromConfig()) {
                return null;
            }
        }
        Object ret = Reflection.invokeMethod(request, "getParameterNames", EMPTY_CLASS);
        return ret != null ? (Enumeration) ret : null;
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getParameterMap()
     */
    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> normalMap = null;
        if (canGetParameter || setCharacterEncodingFromConfig()) {
            normalMap = (Map<String, String[]>) Reflection.invokeMethod(request, "getParameterMap", EMPTY_CLASS);
        }
        return getMergeMap(normalMap, formItemCache);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getHeader(String)
     */
    @Override
    public String getHeader(String key) {
        return Reflection.invokeStringMethod(request, "getHeader", STRING_CLASS, key);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getHeaderNames()
     */
    @Override
    public Enumeration<String> getHeaderNames() {
        Object ret = Reflection.invokeMethod(request, "getHeaderNames", EMPTY_CLASS);
        return ret != null ? (Enumeration<String>) ret : null;
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getQueryString()
     */
    @Override
    public String getQueryString() {
        return Reflection.invokeStringMethod(request, "getQueryString", EMPTY_CLASS);
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getServerContext()
     */
    @Override
    public Map<String, String> getServerContext() {
        return ApplicationModel.getApplicationInfo();
    }

    /**
     * 从服务器信息字符串中提取服务器类型
     *
     * @param serverInfo 服务器信息（如 "Apache Tomcat/9.0.0"）
     * @return 服务器类型（"Tomcat"、"JBoss"、"Jetty" 或原始字符串）
     */
    public static String extractType(String serverInfo) {
        if (serverInfo == null) {
            return null;
        }
        serverInfo = serverInfo.toLowerCase();
        if (serverInfo.contains("tomcat")) return "Tomcat";
        if (serverInfo.contains("jboss")) return "JBoss";
        if (serverInfo.contains("jetty")) return "Jetty";
        return serverInfo;
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getAppBasePath()
     */
    @Override
    public String getAppBasePath() {
        try {
            String realPath;
            if ("weblogic".equals(ApplicationModel.getServerName())) {
                realPath = getRealPathForWeblogic();
            } else {
                realPath = Reflection.invokeStringMethod(request, "getRealPath", new Class[]{String.class}, "/");
            }
            return realPath == null ? "" : realPath;
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractRequest#getCharacterEncoding()
     */
    @Override
    public String getCharacterEncoding() {
        return Reflection.invokeStringMethod(request, "getCharacterEncoding", EMPTY_CLASS);
    }

    @Override
    public String getClientIp() {
        String clientIp = Config.getConfig().getClientIp();
        String realIp = getHeader(clientIp);
        return realIp != null ? realIp : "";
    }

    private Map<String, String[]> getMergeMap(Map<String, String[]> map1, Map<String, String[]> map2) {
        if (map1 == null && map2 == null) {
            return null;
        }
        Map<String, String[]> result = new HashMap<String, String[]>();
        if (map1 != null && !map1.isEmpty()) {
            mergeMap(map1, result);
        }
        if (map2 != null && !map2.isEmpty()) {
            mergeMap(map2, result);
        }
        return result;
    }

    private void mergeMap(Map<String, String[]> src, Map<String, String[]> dst) {
        try {
            for (Map.Entry<String, String[]> entry : src.entrySet()) {
                if (dst.containsKey(entry.getKey())) {
                    dst.put(entry.getKey(), mergeArray(dst.get(entry.getKey()), entry.getValue()));
                } else {
                    dst.put(entry.getKey(), entry.getValue());
                }
            }
        } catch (Throwable t) {
            LogTool.traceHookWarn("failed to merge parameter: " + t.getMessage(), t);
        }
    }

    private String[] mergeArray(String[] s1, String[] s2) {
        int str1Length = s1.length;
        int str2length = s2.length;
        s1 = Arrays.copyOf(s1, str1Length + str2length);
        System.arraycopy(s2, 0, s1, str1Length, str2length);
        return s1;
    }

    private String getRealPathForWeblogic() {
        Object servletContext = Reflection.invokeMethod(request, "getContext", new Class[]{});
        URL url = (URL) Reflection.invokeMethod(servletContext, "getResource", new Class[]{String.class}, "/");
        if (url != null) {
            return url.getPath();
        }
        return null;
    }
}
