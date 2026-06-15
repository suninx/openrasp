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

import com.baidu.openrasp.cloud.model.GenericResponse;

/**
 * HTTP 请求接口
 *
 * 定义云控 HTTP 请求的两种模式:
 * 1. commonRequest: 通用请求 (注册、心跳、统计上报等), 失败时记录错误日志
 * 2. logRequest: 日志上传请求, 失败时避免重复记录错误 (防止循环)
 *
 * 当前唯一实现: CloudHttp
 */
public interface Request {

    /**
     * 发送通用 HTTP 请求
     *
     * @param url     请求 URL
     * @param content 请求体 JSON 内容
     * @return 云控响应对象
     */
    GenericResponse commonRequest(String url, String content);

    /**
     * 发送日志上传 HTTP 请求
     *
     * @param url     日志上传 URL
     * @param content 日志 JSON 内容
     * @return 云控响应对象
     */
    GenericResponse logRequest(String url, String content);
}
