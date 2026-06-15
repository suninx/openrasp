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

import com.baidu.openrasp.HookHandler;
import com.baidu.openrasp.cloud.model.CloudCacheModel;
import com.baidu.openrasp.cloud.model.CloudRequestUrl;
import com.baidu.openrasp.cloud.model.GenericResponse;
import com.baidu.openrasp.messaging.ErrorType;
import com.baidu.openrasp.messaging.LogTool;
import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * 统计数据上报任务
 *
 * 职责:
 * 1. 每小时向云控中心上报 Agent 处理的请求总量
 * 2. 使用 LRU 缓存存储历史未成功上报的数据, 确保数据不丢失
 * 3. 上报成功后清除缓存, 失败则保留等待下次重试
 *
 * 上报间隔: 3600 秒 (1 小时)
 *
 * 上报数据格式:
 * {
 *   "rasp_id": "xxx",
 *   "time": 1234567890000,  // 时间戳
 *   "request_sum": 12345     // 请求数量
 * }
 *
 * @author anyang
 * @create 2018/09/28
 */
public class StatisticsReport extends CloudTimerTask {

    /** 上报间隔 (秒), 默认 1 小时 */
    private static final int STATISTICS_REPORT_INTERVAL = 3600;

    public StatisticsReport() {
        super("OpenRASP Statistics Thread");
    }

    @Override
    public long getSleepTime() {
        return STATISTICS_REPORT_INTERVAL;
    }

    @Override
    public void execute() {
        TreeMap<Long, Long> temp = new TreeMap<Long, Long>();
        temp.put(System.currentTimeMillis(), HookHandler.requestSum.getAndSet(0));
        if (CloudCacheModel.reportCache.realSize() != 0) {
            for (Map.Entry<Long, Long> entry : CloudCacheModel.reportCache.getEntrySet()) {
                temp.put(entry.getKey(), entry.getValue());
            }
        }
        for (Map.Entry<Long, Long> entry : temp.entrySet()) {
            Map<String, Object> params = new HashMap<String, Object>();
            params.put("rasp_id", CloudCacheModel.getInstance().raspId);
            params.put("time", entry.getKey());
            params.put("request_sum", entry.getValue());
            String content = new Gson().toJson(params);
            String url = CloudRequestUrl.CLOUD_STATISTICS_REPORT_URL;
            GenericResponse response = new CloudHttp().commonRequest(url, content);
            if (response != null) {
                Integer responseCode = response.getResponseCode();
                if (responseCode != null && responseCode >= 200 && responseCode < 300) {
                    CloudCacheModel.reportCache.remove(entry.getKey());
                } else {
                    CloudCacheModel.reportCache.put(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    @Override
    public void handleError(Throwable t) {
        try {
            LogTool.warn(ErrorType.STATISTICSREPORT_ERROR, t.getMessage(), t);
        } catch (Throwable e) {
            System.out.println("OpenRASP timer logger failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
