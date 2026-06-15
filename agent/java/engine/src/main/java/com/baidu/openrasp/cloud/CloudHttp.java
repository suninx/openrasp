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

import com.baidu.openrasp.cloud.model.CloudRequestUrl;
import com.baidu.openrasp.cloud.model.GenericResponse;
import com.baidu.openrasp.cloud.utils.CloudUtils;
import com.baidu.openrasp.config.Config;
import com.baidu.openrasp.messaging.ErrorType;
import com.baidu.openrasp.messaging.LogTool;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import javax.net.ssl.*;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.zip.GZIPInputStream;

/**
 * 云控 HTTP 请求客户端
 *
 * 职责:
 * 1. 向云控中心发送 HTTP POST 请求 (JSON 格式)
 * 2. 处理请求认证 (AppID + AppSecret 请求头)
 * 3. 支持 HTTPS 连接 (可配置跳过证书验证)
 * 4. 支持 GZIP 响应解压缩
 *
 * 两种请求模式:
 * - commonRequest: 通用请求, 用于注册、心跳、统计上报等
 * - logRequest: 日志上传请求, 异常日志上传失败时不重复记录错误
 *
 * @author anyang
 * @create 2018/09/17
 */
public class CloudHttp implements Request {

    /** 连接超时时间 (毫秒) */
    private static final int DEFAULT_CONNECTION_TIMEOUT = 10000;

    /** 读取超时时间 (毫秒) */
    private static final int DEFAULT_READ_TIMEOUT = 10000;

    /**
     * 发送通用 HTTP 请求
     *
     * @param url     请求 URL
     * @param content 请求体 JSON 内容
     * @return 云控响应对象, 请求失败返回 null
     */
    @Override
    public GenericResponse commonRequest(String url, String content) {
        try {
            return request(url, content);
        } catch (Exception e) {
            LogTool.warn(ErrorType.REQUEST_ERROR, "HTTP request to " + url + " failed: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * 发送日志上传 HTTP 请求
     *
     * 与 commonRequest 的区别: 异常日志上传失败时不再重复记录错误日志,
     * 避免错误日志无限循环 (错误日志上传失败 -> 记录错误 -> 又需要上传...)
     *
     * @param url     日志上传 URL
     * @param content 日志 JSON 内容
     * @return 云控响应对象, 请求失败返回 null
     */
    @Override
    public GenericResponse logRequest(String url, String content) {
        try {
            return request(url, content);
        } catch (Exception e) {
            // 异常日志上传 URL 的请求失败时不记录错误, 避免循环
            if (!CloudRequestUrl.CLOUD_EXCEPTION_HTTP_APPENDER_URL.equals(url)) {
                LogTool.warn(ErrorType.REQUEST_ERROR, "HTTP request to " + url + " failed: " + e.getMessage(), e);
            }
            return null;
        }
    }

    /**
     * 执行实际的 HTTP 请求
     *
     * 请求流程:
     * 1. 建立 HTTP(S) 连接
     * 2. 设置请求头: Content-Type, AppID, AppSecret, Accept-Encoding
     * 3. 写入 JSON 请求体
     * 4. 读取响应 (支持 GZIP 解压)
     * 5. 解析 JSON 响应为 GenericResponse 对象
     *
     * @param url     请求 URL
     * @param content 请求体 JSON 内容
     * @return 解析后的响应对象
     */
    public GenericResponse request(String url, String content) throws Exception {
        DataOutputStream out = null;
        InputStream in = null;
        String jsonString = null;
        int responseCode;
        try {
            URL realUrl = new URL(url);
            URLConnection conn = realUrl.openConnection();
            // HTTPS 连接: 如果配置了跳过证书验证, 则禁用 SSL 校验
            if (conn instanceof HttpsURLConnection && !Config.getConfig().isHttpsVerifyPeer()) {
                skipSSL((HttpsURLConnection) conn);
            }
            HttpURLConnection httpUrlConnection = (HttpURLConnection) conn;
            // 设置请求头
            httpUrlConnection.setRequestProperty("Content-Type", "application/json");
            String appId = Config.getConfig().getCloudAppId();
            httpUrlConnection.setRequestProperty("X-OpenRASP-AppID", appId);
            String appSecret = Config.getConfig().getCloudAppSecret();
            httpUrlConnection.setRequestProperty("X-OpenRASP-AppSecret", appSecret);
            httpUrlConnection.setRequestProperty("Accept-Encoding", "gzip");
            // 设置超时和请求方法
            httpUrlConnection.setConnectTimeout(DEFAULT_CONNECTION_TIMEOUT);
            httpUrlConnection.setReadTimeout(DEFAULT_READ_TIMEOUT);
            httpUrlConnection.setRequestMethod("POST");
            httpUrlConnection.setUseCaches(false);
            httpUrlConnection.setDoOutput(true);
            httpUrlConnection.setDoInput(true);

            // 发送请求体
            out = new DataOutputStream(httpUrlConnection.getOutputStream());
            out.write(content.getBytes("UTF-8"));
            out.flush();
            httpUrlConnection.connect();
            responseCode = httpUrlConnection.getResponseCode();
            // 读取响应, 支持 GZIP 解压
            in = httpUrlConnection.getInputStream();
            String encoding = httpUrlConnection.getContentEncoding();
            if (encoding != null && encoding.contains("gzip")) {
                in = new GZIPInputStream(httpUrlConnection.getInputStream());
            }
            jsonString = CloudUtils.convertInputStreamToJsonString(in);
        } finally {
            if (out != null) {
                out.close();
            }
            if (in != null) {
                in.close();
            }
        }
        // 解析 JSON 响应
        Gson gson = CloudUtils.getResponseGsonObject();
        GenericResponse response = gson.fromJson(jsonString, new TypeToken<GenericResponse>() {
        }.getType());
        response.setResponseCode(responseCode);
        return response;
    }

    /**
     * 跳过 HTTPS 证书验证
     *
     * 当配置 https.verify_peer=false 时, 禁用 SSL 证书校验和主机名校验,
     * 允许连接自签名证书的 HTTPS 服务器
     *
     * @param conn HTTPS 连接对象
     */
    public static void skipSSL(HttpsURLConnection conn) throws NoSuchProviderException, NoSuchAlgorithmException,
            KeyManagementException, MalformedURLException {
        SSLContext sslcontext;
        try {
            sslcontext = SSLContext.getInstance("SSL", "SunJSSE");
        } catch (Exception e) {
            sslcontext = SSLContext.getInstance("SSL");
        }
        // 创建信任所有证书的 TrustManager
        sslcontext.init(null, new TrustManager[]{new X509TrustManager() {
            @Override
            public void checkClientTrusted(X509Certificate certificates[], String authType) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(X509Certificate[] ax509certificate, String s) throws CertificateException {
            }

            @Override
            public X509Certificate[] getAcceptedIssuers() {
                return null;
            }
        }}, new java.security.SecureRandom());
        // 创建忽略主机名验证的 HostnameVerifier
        HostnameVerifier ignoreHostnameVerifier = new HostnameVerifier() {
            public boolean verify(String s, SSLSession sslsession) {
                return true;
            }
        };
        conn.setHostnameVerifier(ignoreHostnameVerifier);
        conn.setSSLSocketFactory(sslcontext.getSocketFactory());
    }
}
