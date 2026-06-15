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

package com.baidu.openrasp.config;

import com.baidu.openrasp.cloud.syslog.DynamicConfigAppender;
import com.baidu.openrasp.cloud.utils.CloudUtils;
import com.baidu.openrasp.exceptions.ConfigLoadException;
import com.baidu.openrasp.messaging.ErrorType;
import com.baidu.openrasp.messaging.LogConfig;
import com.baidu.openrasp.messaging.LogTool;
import com.baidu.openrasp.tool.FileUtil;
import com.baidu.openrasp.tool.FilterConstructor;
import com.baidu.openrasp.tool.LRUCache;
import com.baidu.openrasp.tool.filemonitor.FileScanListener;
import com.baidu.openrasp.tool.filemonitor.FileScanMonitor;
import com.fuxi.javaagent.contentobjects.jnotify.JNotifyException;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * OpenRASP 全局配置管理类
 *
 * <p>职责说明：</p>
 * <ul>
 *   <li>解析 conf/openrasp.yml 配置文件</li>
 *   <li>提供所有配置项的访问接口</li>
 *   <li>支持配置文件的热更新（通过文件监控）</li>
 *   <li>支持云控配置的动态下发</li>
 *   <li>维护全局 LRU 缓存实例</li>
 * </ul>
 *
 * <p>设计模式：单例模式 + 观察者模式</p>
 * <ul>
 *   <li>单例模式：通过 static final instance 保证全局唯一</li>
 *   <li>观察者模式：实现 FileScanListener 监听配置文件变化</li>
 * </ul>
 *
 * <p>配置来源优先级：</p>
 * <ol>
 *   <li>云控下发配置（cloud.enable=true 时）</li>
 *   <li>本地配置文件（openrasp.yml）</li>
 *   <li>默认值（ConfigItem 中定义）</li>
 * </ol>
 *
 * @see ConfigItem
 * @see ConfigSetter
 * @see CustomResponseHtml
 */
public class Config extends FileScanListener {

    /** SQL异常错误码最大数量限制 */
    static final int MAX_SQL_EXCEPTION_CODES_COUNT = 100;
    /** 日志正则表达式最大数量 */
    static final int MAX_LOG_REGEX_COUNT = 20;
    /** 日志正则表达式最大长度 */
    static final int MAX_LOG_REGEX_LENGTH = 200;
    /** 配置目录名称 */
    static final String CONFIG_DIR_NAME = "conf";
    /** 配置文件名称 */
    static final String CONFIG_FILE_NAME = "openrasp.yml";
    public static final Logger LOGGER = Logger.getLogger(Config.class.getName());
    /** 文件监控模式：jnotify（文件系统事件）、scan（定时扫描）、disable（禁用） */
    public static final String[] FILE_MONITOR_MODE = new String[]{"jnotify", "scan", "disable"};
    /** RASP 安装根目录 */
    public static String baseDirectory;
    /** 文件监控 watch ID */
    static Object watchId;
    /** 初始化完成标记 */
    private static boolean isInit = false;
    /** 全局 LRU 缓存，用于 SQL 等检测结果缓存 */
    public static LRUCache<Object, String> commonLRUCache;

    /** 配置文件目录路径 */
    String configFileDir;
    /** 插件调用栈最大深度（用于反射监控等场景） */
    int pluginMaxStack;
    /** 插件执行超时时间（毫秒） */
    long pluginTimeout;
    /** 请求体最大保存字节数 */
    int bodyMaxBytes;
    /** SQL 慢查询最小行数阈值 */
    int sqlSlowQueryMinCount;
    /** 需要忽略的 Hook 点类型列表 */
    String[] ignoreHooks;
    /** 反射监控的方法列表 */
    String[] reflectionMonitorMethod;
    /** 拦截后的重定向 URL */
    String blockUrl;
    /** 需要注入自定义 HTML 的 URL 前缀 */
    String injectUrlPrefix;
    /** 请求参数编码 */
    String requestParamEncoding;
    /** OGNL 表达式最小长度（用于 OGNL 注入检测） */
    int ognlMinLength;
    /** 拦截响应状态码 */
    int blockStatusCode;
    /** 调试级别（0=关闭，>0=开启） */
    int debugLevel;
    /** 算法检测配置（JSON 格式） */
    JsonObject algorithmConfig;
    /** JSON 类型响应的拦截内容模板 */
    String blockJson;
    /** XML 类型响应的拦截内容模板 */
    String blockXml;
    /** HTML 类型响应的拦截内容模板 */
    String blockHtml;
    /** 是否启用插件过滤（文件不存在时是否进入检测） */
    boolean pluginFilter;
    /** 自定义客户端 IP 请求头名称 */
    String clientIp;
    /** 云控开关 */
    boolean cloudSwitch;
    /** 云控服务器地址 */
    String cloudAddress;
    /** 云控应用 ID */
    String cloudAppId;
    /** 云控应用密钥 */
    String cloudAppSecret;
    /** SQL LRU 缓存容量 */
    int sqlCacheCapacity;
    /** Syslog 开关 */
    boolean syslogSwitch;
    /** Syslog 服务器地址 */
    String syslogUrl;
    /** Syslog 标签 */
    String syslogTag;
    /** Syslog 重连间隔（毫秒） */
    int syslogReconnectInterval;
    /** 是否禁用全部 Hook 点（云控使用） */
    boolean hookWhiteAll;
    /** 日志最大突发数量 */
    int logMaxBurst;
    /** 云控心跳间隔（秒） */
    int heartbeatInterval;
    /** Syslog facility 值 */
    int syslogFacility;
    /** 是否启用 Java 反编译 */
    boolean decompileEnable;
    /** 自定义响应头 Map */
    Map<Object, Object> responseHeaders;
    /** 日志最大备份天数 */
    int logMaxBackUp;
    /** 依赖检查上报间隔（秒） */
    int dependencyCheckInterval;
    /** 是否启用依赖检查 */
    boolean dependencyCheckEnable;
    /** 弱密码列表（用于服务器弱口令检测） */
    List<String> securityWeakPasswords;
    /** 是否禁用全部 Hook 点（CPU 熔断使用） */
    boolean disableHooks;
    /** 是否启用 CPU 使用率熔断 */
    boolean cpuUsageEnable;
    /** CPU 使用率阈值百分比 */
    int cpuUsagePercent;
    /** CPU 使用率检查间隔（秒） */
    int cpuUsageCheckInterval;
    /** 是否验证 HTTPS 证书 */
    boolean isHttpsVerifyPeer;
    /** RASP 实例唯一标识 */
    String raspId;
    /** SQL 错误码配置（按数据库类型分类） */
    Map<String, Set<String>> sqlErrorCodes;
    /** SQL 状态码配置（按数据库类型分类） */
    Map<String, Set<String>> sqlErrorStates;
    /** 敏感日志正则表达式 Map */
    Map<String, String> logSensitiveRegex;
    /** LRU 内容匹配开关 */
    boolean lruCompareEnable;
    /** LRU 匹配最大字节数 */
    int lruCompareLimit;
    /** 响应采样间隔（秒） */
    int responseSamplerInterval;
    /** 响应采样突发数量 */
    int responseSamplerBurst;
    /** IAST（交互式应用安全测试）开关 */
    boolean iastEnable;
    /** 文件监控模式 */
    String fileMonitorMode;
    /** 文件监控扫描间隔（秒） */
    long fileMonitorInterval;
    /** 配置单例实例 */
    static Config instance;


    static {
        baseDirectory = FileUtil.getBaseDir();
        instance = new Config();
        instance.init();
        if (!instance.getCloudSwitch()) {
            CustomResponseHtml.load(baseDirectory);
        }
        isInit = true;
        //初始化全局缓存
        commonLRUCache = new LRUCache<Object, String>(instance.getSqlCacheCapacity());
        LOGGER.info("baseDirectory: " + baseDirectory);
    }

    /**
     * 构造函数，初始化全局配置
     */
    private Config() {
    }

    private void init() {
        this.configFileDir = baseDirectory + File.separator + CONFIG_DIR_NAME;
        String configFilePath = this.configFileDir + File.separator + CONFIG_FILE_NAME;
        try {
            loadConfigFromFile(new File(configFilePath), true);
            if (!getCloudSwitch()) {
                try {
                    FileScanMonitor.addMonitor(
                            baseDirectory, instance);
                } catch (JNotifyException e) {
                    throw new ConfigLoadException("add listener on " + baseDirectory + " failed because:" + e.getMessage());
                }
                addConfigFileMonitor();
            }
        } catch (FileNotFoundException e) {
            handleException("Could not find openrasp.yml, using default settings: " + e.getMessage(), e);
        } catch (JNotifyException e) {
            handleException("add listener on " + configFileDir + " failed because:" + e.getMessage(), e);
        } catch (Exception e) {
            handleException("cannot load properties file: " + e.getMessage(), e);
        }
        String configValidMsg = checkMajorConfig();
        if (configValidMsg != null) {
            LogTool.error(ErrorType.CONFIG_ERROR, configValidMsg);
            throw new ConfigLoadException(configValidMsg);
        }
    }

    /**
     * 检查关键配置选项
     */
    private String checkMajorConfig() {
        if (!StringUtils.isEmpty(raspId)) {
            if ((raspId.length() < 16 || raspId.length() > 512)) {
                return "the length of rasp.id must be between [16,512]";
            }
            for (int i = 0; i < raspId.length(); i++) {
                char a = raspId.charAt(i);
                if (!((a >= 'a' && a <= 'z') || (a >= '0' && a <= '9') || (a >= 'A' && a <= 'Z'))) {
                    return "the rasp.id can only contain letters and numbers";
                }
            }
        }
        return null;
    }

    @SuppressWarnings({"unchecked"})
    private synchronized void loadConfigFromFile(File file, boolean isInit) throws Exception {
        Map<String, Object> properties = null;
        try {
            if (file.exists()) {
                Yaml yaml = new Yaml(new FilterConstructor());
                properties = yaml.loadAs(new FileInputStream(file), Map.class);
                if (properties != null) {
                    for (String key : properties.keySet()) {
                        ConfigItem item = getConfigItem(key);
                        if (item == null) {
                            LogTool.warn(ErrorType.CONFIG_ERROR,
                                    "Unknown config key [" + key + "] found in yml configuration");
                        }
                    }
                }
            }
        } catch (Exception e) {
            LogTool.warn(ErrorType.CONFIG_ERROR, "openrasp.yml parsing failed: " + e.getMessage(), e);
        } finally {
            // 出现解析问题使用默认值
            for (ConfigItem item : ConfigItem.values()) {
                if (item.isProperties) {
                    setConfigFromProperties(item, properties, isInit);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    public synchronized void loadConfigFromCloud(Map<String, Object> configMap, boolean isInit) throws Exception {
        for (Map.Entry<String, Object> entry : configMap.entrySet()) {
            ConfigItem item = getConfigItem(entry.getKey());
            if (item == null) {
                LogTool.warn(ErrorType.CONFIG_ERROR,
                        "Unknown config key [" + entry.getKey() + "] found in cloud configuration");
                continue;
            }
            // 无法云控的参数
            if (entry.getKey().startsWith("cloud.") || entry.getKey().equals("rasp.id")) {
                continue;
            }

            Object value = null;
            if (entry.getKey().equals(ConfigItem.HOOK_WHITE.toString())) {
                if (entry.getValue() instanceof JsonObject) {
                    value = CloudUtils.getMapGsonObject().fromJson((JsonObject) entry.getValue(), Map.class);
                }
            } else if (entry.getKey().equals(ConfigItem.RESPONSE_HEADERS.toString())) {
                if (entry.getValue() instanceof JsonObject) {
                    value = CloudUtils.getMapGsonObject().fromJson((JsonObject) entry.getValue(), Map.class);
                }
            } else if (entry.getKey().equals(ConfigItem.SECURITY_WEAK_PASSWORDS.toString())) {
                if (entry.getValue() instanceof JsonArray) {
                    value = new Gson().fromJson((JsonArray) entry.getValue(), new TypeToken<List<String>>() {
                    }.getType());
                }
            } else if (entry.getValue() instanceof JsonPrimitive) {
                value = ((JsonPrimitive) entry.getValue()).getAsString();
            }
            try {
                if (value != null) {
                    setConfig(item, value, isInit);
                }
            } catch (Exception e) {
                // 出现解析问题使用默认值
                String message = "Configuration item " + entry.getKey() + " has invalid value "
                        + entry.getValue() + ", using default: " + item.setter.getDefaultValue();
                LogTool.warn(ErrorType.CONFIG_ERROR, message + ", reason: " + e.getMessage(), e);
                setDefaultValue(item);
            }
        }
    }

    private void reloadConfig(File file) {
        if (file.getName().equals(CONFIG_FILE_NAME)) {
            try {
                loadConfigFromFile(file, false);
                //单机模式下动态添加获取删除syslog和动态更新syslog tag
                if (!CloudUtils.checkCloudControlEnter()) {
                    //关闭或者打开syslog服务
                    LogConfig.syslogManager();
                    //更新syslog tag标志
                    DynamicConfigAppender.updateSyslogTag();
                    //是否开启log4j的debug
                    DynamicConfigAppender.enableDebug();
                    //更新log4j appender 打印日志的路径
                    DynamicConfigAppender.updateLog4jPath(false, null);
                    //更新log4j的日志限速
                    DynamicConfigAppender.fileAppenderAddBurstFilter();
                    //更新log4j的日志最大备份天数
                    DynamicConfigAppender.setLogMaxBackup();
                }
            } catch (Exception e) {
                LogTool.warn(ErrorType.CONFIG_ERROR, "update openrasp.yml failed: " + e.getMessage(), e);
            }
        }
    }

    private void addConfigFileMonitor() throws Exception {
        if (watchId != null) {
            FileScanMonitor.removeMonitor(watchId);
        }
        watchId = FileScanMonitor.addMonitor(configFileDir, new FileScanListener() {
            @Override
            public void onFileCreate(File file) {
                reloadConfig(file);
            }

            @Override
            public void onFileChange(File file) {
                reloadConfig(file);
            }

            @Override
            public void onFileDelete(File file) {
                reloadConfig(file);
            }
        });
    }

    private void setConfigFromProperties(ConfigItem item, Map<String, Object> properties, boolean isInit) throws Exception {
        String key = item.toString();
        Object value = null;
        if (properties != null) {
            value = properties.get(key);
        }
        if (value == null) {
            setDefaultValue(item);
        } else {
            try {
                setConfig(item, value, isInit);
            } catch (Exception e) {
                // 出现解析问题使用默认值
                String message = "set config " + item.toString() + " failed";
                LogTool.warn(ErrorType.CONFIG_ERROR, message + ", because: " + e.getMessage(), e);
                setDefaultValue(item);
            }
        }
    }

    private void setDefaultValue(ConfigItem item) {
        if (item.setter.setDefaultValue()) {
            LOGGER.info(item.toString() + " use the default value: " + item.setter.getDefaultValue());
        }
    }

    private void handleException(String message, Exception e) {
        LogTool.warn(ErrorType.CONFIG_ERROR, message, e);
    }

    /**
     * 获取配置单例
     *
     * @return Config单例对象
     */
    public static Config getConfig() {
        return instance;
    }

    /**
     * 获取当前jar包所在目录
     *
     * @return 当前jar包目录
     */
    public String getBaseDirectory() {
        return baseDirectory;
    }

    /**
     * 获取js脚本所在目录
     *
     * @return js脚本目录
     */
    public String getScriptDirectory() {
        return baseDirectory + "/plugins";
    }

    /**
     * 获取自定义插入 html 页面的 js 脚本
     *
     * @return js脚本内容
     */
    public String getCustomResponseScript() {
        return CustomResponseHtml.getInstance() != null ? CustomResponseHtml.getInstance().getContent() : null;
    }

    @Override
    public void onDirectoryCreate(File file) {
        reloadConfigDir(file);
    }

    @Override
    public void onDirectoryDelete(File file) {
        reloadConfigDir(file);
    }

    @Override
    public void onFileCreate(File file) {
        // ignore
    }

    @Override
    public void onFileChange(File file) {
        // ignore
    }

    @Override
    public void onFileDelete(File file) {
        // ignore
    }

    private void reloadConfigDir(File directory) {
        try {
            if (isInit) {
                if (directory.getName().equals(CustomResponseHtml.CUSTOM_RESPONSE_BASE_DIR)) {
                    CustomResponseHtml.load(baseDirectory);
                } else if (directory.getName().equals(CONFIG_DIR_NAME)) {
                    reloadConfig(new File(configFileDir + File.separator + CONFIG_FILE_NAME));
                }
            }
        } catch (Exception e) {
            LogTool.warn(ErrorType.CONFIG_ERROR, "update " + directory.getAbsolutePath() +
                    " failed: " + e.getMessage(), e);
        }
    }

    //--------------------可以通过插件修改的配置项-----------------------------------

    /**
     * 获取Js引擎执行超时时间
     *
     * @return 超时时间
     */
    public long getPluginTimeout() {
        return pluginTimeout;
    }

    /**
     * 设置需要插入自定义html的页面path前缀
     *
     * @return 页面path前缀
     */
    public String getInjectUrlPrefix() {
        return injectUrlPrefix;
    }

    /**
     * 保存HTTP请求体时最大保存长度
     *
     * @return 最大长度
     */
    public int getBodyMaxBytes() {
        return bodyMaxBytes;
    }

    public int getSqlSlowQueryMinCount() {
        return sqlSlowQueryMinCount;
    }

    /**
     * 需要忽略的挂钩点
     *
     * @return 需要忽略的挂钩点列表
     */
    public String[] getIgnoreHooks() {
        return this.ignoreHooks;
    }

    /**
     * 反射hook点传递给插件栈信息的最大深度
     *
     * @return 栈信息最大深度
     */
    public int getPluginMaxStack() {
        return pluginMaxStack;
    }

    /**
     * 获取反射监控的方法
     *
     * @return 需要监控的反射方法
     */
    public String[] getReflectionMonitorMethod() {
        return reflectionMonitorMethod;
    }

    /**
     * 获取敏感日志检测正则
     *
     * @return 正则信息
     */
    public Map<String, String> getLogSensitiveRegex() {
        return logSensitiveRegex;
    }

    /**
     * 获取 rasp id
     *
     * @return rasp id
     */
    public String getRaspId() {
        return raspId;
    }

    /**
     * 获取拦截自定义页面的url
     *
     * @return 拦截页面url
     */
    public String getBlockUrl() {
        return blockUrl;
    }

    /**
     * 获取允许传入插件的ognl表达式的最短长度
     *
     * @return ognl表达式最短长度
     */
    public int getOgnlMinLength() {
        return ognlMinLength;
    }

    /**
     * 获取拦截状态码
     *
     * @return 状态码
     */
    public int getBlockStatusCode() {
        return blockStatusCode;
    }

    /**
     * 获取 debugLevel 级别
     * 0是关闭，非0开启
     *
     * @return debugLevel 级别
     */
    public int getDebugLevel() {
        return debugLevel;
    }

    /**
     * 获取 LRU 内容匹配开关
     *
     * @return LRU 内容匹配开关
     */
    public boolean getLruCompareEnable() {
        return lruCompareEnable;
    }

    /**
     * 获取 LRU 匹配最长字节
     *
     * @return LRU 匹配最长字节
     */
    public int getLruCompareLimit() {
        return lruCompareLimit;
    }

    /**
     * 是否开启调试
     *
     * @return true 代表开启
     */
    public boolean isDebugEnabled() {
        return debugLevel > 0;
    }

    /**
     * 是否开启 iast
     *
     * @return true 代表开启
     */
    public boolean isIastEnabled() {
        return iastEnable;
    }

    public String getFileMonitorMode() {
        return fileMonitorMode;
    }

    public long getFileMonitorInterval() {
        return fileMonitorInterval;
    }

    /**
     * 获取检测算法配置
     *
     * @return 配置的 json 对象
     */
    public JsonObject getAlgorithmConfig() {
        return algorithmConfig;
    }

    /**
     * 获取 sql 异常检测过滤的 sql 错误码
     *
     * @return sql 错误码列表
     */
    public Map<String, Set<String>> getSqlErrorCodes() {
        return sqlErrorCodes;
    }

    /**
     * 获取 sql 异常检测过滤的 sql 状态码
     *
     * @return sql 状态码列表
     */
    public Map<String, Set<String>> getSqlErrorStates() {
        return sqlErrorStates;
    }

    /**
     * 获取请求参数编码
     *
     * @return 请求参数编码
     */
    public String getRequestParamEncoding() {
        return requestParamEncoding;
    }

    /**
     * 获取响应的contentType类型
     *
     * @return 返回contentType类型
     */
    public String getBlockJson() {
        return blockJson;
    }

    /**
     * 获取响应的contentType类型
     *
     * @return 返回contentType类型
     */
    public String getBlockXml() {
        return blockXml;
    }

    /**
     * 获取响应的contentType类型
     *
     * @return 返回contentType类型
     */
    public String getBlockHtml() {
        return blockHtml;
    }

    /**
     * 获取对于文件的include/reaFile等hook点，当文件不存在时，
     * 是否调用插件的开关状态
     *
     * @return 返回是否进入插件
     */
    public boolean getPluginFilter() {
        return pluginFilter;
    }

    /**
     * 获取自定义的请求头
     *
     * @return 返回请求头
     */
    public String getClientIp() {
        return clientIp;
    }

    /**
     * 获取sql的lruCache的大小
     *
     * @return 缓存的大小
     */
    public int getSqlCacheCapacity() {
        return sqlCacheCapacity;
    }

    /**
     * 获取是否启用syslog开关状态
     *
     * @return syslog开关状态
     */
    public boolean getSyslogSwitch() {
        return syslogSwitch;
    }

    /**
     * 获取syslog上传日志的地址
     *
     * @return syslog上传日志的地址
     */
    public String getSyslogUrl() {
        return syslogUrl;
    }

    /**
     * 获取syslog的layout中的tag字段信息
     *
     * @return syslog的layout中的tag字段信息
     */
    public String getSyslogTag() {
        return syslogTag;
    }

    /**
     * 获取 syslog 的 facility 字段信息
     *
     * @return syslog 的 facility 字段信息
     */
    public int getSyslogFacility() {
        return syslogFacility;
    }

    /**
     * 获取 syslog 的重连时间
     *
     * @return syslog 的重连时间
     */
    public int getSyslogReconnectInterval() {
        return syslogReconnectInterval;
    }

    /**
     * 获取日志每分钟上传的条数
     *
     * @return 日志每分钟上传的条数
     */
    public int getLogMaxBurst() {
        return logMaxBurst;
    }

    /**
     * 获取是否禁用全部 hook 点
     *
     * @return 是否禁用全部 hook 点
     */
    public boolean getHookWhiteAll() {
        return hookWhiteAll;
    }

    /**
     * 设置是否禁用全部 hook 点
     *
     * @param hookWhiteAll 是否禁用全部hook点
     */
    public synchronized void setHookWhiteAll(String hookWhiteAll) {
        this.hookWhiteAll = Boolean.parseBoolean(hookWhiteAll);
    }

    /**
     * 获取是否禁用全部 hook 点
     *
     * @return 是否禁用全部 hook 点
     */
    public boolean getDisableHooks() {
        return disableHooks;
    }

    /**
     * 设置是否禁用全部hook点，
     *
     * @param disableHooks 是否禁用全部hook点
     */
    public synchronized void setDisableHooks(String disableHooks) {
        this.disableHooks = Boolean.parseBoolean(disableHooks);
    }

    /**
     * 获取云控的开关状态
     *
     * @return 云控开关状态
     */
    public boolean getCloudSwitch() {
        return cloudSwitch;
    }

    /**
     * 获取云控地址
     *
     * @return 返回云控地址
     */
    public String getCloudAddress() {
        return cloudAddress;
    }

    /**
     * 获取云控的请求的 appid
     *
     * @return 云控的请求的 appid
     */
    public String getCloudAppId() {
        return cloudAppId;
    }

    /**
     * 获取云控的请求的 appSecret
     *
     * @return 云控的请求的 appSecret
     */
    public String getCloudAppSecret() {
        return cloudAppSecret;
    }

    /**
     * 获取云控的心跳请求间隔，
     *
     * @return 云控的心跳请求间隔
     */
    public int getHeartbeatInterval() {
        return heartbeatInterval;
    }

    /**
     * 获取java反编译的开关状态
     *
     * @return java反编译的开关状态
     */
    public boolean getDecompileEnable() {
        return decompileEnable;
    }

    /**
     * 获取response header数组
     *
     * @return response header数组
     */
    public Map<Object, Object> getResponseHeaders() {
        return responseHeaders;
    }

    /**
     * 获取log4j最大日志备份天数
     *
     * @return log4j最大日志备份天数
     */
    public int getLogMaxBackUp() {
        return logMaxBackUp;
    }

    /**
     * 获取dependencyChecker的上报时间间隔
     *
     * @return dependencyChecker的上报时间间隔
     */
    public int getDependencyCheckInterval() {
        return dependencyCheckInterval;
    }

    public boolean isDependencyCheckEnable() {
        return dependencyCheckEnable;
    }

    public List<String> getSecurityWeakPasswords() {
        return securityWeakPasswords;
    }

    /**
     * 获取agent是否开启cpu熔断策略
     *
     * @return 是否开启cpu熔断策略
     */
    public boolean getCpuUsageEnable() {
        return cpuUsageEnable;
    }

    /**
     * 获取熔断检测时间间隔，单位/秒
     *
     * @return 时间间隔
     */
    public int getCpuUsageCheckInterval() {
        return cpuUsageCheckInterval;
    }

    /**
     * 获取cpu的使用率的百分比
     *
     * @return cpu的使用率的百分比
     */
    public int getCpuUsagePercent() {
        return cpuUsagePercent;
    }

    /**
     * 获取是否进行 https 证书验证
     *
     * @return 是否进行 https 证书验证
     */
    public boolean isHttpsVerifyPeer() {
        return isHttpsVerifyPeer;
    }

    public int getResponseSamplerInterval() {
        return responseSamplerInterval;
    }

    public int getResponseSamplerBurst() {
        return responseSamplerBurst;
    }

    //--------------------------统一的配置处理------------------------------------

    /**
     * 统一配置设置接口
     *
     * <p>所有配置修改的入口方法，支持以下来源：</p>
     * <ul>
     *   <li>本地配置文件加载（isInit=true）</li>
     *   <li>云控配置下发（isInit=false）</li>
     *   <li>JavaScript 插件动态修改</li>
     * </ul>
     *
     * <p>特殊处理：</p>
     * <ul>
     *   <li>rasp.id 在运行时不允许修改</li>
     *   <li>配置值类型统一转换为 String/Map/List</li>
     *   <li>配置修改失败时记录警告日志</li>
     * </ul>
     *
     * @param item    配置项枚举
     * @param value   配置值
     * @param isInit  是否为初始化阶段
     * @return 是否配置成功
     * @throws Exception 配置异常
     */
    public boolean setConfig(ConfigItem item, Object value, boolean isInit) throws Exception {
        try {
            if (ConfigItem.RASP_ID.equals(item)) {
                if (!isInit && !value.equals(raspId)) {
                    LOGGER.info("can not update the value of rasp.id at runtime");
                    return false;
                }
            }
            if (!(value instanceof String) && !(value instanceof Map) && !(value instanceof List)) {
                value = String.valueOf(value);
            }
            item.setter.setValue(value);
            if (isInit) {
                LOGGER.info(item.toString() + ": " + String.valueOf(value));
            } else {
                LOGGER.info("configuration item \"" + item.toString() +
                        "\" changed to \"" + String.valueOf(value) + "\"");
            }
        } catch (Exception e) {
            if (!isInit) {
                LOGGER.warn("configuration item \"" + item.toString() + "\" failed to change to \"" + value + "\"" + " because:" + e.getMessage());
            }
            // 初始化配置过程中,如果报错需要继续使用默认值执行
            if (!(e instanceof ConfigLoadException)) {
                throw new ConfigLoadException(e);
            }
            throw e;
        }
        return true;
    }

    // config项赋值前检测key是否是rasp规定的字段
    public ConfigItem getConfigItem(String key) {
        if (!StringUtils.isEmpty(key)) {
            for (ConfigItem item : ConfigItem.values()) {
                if (item.toString().equals(key)) {
                    return item;
                }
            }
        }
        return null;
    }
}
