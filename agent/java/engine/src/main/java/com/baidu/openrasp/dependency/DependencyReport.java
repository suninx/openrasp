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

import com.baidu.openrasp.cloud.CloudHttp;
import com.baidu.openrasp.cloud.CloudTimerTask;
import com.baidu.openrasp.cloud.model.CloudCacheModel;
import com.baidu.openrasp.cloud.model.CloudRequestUrl;
import com.baidu.openrasp.cloud.model.GenericResponse;
import com.baidu.openrasp.cloud.utils.CloudUtils;
import com.baidu.openrasp.config.Config;
import com.baidu.openrasp.messaging.ErrorType;
import com.baidu.openrasp.messaging.LogTool;
import com.google.gson.Gson;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.apache.log4j.Logger;

/**
 * 依赖信息上报任务
 *
 * 职责:
 * 1. 定期收集项目中所有已加载的 JAR 依赖信息
 * 2. 将依赖信息上报到云控中心的 /v1/agent/dependency 接口
 * 3. 云控中心根据漏洞库检查项目中是否存在有漏洞的依赖
 *
 * 上报策略 (渐进式间隔):
 * - 前 3 次: 每 15 秒上报一次 (快速收集初始依赖信息)
 * - 第 4-6 次: 每 120 秒上报一次 (中期观察)
 * - 之后: 使用配置项 cloud.dependency_check_interval 的值
 *
 * 上报数据格式:
 * {
 *   "rasp_id": "xxx",
 *   "dependency": [
 *     {"product": "spring-core", "version": "5.3.0", "vendor": "org.springframework", ...},
 *     ...
 *   ]
 * }
 *
 * @author anyang
 * @create 2019/04/19
 */
public class DependencyReport extends CloudTimerTask {

    public static final Logger LOGGER = Logger.getLogger(DependencyReport.class.getName());
    private static int reportTimes = 0;
    private static final int FIRST_INTERNAL = 15;
    private static final int INIT_INTERNAL = 120;

    public DependencyReport() {
        super("OpenRASP Dependency Report Thread");
    }

    @Override
    public long getSleepTime() {
        if (reportTimes < 3) {
            reportTimes++;
            return FIRST_INTERNAL;
        } else if (reportTimes < 6) {
            reportTimes++;
            return INIT_INTERNAL;
        }
        return Config.getConfig().getDependencyCheckInterval();
    }

    @Override
    public void execute() {
        HashSet<Dependency> dependencyHashSet = DependencyFinder.getDependencySet();
        Map<String, Object> parameters = new HashMap<String, Object>();
        parameters.put("rasp_id", CloudCacheModel.getInstance().getRaspId());
        parameters.put("dependency", dependencyHashSet);
        LOGGER.info("start reporting " + dependencyHashSet.size() + " dependencies");
        String url = CloudRequestUrl.CLOUD_DEPENDENCY_REPORT_URL;
        GenericResponse response = new CloudHttp().commonRequest(url, new Gson().toJson(parameters));
        if (!CloudUtils.checkResponse(response)) {
            LogTool.warn(ErrorType.DEPENDENCY_REPORT_ERROR,
                    CloudUtils.handleError(ErrorType.DEPENDENCY_REPORT_ERROR, response));
        }
    }

    @Override
    public void handleError(Throwable t) {
        LogTool.warn(ErrorType.REGISTER_ERROR, "dependency report failed: " + t.getMessage(), t);
    }
}
