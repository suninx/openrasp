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

package com.baidu.openrasp.response;

import com.baidu.openrasp.HookHandler;
import com.baidu.openrasp.config.Config;
import com.baidu.openrasp.hook.server.bes.BESResponseBodyHook;
import com.baidu.openrasp.hook.server.catalina.CatalinaResponseBodyHook;
import com.baidu.openrasp.hook.server.tongweb7.Tongweb7ResponseBodyHook;
import com.baidu.openrasp.messaging.LogTool;
import com.baidu.openrasp.plugin.checker.CheckParameter;
import com.baidu.openrasp.tool.Reflection;
import com.baidu.openrasp.tool.model.ApplicationModel;

/**
 * HTTP 响应封装类
 *
 * <p>职责说明：</p>
 * <ul>
 *   <li>封装 javax.servlet.http.HttpServletResponse 对象</li>
 *   <li>提供响应头操作接口（setHeader/getHeader 等）</li>
 *   <li>实现请求阻断时的错误响应发送逻辑</li>
 *   <li>根据 Content-Type 选择合适的阻断响应格式（JSON/XML/HTML）</li>
 * </ul>
 *
 * <p>阻断响应策略：</p>
 * <ul>
 *   <li>JSON 请求 -> 返回 JSON 格式错误信息</li>
 *   <li>XML 请求 -> 返回 XML 格式错误信息</li>
 *   <li>其他请求 -> 返回 HTML 格式错误信息或重定向</li>
 *   <li>XSS 检测 -> 替换响应体中的恶意内容</li>
 * </ul>
 *
 * @see HookHandler#handleBlock(com.baidu.openrasp.plugin.checker.CheckParameter)
 * @see Config#getBlockJson()
 * @see Config#getBlockXml()
 * @see Config#getBlockHtml()
 */
public class HttpServletResponse {

    /** 重定向状态码 */
    private static final int REDIRECT_STATUS_CODE = 302;
    /** Content-Type 响应头键 */
    public static final String CONTENT_TYPE_HEADER_KEY = "Content-Type";
    /** Content-Length 响应头键 */
    public static final String CONTENT_LENGTH_HEADER_KEY = "Content-Length";
    /** 响应内容中的请求 ID 占位符 */
    public static final String CONTENT_TYPE_REPLACE_REQUEST_ID = "%request_id%";
    /** HTML Content-Type 值 */
    public static final String CONTENT_TYPE_HTML_VALUE = "text/html";
    /** JSON Content-Type 值 */
    public static final String CONTENT_TYPE_JSON_VALUE = "application/json";
    /** XML Content-Type 值 */
    public static final String CONTENT_TYPE_XML_VALUE = "application/xml";
    /** Text XML Content-Type 值 */
    public static final String CONTENT_TYPE_TEXT_XML = "text/xml";
    /** 原始 HttpServletResponse 对象 */
    private Object response;

    /**
     * constructor
     *
     * @param response http响应实体
     */
    public HttpServletResponse(Object response) {
        this.response = response;
    }

    /**
     * 获取http相应实体
     *
     * @return http响应实体
     */
    public Object getResponse() {
        return response;
    }

    /**
     * 设置响应头,覆盖原值
     *
     * @param key   响应头名称
     * @param value 响应头值
     */
    public void setHeader(String key, String value) {
        if (response != null) {
            Reflection.invokeMethod(response, "setHeader", new Class[]{String.class, String.class}, key, value);
        }
    }

    /**
     * 设置数字响应头,覆盖原值
     *
     * @param key   响应头名称
     * @param value 响应头值
     */
    public void setIntHeader(String key, int value) {
        if (response != null) {
            Reflection.invokeMethod(response, "setIntHeader", new Class[]{String.class, int.class}, key, value);
        }
    }

    /**
     * 设置响应头，不覆盖
     *
     * @param key   响应头名称
     * @param value 响应头值
     */
    public void addHeader(String key, String value) {
        if (response != null) {
            Reflection.invokeMethod(response, "addHeader", new Class[]{String.class, String.class}, key, value);
        }
    }

    /**
     * 获取响应头
     *
     * @param key 响应头名称
     * @return 响应头值值
     */
    public String getHeader(String key) {
        if (response != null) {
            Object header = Reflection.invokeMethod(response, "getHeader", new Class[]{String.class}, key);
            if (header != null) {
                return header.toString();
            }
        }
        return null;
    }

    public String getCharacterEncoding() {
        if (response != null) {
            Object enc = Reflection.invokeMethod(response, "getCharacterEncoding", new Class[]{});
            if (enc != null) {
                return enc.toString();
            }
        }
        return null;
    }

    public String getContentType() {
        if (response != null) {
            Object contentType = Reflection.invokeMethod(response, "getContentType", new Class[]{});
            if (contentType != null) {
                return contentType.toString();
            }
        }
        return null;
    }

    /**
     * 清除所有 body buffer 缓存
     *
     * @return 是否成功
     */
    public boolean resetBuffer() {
        if (response != null) {
            try {
                Reflection.invokeMethod(response, "resetBuffer", new Class[]{});
            } catch (Exception e) {
                return false;
            }
            return true;
        }
        return false;
    }

    /**
     * 清除所有 buffer 缓存
     *
     * @return 是否成功
     */
    public boolean reset() {
        if (response != null) {
            try {
                Reflection.invokeMethod(response, "reset", new Class[]{});
            } catch (Exception e) {
                return false;
            }
            return true;
        }
        return false;
    }

    /**
     * 发送阻断错误响应
     *
     * <p>处理流程：</p>
     * <ol>
     *   <li>获取当前请求的 Content-Type</li>
     *   <li>根据 Content-Type 选择阻断响应格式（JSON/XML/HTML）</li>
     *   <li>替换响应模板中的 %request_id% 占位符</li>
     *   <li>对于 XSS 检测，调用服务器特定的响应体替换逻辑</li>
     *   <li>对于其他检测，重置响应缓冲区并发送错误响应</li>
     *   <li>设置响应状态码（3xx 时设置 Location 头实现重定向）</li>
     * </ol>
     *
     * @param parameter 检测参数对象
     */
    public void sendError(CheckParameter parameter) {
        if (response != null) {
            try {
                int statusCode = Config.getConfig().getBlockStatusCode();
                String blockUrl = Config.getConfig().getBlockUrl();
                boolean isCommitted = (Boolean) Reflection.invokeMethod(response, "isCommitted", new Class[]{});
                String requestId = HookHandler.requestCache.get().getRequestId();
                String contentType = getResponseContentType();
                String script;
                if (contentType.startsWith(CONTENT_TYPE_JSON_VALUE)) {
                    script = Config.getConfig().getBlockJson().replace(CONTENT_TYPE_REPLACE_REQUEST_ID, requestId);
                } else if (contentType.startsWith(CONTENT_TYPE_XML_VALUE) || contentType.startsWith(CONTENT_TYPE_TEXT_XML)) {
                    script = Config.getConfig().getBlockXml().replace(CONTENT_TYPE_REPLACE_REQUEST_ID, requestId);
                } else {
                    script = Config.getConfig().getBlockHtml().replace(CONTENT_TYPE_REPLACE_REQUEST_ID, requestId);
                }
                if (parameter.getType().equals(CheckParameter.Type.XSS_USERINPUT)) {
                    if ("tomcat".equals(ApplicationModel.getServerName())) {
                        CatalinaResponseBodyHook.handleXssBlockBuffer(parameter, script);
                    } else if ("bes".equals(ApplicationModel.getServerName())) {
                        BESResponseBodyHook.handleXssBlockBuffer(parameter, script);
                    } else if("tongweb".equals(ApplicationModel.getServerName())){
                        Tongweb7ResponseBodyHook.handleXssBlockBuffer(parameter, script);
                    }
                }else {
                    if (!isCommitted) {
                        resetBuffer();
                        Reflection.invokeMethod(response, "setStatus", new Class[]{int.class}, statusCode);
                        if (statusCode >= 300 && statusCode <= 399) {
                            setHeader("Location", blockUrl.replace(CONTENT_TYPE_REPLACE_REQUEST_ID, requestId));
                        }
                        setIntHeader(CONTENT_LENGTH_HEADER_KEY, script.getBytes().length);
                    }
                    sendContent(script, true);
                }
            } catch (Exception e) {
                LogTool.traceHookWarn("failed to handle block body: " + e.getMessage(), e);
            }
        }
    }

    /**
     * 发送响应内容
     *
     * <p>优先使用 PrintWriter（文本），其次使用 OutputStream（二进制）</p>
     *
     * @param content 响应内容
     * @param close   是否关闭流
     */
    public void sendContent(String content, boolean close) {
        Object printer = null;

        printer = Reflection.invokeMethod(response, "getWriter", new Class[]{});
        if (printer == null) {
            printer = Reflection.invokeMethod(response, "getOutputStream", new Class[]{});
        }
        Reflection.invokeMethod(printer, "print", new Class[]{String.class}, content);
        Reflection.invokeMethod(printer, "flush", new Class[]{});
        if (close) {
            Reflection.invokeMethod(printer, "close", new Class[]{});
        }
    }

    /**
     * 获取用于阻断响应的 Content-Type
     *
     * <p>优先使用响应的 Content-Type，如果为空则从请求的 Accept 头推断，
     * 默认返回 text/html。</p>
     *
     * @return Content-Type 字符串
     */
    public String getResponseContentType() {
        String contentType = getContentType();
        if (contentType == null) {
            contentType = HookHandler.requestCache.get().getHeader("Accept");
            if (!contentType.startsWith(CONTENT_TYPE_JSON_VALUE) && !contentType.startsWith(CONTENT_TYPE_XML_VALUE) && !contentType.startsWith(CONTENT_TYPE_TEXT_XML)) {
                contentType = CONTENT_TYPE_HTML_VALUE;
            }
        }
        return contentType;
    }

}
