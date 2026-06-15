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

package com.baidu.openrasp;

import com.baidu.openrasp.cloud.model.HookWhiteModel;
import com.baidu.openrasp.config.Config;
import com.baidu.openrasp.exceptions.SecurityException;
import com.baidu.openrasp.hook.xxe.XXEHook;
import com.baidu.openrasp.messaging.ErrorType;
import com.baidu.openrasp.messaging.LogTool;
import com.baidu.openrasp.plugin.checker.CheckParameter;
import com.baidu.openrasp.plugin.checker.CheckerManager;
import com.baidu.openrasp.request.AbstractRequest;
import com.baidu.openrasp.request.DubboRequest;
import com.baidu.openrasp.request.HttpServletRequest;
import com.baidu.openrasp.response.HttpServletResponse;
import com.baidu.openrasp.transformer.CustomClassTransformer;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Hook处理器 - OpenRASP 核心调度中枢
 *
 * <p>职责说明：</p>
 * <ul>
 *   <li>作为所有 Hook 点的统一入口，负责接收来自字节码插桩后的方法调用</li>
 *   <li>管理请求生命周期（请求进入、请求退出）</li>
 *   <li>通过 ThreadLocal 维护线程级别的开关状态，避免递归检测和性能开销</li>
 *   <li>调度插件检测器（CheckerManager）执行安全检测逻辑</li>
 *   <li>根据检测结果决定是否阻断请求（抛出 SecurityException）</li>
 * </ul>
 *
 * <p>设计模式：门面模式（Facade Pattern）</p>
 * <p>将复杂的检测流程封装为简单的静态方法调用，降低 Hook 点与检测引擎的耦合度。</p>
 *
 * <p>线程安全设计：</p>
 * <ul>
 *   <li>{@link #enableHook} - 全局开关，使用 AtomicBoolean 保证原子性</li>
 *   <li>{@link #enableCurrThreadHook} - 线程局部开关，使用 ThreadLocal 隔离线程状态</li>
 *   <li>{@link #requestCache} / {@link #responseCache} - 请求/响应缓存，使用 ThreadLocal 保证线程隔离</li>
 * </ul>
 *
 * @see com.baidu.openrasp.plugin.checker.CheckerManager
 * @see com.baidu.openrasp.transformer.CustomClassTransformer
 */
@SuppressWarnings("unused")
public class HookHandler {
    /** 响应头标识键：标记该响应受 OpenRASP 保护 */
    public static final String OPEN_RASP_HEADER_KEY = "X-Protected-By";
    /** 响应头标识值 */
    public static final String OPEN_RASP_HEADER_VALUE = "OpenRASP";
    /** 请求ID响应头键，用于追踪和关联请求 */
    public static final String REQUEST_ID_HEADER_KEY = "X-Request-ID";
    /** 全局请求计数器，使用 AtomicLong 保证并发安全 */
    public static AtomicLong requestSum = new AtomicLong(0);
    public static final Logger LOGGER = Logger.getLogger(HookHandler.class.getName());
    /**
     * 全局 Hook 总开关
     * 使用 AtomicBoolean 保证多线程下的原子操作
     * 默认关闭，只有在引擎初始化完成后才开启
     */
    public static final AtomicBoolean enableHook = new AtomicBoolean(false);
    /**
     * 当前线程的 Hook 开关（ThreadLocal）
     * 用于控制单个请求处理线程是否进入 Hook 检测
     * 防止 RASP 自身调用链中的递归检测（避免无限循环）
     */
    private static ThreadLocal<Boolean> enableCurrThreadHook = new ThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return false;
        }
    };

    /**
     * 临时线程 Hook 开关缓存
     * 用于在 preShieldHook/postShieldHook 中保存和恢复线程开关状态
     * 实现对特定代码段的 Hook 屏蔽（Shield 机制）
     */
    private static ThreadLocal<Boolean> tmpEnableCurrThreadHook = new ThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return false;
        }
    };

    /**
     * 请求对象缓存（ThreadLocal）
     * 在请求进入时设置，请求退出时清除
     * 用于在 Hook 点检测时获取当前请求的上下文信息
     */
    public static ThreadLocal<AbstractRequest> requestCache = new ThreadLocal<AbstractRequest>() {
        @Override
        protected AbstractRequest initialValue() {
            return null;
        }
    };

    /**
     * 响应对象缓存（ThreadLocal）
     * 用于在需要阻断请求时发送错误响应
     */
    public static ThreadLocal<HttpServletResponse> responseCache = new ThreadLocal<HttpServletResponse>() {
        @Override
        protected HttpServletResponse initialValue() {
            return null;
        }
    };

    /** XSS 检测 Hook 开关，每个请求默认开启，检测到 XSS 后关闭避免重复检测 */
    public static ThreadLocal<Boolean> enableXssHook = new ThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return true;
        }
    };

    /** 命令执行 Hook 开关 */
    public static ThreadLocal<Boolean> enableCmdHook = new ThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return true;
        }
    };

    /** 空参数Map常量，用于 REQUEST 类型的检测（无需额外参数） */
    private static final Map<String, Object> EMPTY_MAP = new HashMap<String, Object>();

    /**
     * 关闭当前线程的 Hook 开关
     * 调用场景：RASP 内部代码执行需要调用可能触发 Hook 的方法时，
     * 先关闭当前线程 Hook 避免递归检测
     */
    public static void disableCurrThreadHook() {
        enableCurrThreadHook.set(false);
    }

    /**
     * 开启当前线程的 Hook 开关
     * 调用场景：RASP 内部代码执行完毕后恢复 Hook 检测
     */
    public static void enableCurrThreadHook() {
        enableCurrThreadHook.set(true);
    }

    /** 请求结束标记，用于控制请求生命周期 */
    public static ThreadLocal<Boolean> enableEnd = new ThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return true;
        }
    };

    public static boolean isEnableCurrThreadHook() {
        return enableCurrThreadHook.get();
    }

    /**
     * 用于关闭xss的hook点
     */
    public static void disableBodyXssHook() {
        enableXssHook.set(false);
    }

    /**
     * 用于开启xss的hook点
     */
    public static void enableBodyXssHook() {
        enableXssHook.set(true);
    }

    /**
     * 用于判断xss的hook点状态
     */
    public static boolean isEnableXssHook() {
        return enableXssHook.get();
    }

    /**
     * 用于测试新增hook点，并把hook信息当做log打印
     *
     * @param className hook点类名
     * @param method    hook点方法名
     * @param desc      hook点方法描述符
     * @param args      hook点参数列表
     */
    public static void checkCommon(String className, String method, String desc, Object... args) {
        LOGGER.debug("checkCommon: " + className + ":" + method + ":" + desc + " " + Arrays.toString(args));
    }

    /**
     * 屏蔽 Hook 的前置方法
     *
     * <p>Shield（屏蔽）机制：当 RASP 需要执行某些可能触发 Hook 的操作时
     * （如读取配置文件、发送网络请求等），临时关闭当前线程的 Hook 检测，
     * 避免 RASP 自身操作被误判为攻击。</p>
     *
     * <p>实现原理：保存当前线程 Hook 状态到 tmpEnableCurrThreadHook，然后关闭 Hook</p>
     *
     * @see #postShieldHook()
     */
    public static void preShieldHook() {
        tmpEnableCurrThreadHook.set(enableCurrThreadHook.get());
        disableCurrThreadHook();
    }

    /**
     * 屏蔽 Hook 的后置方法
     * 恢复 preShieldHook 保存的线程 Hook 状态
     *
     * @see #preShieldHook()
     */
    public static void postShieldHook() {
        if (tmpEnableCurrThreadHook.get()) {
            enableCurrThreadHook();
        }
    }

    /**
     * HTTP 请求进入 Hook 点的入口方法
     *
     * <p>处理流程：</p>
     * <ol>
     *   <li>检查前置条件（servlet/request 非空、线程 Hook 未开启、必要 Hook 已完成）</li>
     *   <li>开启当前线程的 Hook 开关</li>
     *   <li>创建 HttpServletRequest/HttpServletResponse 包装对象</li>
     *   <li>设置自定义响应头（X-Protected-By 等）</li>
     *   <li>缓存请求/响应到 ThreadLocal</li>
     *   <li>触发 REQUEST 类型的插件检测</li>
     * </ol>
     *
     * @param servlet  Servlet 对象（用于判断请求类型）
     * @param request  原始 HttpServletRequest 对象
     * @param response 原始 HttpServletResponse 对象
     */
    public static void checkRequest(Object servlet, Object request, Object response) {
        if (servlet != null && request != null && !enableCurrThreadHook.get()
                && CustomClassTransformer.isNecessaryHookComplete) {
            // 默认是关闭hook的，只有处理过HTTP requesst的线程才打开
            enableEnd.set(true);
            enableCurrThreadHook.set(true);
            //新的请求开启body xss hook点
            enableBodyXssHook();
            HttpServletRequest requestContainer = new HttpServletRequest(request);
            HttpServletResponse responseContainer = new HttpServletResponse(response);
            responseContainer.setHeader(REQUEST_ID_HEADER_KEY, requestContainer.getRequestId());
            //设置响应的用户自定义头部
            setUserDefinedResponseHeader(responseContainer);
            requestCache.set(requestContainer);
            responseCache.set(responseContainer);
            XXEHook.resetLocalExpandedSystemIds();
            doCheck(CheckParameter.Type.REQUEST, EMPTY_MAP);
        }
    }

    /**
     * 请求进入Dubbo的hook点
     *
     * @param request 请求实体
     */
    public static void checkDubboRequest(Object request) {
        if (request != null && !enableCurrThreadHook.get() && CustomClassTransformer.isDubboNecessaryHookComplete) {
            enableCurrThreadHook.set(true);
            //新的请求开启body xss hook点
            enableBodyXssHook();
            DubboRequest requestContainer = new DubboRequest(request);
            requestCache.set(requestContainer);
            XXEHook.resetLocalExpandedSystemIds();
            doCheck(CheckParameter.Type.REQUEST, EMPTY_MAP);
        }
    }

    /**
     * HTTP 请求退出 Hook 点
     *
     * <p>清理操作：</p>
     * <ul>
     *   <li>关闭当前线程的 Hook 开关，防止后续代码触发检测</li>
     *   <li>清除请求缓存，释放 ThreadLocal 引用避免内存泄漏</li>
     * </ul>
     */
    public static void onServiceExit() {
        enableCurrThreadHook.set(false);
        requestCache.set(null);
    }

    /**
     * 请求结束dubbo hook点
     * 请求结束后不可以在进入任何hook点
     */
    public static void onDubboExit() {
        enableCurrThreadHook.set(false);
        requestCache.set(null);
    }

    /**
     * 在过滤器中进入的hook点
     *
     * @param filter   过滤器
     * @param request  请求实体
     * @param response 响应实体
     */
    public static void checkFilterRequest(Object filter, Object request, Object response) {
        requestSum.incrementAndGet();
        checkRequest(filter, request, response);
    }

    /**
     * 在过滤器中进入dubbo的hook点
     *
     * @param request 请求实体
     */
    public static void checkDubboFilterRequest(Object request) {
        checkDubboRequest(request);
    }

    public static void onParseParameters() {
        AbstractRequest request = requestCache.get();
        if (request != null) {
            request.setCanGetParameter(true);
        }
    }

    /**
     * 处理请求阻断
     *
     * <p>当插件检测结果为阻断时：</p>
     * <ol>
     *   <li>通过 responseCache 发送错误响应（JSON/XML/HTML）</li>
     *   <li>抛出 SecurityException 终止请求处理</li>
     * </ol>
     *
     * @param parameter 检测参数对象，包含检测类型和阻断信息
     */
    private static void handleBlock(CheckParameter parameter) {
        SecurityException securityException = new SecurityException("Request blocked by OpenRASP");
        if (responseCache.get() != null) {
            responseCache.get().sendError(parameter);
        }
        throw securityException;
    }

    /**
     * 设置用户的自定义header
     *
     * @param response http请求的response
     */
    private static void setUserDefinedResponseHeader(HttpServletResponse response) {
        Map<Object, Object> headers = Config.getConfig().getResponseHeaders();
        if (headers != null && !headers.isEmpty()) {
            for (Map.Entry<Object, Object> entry : headers.entrySet()) {
                response.setHeader(entry.getKey().toString(), entry.getValue().toString());
            }
        }
    }

    /**
     * 实际执行安全检测的核心方法（无需请求上下文）
     *
     * <p>处理流程：</p>
     * <ol>
     *   <li>检查全局 Hook 开关是否开启</li>
     *   <li>创建 CheckParameter 检测参数对象</li>
     *   <li>调用 CheckerManager 执行插件检测</li>
     *   <li>记录检测耗时（debug 模式）</li>
     *   <li>如果检测结果为阻断，调用 handleBlock 处理</li>
     * </ol>
     *
     * @param type   检测类型（如 SQL注入、命令执行、文件操作等）
     * @param params 检测参数 Map，key 为参数名，value 为检测参数值
     */
    public static void doRealCheckWithoutRequest(CheckParameter.Type type, Map params) {
        if (!enableHook.get()) {
            return;
        }
        long a = 0;
        if (Config.getConfig().getDebugLevel() > 0) {
            a = System.currentTimeMillis();
        }
        boolean isBlock = false;
        CheckParameter parameter = new CheckParameter(type, params);
        try {
            isBlock = CheckerManager.check(type, parameter);
        } catch (Throwable e) {
            String msg = "plugin check error: " + e.getClass().getName() + " because: " + e.getMessage();
            AbstractRequest request = HookHandler.requestCache.get();
            if (request != null) {
                StringBuffer url = request.getRequestURL();
                if (!StringUtils.isEmpty(url)) {
                    msg = url + " " + msg;
                }
            }
            LogTool.error(ErrorType.PLUGIN_ERROR, msg, e);
        }
        if (a > 0) {
            long t = System.currentTimeMillis() - a;
            String message = "type=" + type.getName() + " " + "time=" + t;
            if (requestCache.get() != null) {
                LOGGER.info("request_id=" + requestCache.get().getRequestId() + " " + message);
            } else {
                LOGGER.info(message);
            }
        }
        if (isBlock) {
            handleBlock(parameter);
        }
    }

    /**
     * 检测入口方法（可在非请求线程中执行）
     *
     * <p>前置检查：</p>
     * <ul>
     *   <li>检查全局 Hook 开关</li>
     *   <li>检查 CPU 使用率是否超过阈值（熔断策略）</li>
     *   <li>检查云控注册状态</li>
     *   <li>检查 URL 白名单</li>
     * </ul>
     *
     * <p>注意：此方法会临时关闭线程 Hook 开关，防止检测过程中的递归调用</p>
     *
     * @param type   检测类型
     * @param params 检测参数 Map
     */
    public static void doCheckWithoutRequest(CheckParameter.Type type, Map params) {
        boolean enableHookCache = enableCurrThreadHook.get();
        try {
            enableCurrThreadHook.set(false);
            //当服务器的cpu使用率超过90%，禁用全部hook点
            if (Config.getConfig().getDisableHooks()) {
                return;
            }
            //当云控注册成功之前，不进入任何hook点
            if (Config.getConfig().getCloudSwitch() && Config.getConfig().getHookWhiteAll()) {
                return;
            }
            if (requestCache.get() != null) {
                try {
                    StringBuffer sb = requestCache.get().getRequestURL();
                    if (sb != null) {
                        String url = sb.substring(sb.indexOf("://") + 3);
                        if (HookWhiteModel.isContainURL(type.getCode(), url)) {
                            return;
                        }
                    }
                } catch (Exception e) {
                    LogTool.traceWarn(ErrorType.HOOK_ERROR, "white list check has failed: " + e.getMessage(), e);
                }
            }
            doRealCheckWithoutRequest(type, params);
        } catch (Throwable t) {
            if (t instanceof SecurityException) {
                throw (SecurityException) t;
            }
        } finally {
            enableCurrThreadHook.set(enableHookCache);
        }
    }

    /**
     * 请求线程的检测入口
     *
     * <p>仅在当前线程 Hook 开关开启时执行检测，
     * 通过 ThreadLocal 保证只有请求处理线程才会进入检测逻辑。</p>
     *
     * @param type   检测类型
     * @param params 检测参数 Map
     */
    public static void doCheck(CheckParameter.Type type, Map params) {
        if (enableCurrThreadHook.get()) {
            doCheckWithoutRequest(type, params);
        }
    }

}
