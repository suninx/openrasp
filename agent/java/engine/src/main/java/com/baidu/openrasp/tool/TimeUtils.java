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

package com.baidu.openrasp.tool;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * 时间格式化工具类
 *
 * <p>职责说明：</p>
 * <ul>
 *   <li>提供 ISO 8601 格式的时间字符串生成</li>
 *   <li>用于日志时间戳和云控通信</li>
 * </ul>
 *
 * <p>ISO 8601 格式：yyyy-MM-dd'T'HH:mm:ss'Z'（UTC 时区）</p>
 */
public class TimeUtils {

    /** 一天的毫秒数 */
    public static final int DAY_MILLISECOND = 86400000;

    /**
     * 获取ISO8601格式化时间
     *
     * @return 格式化时间
     */
    public static String getISO8601FormatDate() {
        TimeZone timeZone = TimeZone.getTimeZone("UTC");
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'"); //"Z" to indicate UTC
        dateFormat.setTimeZone(timeZone);
        return dateFormat.format(new Date());
    }
}
