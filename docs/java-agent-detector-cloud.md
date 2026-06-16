# OpenRASP Java Agent - Detector/Cloud/Messaging/Boot 模块分析文档

> 本文档涵盖 Java Agent 的服务器探测、云控通信、日志系统、依赖检测、异常体系和启动引导模块。

---

## 目录

- [一、Boot 启动引导模块](#一boot-启动引导模块)
- [二、Detector 服务器探测模块](#二detector-服务器探测模块)
- [三、Cloud 云控通信模块](#三cloud-云控通信模块)
- [四、Messaging 日志系统模块](#四messaging-日志系统模块)
- [五、Dependency 依赖检测模块](#五dependency-依赖检测模块)
- [六、Exceptions 异常体系模块](#六exceptions-异常体系模块)

---

## 一、Boot 启动引导模块

### 1.1 模块总览

Boot 模块是 RASP Agent 的入口层，负责在 JVM 启动时加载和初始化 RASP 引擎。

| 类名 | 职责 |
|------|------|
| `Agent` | Java Agent 入口类，提供 premain/agentmain 方法 |
| `Module` | 模块生命周期接口 (start/release) |
| `ModuleContainer` | 模块容器，负责加载 JAR 并实例化模块入口类 |
| `ModuleLoader` | 模块加载器，管理安装目录和引擎初始化 |
| `JarFileHelper` | JAR 工具类，将 RASP JAR 加入 Bootstrap ClassPath |

### 1.2 Agent.java

**路径**: `agent/java/boot/src/main/java/com/baidu/openrasp/Agent.java`

**职责**: RASP Agent 的入口类，作为 Java Agent 在应用启动时先于主函数加载。

**两种加载模式**:
1. **premain**: JVM 启动时通过 `-javaagent` 参数加载（标准模式）
2. **agentmain**: 运行时通过 Attach API 动态加载（热加载模式）

**启动流程**:
```
JVM 启动 -> premain()
  -> JarFileHelper.addJarToBootstrap()  // 将 RASP JAR 加入 Bootstrap ClassPath
  -> readVersion()                       // 读取版本信息和 PID
  -> ModuleLoader.load()                 // 加载引擎模块
    -> ModuleContainer                   // 加载 rasp-engine.jar
      -> Engine.start()                  // 初始化 Hook、配置、检测引擎
```

**关键字段**:
- `projectVersion`: 项目版本号（从 MANIFEST.MF 读取）
- `buildTime`: 构建时间
- `gitCommit`: Git 提交哈希
- `pid`: 当前 JVM 进程 PID

**设计亮点**:
- 在 `readVersion()` 中提前获取 PID，解决死锁导致应用启动异常的问题（#435）
- 使用 Apache Commons CLI 解析命令行参数，支持 `-v`（版本）和 `-h`（帮助）

### 1.3 Module.java

**路径**: `agent/java/boot/src/main/java/com/baidu/openrasp/Module.java`

**职责**: 定义 RASP 子模块的统一生命周期接口。

**常量定义**:
- `START_MODE_ATTACH = "attach"` - Attach 模式标识
- `START_MODE_NORMAL = "normal"` - 标准启动模式标识
- `START_ACTION_INSTALL = "install"` - 安装动作标识
- `START_ACTION_UNINSTALL = "uninstall"` - 卸载动作标识

**接口方法**:
- `start(String mode, Instrumentation inst)` - 启动模块
- `release(String mode)` - 释放模块资源

### 1.4 ModuleContainer.java

**路径**: `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleContainer.java`

**职责**: 加载子模块 JAR 包并实例化模块入口类。

**ClassLoader 兼容性处理**:
- **JDK 8**: 使用 `URLClassLoader.addURL()` 动态加载 JAR
- **JDK 9+**: 使用 `appendToClassPathForInstrumentation()` 方法
- **WebLogic**: 使用自定义 ClassLoader 的 addURL 方法

**模块加载流程**:
1. 读取 JAR 的 MANIFEST.MF 获取模块名和入口类名
2. 根据 JDK 版本选择合适的 ClassLoader 加载方式
3. 实例化模块入口类（Module 接口实现）
4. 委托调用 `module.start(mode, inst)`

### 1.5 ModuleLoader.java

**路径**: `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleLoader.java`

**职责**: 管理 RASP 安装目录和引擎模块的加载。

**核心功能**:
1. 确定 RASP 的安装目录（baseDirectory）
2. 加载和初始化引擎模块（rasp-engine.jar）
3. 处理 JBoss/Wildfly 的特殊启动配置
4. 判断 JDK 版本（JDK 8 vs JDK 9+ 模块化）
5. 支持 Agent 的安装和卸载操作

**JBoss 兼容性处理**:
- 设置 `jboss.modules.system.pkgs` 系统属性，将 RASP 包暴露给 JBoss 模块系统
- 设置 `java.util.logging.manager` 使用 JBoss LogManager
- 预加载 JBoss 日志和 Servlet API 相关 JAR

**JDK 版本检测**:
```java
// isModularityJdk() 方法判断是否为 JDK 9+ 模块化版本
if (major == 1) return minor >= 9;  // JDK 1.9+ = JDK 9
else if (major >= 9) return true;   // JDK 9+
```

### 1.6 JarFileHelper.java

**路径**: `agent/java/boot/src/main/java/com/baidu/openrasp/JarFileHelper.java`

**职责**: 将 RASP Agent JAR 添加到 Bootstrap ClassPath。

**为什么需要添加到 Bootstrap ClassPath**:
- RASP 需要 Hook Java 核心类（如 `java.lang.Runtime`, `java.io.File` 等）
- 这些核心类由 Bootstrap ClassLoader 加载
- 如果 RASP 的 Hook 类不在 Bootstrap ClassPath 中，会导致 `ClassNotFoundException` 或 `LinkageError`

---

## 二、Detector 服务器探测模块

### 2.1 模块总览

Detector 模块负责在 JVM 加载类时自动识别目标服务器类型，并完成初始化。

| 类名 | 标识类 | 服务器类型 |
|------|--------|-----------|
| `TomcatDetector` | `org/apache/catalina/Server` | Apache Tomcat |
| `JettyDetector` | `org/eclipse/jetty/server/Server` | Eclipse Jetty |
| `JBossDetector` | `org/jboss/Main` | JBoss AS 4.x/5.x/6.x |
| `JBossEAPDetector` | `org/jboss/modules/Main` | JBoss EAP 6.x+ |
| `WeblogicDetector` | `weblogic/servlet/internal/WebAppServletContext` | Oracle WebLogic |
| `WebsphereDetector` | `org/eclipse/core/launcher/Main` | IBM WebSphere |
| `ResinDetector` | `com/caucho/server/resin/Resin` | Caucho Resin |
| `UndertowDetector` | `io/undertow/server/HttpHandler` | JBoss Undertow/WildFly |
| `DubboDetector` | `com/alibaba/dubbo/rpc/filter/GenericFilter` | Alibaba Dubbo (RPC) |
| `SpringbootDetector` | `org/apache/catalina/startup/Bootstrap` | Spring Boot 标识 |
| `TongWebDetector` | `com/tongweb/web/thor/Server` | 东方通 TongWeb 6.x |
| `TongWeb7Detector` | `com/tongweb/catalina/Server` | 东方通 TongWeb 7.x |
| `BESDetector` | `com/bes/enterprise/webtier/Server` | 宝兰德 BES |
| `PasWebDetector` | `com/primeton/pas/container/Server` | 普元 PasWeb |

### 2.2 ServerDetector.java（抽象基类）

**路径**: `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetector.java`

**设计模式**: 模板方法模式 (Template Method Pattern)

**职责**:
1. 定义服务器探测的统一接口规范（`isClassMatched` + `handleServerInfo`）
2. 探测成功后自动完成初始化：启用 Hook、注册云控、启动 CPU 监控
3. 根据服务器类型执行对应的基线安全检测

**探测流程**:
```
ClassTransformer.transform()
  -> ServerDetectorManager.detectServer()
    -> 遍历所有 Detector 子类
      -> isClassMatched(className) 匹配标识类
      -> handleServer() 触发初始化
        -> handleServerInfo() 获取版本
        -> enableHook = true
        -> sendRegister() 云控注册或基线检测
        -> CpuMonitorManager.start()
```

**关键方法**:

| 方法 | 说明 |
|------|------|
| `handleServer()` | 统一入口，调用子类获取信息后执行初始化 |
| `isClassMatched()` | 抽象方法，判断类名是否为标识类 |
| `handleServerInfo()` | 抽象方法，提取服务器版本信息 |
| `sendRegister()` | 云控注册或本地基线检测 |
| `checkServerPolicy()` | 服务器基线安全检测 |
| `isWildfly()` | 鉴别 Wildfly 与 JBoss EAP |

**sendRegister() 两种模式**:
1. **云控模式** (`cloud.enable=true`): 创建 Register 对象向云控中心注册，注册成功后回调 `CloudManager.init()`
2. **本地模式**: 在独立守护线程中执行服务器基线安全检测，避免在 Transformer 线程中提前加载需要 Hook 的类导致死锁

### 2.3 ServerDetectorManager.java

**路径**: `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetectorManager.java`

**设计模式**: 单例模式

**职责**: 统一管理和持有所有服务器探测器实例。

**探测顺序**（影响首次匹配结果）:
1. TomcatDetector（优先，因为 Spring Boot 内嵌 Tomcat 也使用相同标识类）
2. JBossDetector
3. JBossEAPDetector
4. JettyDetector
5. WeblogicDetector
6. ResinDetector
7. WebsphereDetector
8. UndertowDetector
9. DubboDetector
10. SpringbootDetector
11. TongWebDetector
12. TongWeb7Detector
13. BESDetector
14. PasWebDetector

### 2.4 各服务器探测器详解

#### 2.4.1 TomcatDetector

**特殊处理**: JBoss/Wildfly 底层也使用 Tomcat 的 Catalina 容器，因此需要额外判断是否运行在 JBoss 环境中（通过检查 ClassLoader 中是否存在 `org.jboss` 包）。如果检测到 JBoss 环境，则不将当前实例标记为 Tomcat，避免误报。

**版本获取**: 反射调用 `org.apache.catalina.util.ServerInfo.getServerNumber()`

#### 2.4.2 JBossDetector

**标识类**: `org/jboss/Main`（JBoss AS 4.x/5.x/6.x 的启动入口类）

**特殊处理**: 自动从 JAR 路径推算 JBoss Home 目录并设置系统属性 `jboss.home.dir`

#### 2.4.3 JBossEAPDetector

**标识类**: `org/jboss/modules/Main`（JBoss Modules 框架的启动入口）

**特殊处理**: JBoss EAP 和 Wildfly 共享相同的启动标识类，需要通过 `isWildfly()` 方法区分。如果是 Wildfly 则返回 false，由 UndertowDetector 负责处理。

#### 2.4.4 WebsphereDetector

**版本获取**: 解析 `{WAS_INSTALL_ROOT}/properties/version/WAS.product` XML 文件中的版本号

**特殊处理**: 使用自定义 `EntityResolver` 忽略 DTD 校验，避免在离线环境中因无法访问 DTD 而导致 XML 解析失败。

#### 2.4.5 SpringbootDetector

**作用**: 此探测器不负责识别具体的服务器类型，而是用于区分 Tomcat 的启动方式。

**区分逻辑**:
- 检测到 `Bootstrap` 类 → Tomcat 标准启动方式（通过 catalina.sh）
- 未检测到 → Spring Boot 内嵌 Tomcat 启动（通过 java -jar）

#### 2.4.6 DubboDetector

**特殊处理**: Dubbo 不是 Web 服务器，探测结果通过 `setExtraInfo()` 记录，而非 `setServerInfo()`，不影响主服务器类型的判定。

#### 2.4.7 TongWebDetector / TongWeb7Detector

| 探测器 | 版本 | 内核 | 标识类路径 |
|--------|------|------|-----------|
| TongWebDetector | 6.x 及以下 | Thor 内核 | `com/tongweb/web/thor/Server` |
| TongWeb7Detector | 7.x | Catalina 内核 | `com/tongweb/catalina/Server` |

### 2.5 Wildfly 与 JBoss EAP 鉴别机制

`ServerDetector.isWildfly()` 方法通过以下策略鉴别:
1. 先检查 `bin/init.d` 目录下是否存在包含 "wildfly" 的文件
2. 若不存在，则读取根目录下 `README.txt` 文件内容检查是否包含 "wildfly"

---

## 三、Cloud 云控通信模块

### 3.1 模块总览

Cloud 模块负责 Agent 与云控中心的通信，包括注册、心跳、日志上传和统计上报。

| 类名 | 职责 |
|------|------|
| `CloudManager` | 云控管理器，初始化 HTTP Appender 和定时任务 |
| `CloudHttp` | HTTP 请求客户端，支持 HTTPS 和 GZIP |
| `CloudTimerTask` | 定时任务抽象基类（模板方法模式） |
| `Register` | 云控注册接口 |
| `KeepAlive` | 心跳任务（配置同步 + 插件更新） |
| `StatisticsReport` | 统计数据上报任务 |
| `Request` | HTTP 请求接口定义 |
| `ThreadPool` | 异步 HTTP 请求线程池 |

**Model 子包**:

| 类名 | 职责 |
|------|------|
| `CloudCacheModel` | 云控数据缓存模型（单例） |
| `CloudRequestUrl` | 云控 API 地址常量 |
| `GenericResponse` | 通用响应模型 |
| `HookWhiteModel` | Hook 点白名单缓存 |
| `AppenderCache` | 日志重传缓存 |
| `AppenderMappedLogger` | Appender 与 Logger 的映射关系 |

**Utils 子包**:

| 类名 | 职责 |
|------|------|
| `CloudUtils` | 云控工具类（JSON 解析、响应校验等） |
| `DoubleArrayTrie` | 双数组字典树（用于白名单前缀匹配） |

**Syslog 子包**:

| 类名 | 职责 |
|------|------|
| `DynamicConfigAppender` | 动态配置 Appender |
| `ExtPatternParser` | 扩展日志格式解析器 |
| `RaspCustomLayout` | 自定义日志布局 |

### 3.2 CloudManager.java

**职责**: 在 Agent 注册成功后，初始化云控相关的 HTTP 日志上传通道和定时任务。

**初始化流程**:
```
ServerDetector.sendRegister()
  -> Register (异步注册)
    -> 注册成功回调
      -> CloudManager.init()
        -> 创建根 HTTP Appender (上传 RASP 运行异常日志)
        -> 创建攻击告警 HTTP Appender (上传攻击检测日志)
        -> 创建策略告警 HTTP Appender (上传策略违规日志)
        -> 启动 KeepAlive 心跳线程
        -> 启动 StatisticsReport 统计上报线程
```

### 3.3 CloudHttp.java

**职责**: 向云控中心发送 HTTP POST 请求。

**两种请求模式**:
- `commonRequest`: 通用请求，用于注册、心跳、统计上报等，失败时记录错误日志
- `logRequest`: 日志上传请求，异常日志上传失败时不重复记录错误（防止循环）

**请求流程**:
1. 建立 HTTP(S) 连接
2. 设置请求头：Content-Type, AppID, AppSecret, Accept-Encoding
3. 写入 JSON 请求体
4. 读取响应（支持 GZIP 解压）
5. 解析 JSON 响应为 GenericResponse 对象

**HTTPS 支持**: 当配置 `https.verify_peer=false` 时，禁用 SSL 证书校验和主机名校验，允许连接自签名证书的 HTTPS 服务器。

### 3.4 CloudTimerTask.java

**设计模式**: 模板方法模式 (Template Method Pattern)

**职责**: 提供通用的定时任务执行框架。

**子类**:
- `KeepAlive`: 心跳上报任务
- `StatisticsReport`: 统计数据上报任务
- `DependencyReport`: 依赖信息上报任务

**任务主循环逻辑**:
1. 检查 `isAlive` 标志
2. 如果未暂停，执行 `execute()`
3. 执行失败时调用 `handleError()` 但不退出循环
4. 无论是否成功，都执行 `Thread.sleep(getSleepTime() * 1000)`
5. 第一次执行不等待（sleep 在 execute 之后）

**生命周期管理**:
- `start()`: 启动任务线程
- `stop()`: 停止任务（设置 isAlive=false）
- `suspend()`: 暂停任务（跳过 execute）
- `resume()`: 恢复任务执行

### 3.5 Register.java

**职责**: 在独立线程中向云控中心发送注册请求。

**注册信息**:
- Agent 唯一标识（rasp_id）
- RASP 版本号、主机名、操作系统信息
- 服务器类型和版本
- 安装目录、本地 IP、心跳间隔
- 系统环境变量

**重试机制**: 注册失败后自动重试，间隔 300 秒（5 分钟）

### 3.6 KeepAlive.java

**职责**: 定期向云控中心发送心跳请求。

**心跳间隔**: 由配置项 `cloud.heartbeat_interval` 控制（默认 30 秒）

**配置更新流程**:
```
心跳响应 -> 解析 config/plugin 字段
  -> 更新 Config 配置
  -> 更新 DynamicConfigAppender (日志路径/限速/Syslog)
  -> 更新插件脚本 (JS.UpdatePlugin)
  -> 更新成功后立即发送一次心跳确认
```

**RASP_NOT_FOUND 处理**: 当云控中心返回 `RASP_NOT_FOUND` 时，自动触发重新注册：
1. 暂停心跳任务
2. 禁用所有 Hook 点
3. 启动新的 Register 线程
4. 注册成功后恢复 Hook 和心跳

### 3.7 StatisticsReport.java

**职责**: 每小时向云控中心上报 Agent 处理的请求总量。

**上报间隔**: 3600 秒（1 小时）

**数据可靠性**: 使用 LRU 缓存（最大 500 条）存储历史未成功上报的数据，上报成功后清除缓存，失败则保留等待下次重试。

### 3.8 CloudRequestUrl.java

**云控 API 端点**:

| 端点 | 用途 |
|------|------|
| `/v1/agent/rasp` | Agent 注册 |
| `/v1/agent/heartbeat` | 心跳（配置同步 + 插件更新） |
| `/v1/agent/log/attack` | 攻击告警日志上传 |
| `/v1/agent/log/policy` | 策略违规日志上传 |
| `/v1/agent/log/error` | 运行异常日志上传 |
| `/v1/agent/report` | 统计数据上报 |
| `/v1/agent/dependency` | 依赖信息上报 |

### 3.9 HookWhiteModel.java

**职责**: 缓存 Hook 点的白名单信息，使用双数组字典树（DoubleArrayTrie）实现高效的 URL 前缀匹配。

**白名单匹配逻辑**:
1. 使用 `DoubleArrayTrie.commonPrefixSearch()` 进行前缀匹配
2. 将匹配到的白名单值进行按位或运算
3. 与请求的 Hook 类型编码进行按位与运算，判断是否在白名单中

### 3.10 DoubleArrayTrie.java

**职责**: 实现双数组字典树（Double Array Trie）数据结构，用于高效的字符串前缀匹配。

**核心方法**:
- `build(List<String> key, int[] value)`: 构建字典树
- `commonPrefixSearch(String key)`: 前缀搜索，返回所有匹配的值

**应用场景**: HookWhiteModel 使用此数据结构实现 URL 白名单的快速前缀匹配。

---

## 四、Messaging 日志系统模块

### 4.1 模块总览

| 类名 | 职责 |
|------|------|
| `LogConfig` | 日志配置管理器，初始化 Log4j |
| `LogTool` | 日志工具类，提供统一的日志记录接口 |
| `ErrorType` | 错误类型枚举（20001-20016） |
| `ExceptionModel` | 异常信息模型 |
| `HttpClient` | HTTP 客户端工具类（告警推送） |
| `BurstFilter` | 日志限速过滤器（令牌桶算法） |
| `OpenraspDailyRollingFileAppender` | 基于日期滚动的文件 Appender |
| `SyslogTcpAppender` | Syslog TCP 远程日志 Appender |
| `SyslogTcpWriter` | Syslog TCP 写入器 |

### 4.2 LogConfig.java

**职责**: 初始化 Log4j 日志系统。

**四种日志文件**:
- `rasp.log`: RASP 运行日志
- `alarm.log`: 攻击告警日志
- `policy_alarm.log`: 策略违规告警日志
- `plugin.log`: 插件运行日志

**Syslog 管理**: 解析 `tcp://host:port` 格式的 URL，创建 Syslog TCP Appender 连接远程日志服务器。

### 4.3 LogTool.java

**职责**: 提供统一的日志记录接口，封装 Log4j Logger。

**两种日志级别**:
- `trace` 系列: 仅在 debug 模式下输出，用于调试信息
- `warn/error` 系列: 始终输出，用于生产环境错误记录

**日志流向**:
```
LogTool.warn/error()
  -> Log4j Logger (ExceptionModel 作为 message)
    -> FileAppender -> 日志文件 (rasp.log)
    -> HttpAppender -> 云控中心 (错误日志上传)
    -> SyslogTcpAppender -> 远程 Syslog 服务器
```

### 4.4 ErrorType.java

**错误编码体系**:

| 编码 | 类型 | 说明 |
|------|------|------|
| 20001 | FSWATCH_ERROR | 文件监控错误 |
| 20002 | RUNTIME_ERROR | 通用运行时错误 |
| 20004 | CONFIG_ERROR | 配置加载/解析错误 |
| 20005 | PLUGIN_ERROR | 插件执行错误 |
| 20006 | REQUEST_ERROR | HTTP 请求错误 |
| 20007 | HOOK_ERROR | Hook 点拦截错误 |
| 20008 | REGISTER_ERROR | 云控注册失败 |
| 20009 | HEARTBEAT_ERROR | 云控心跳发送失败 |
| 20010 | STATISTICSREPORT_ERROR | 云控统计上报失败 |
| 20011 | HTTPAPPENDER_ERROR | 云控日志上传失败 |
| 20012 | DETECT_SERVER_ERROR | 服务器探测错误 |
| 20013 | REFLECTION_ERROR | 反射调用失败 |
| 20014 | CPU_ERROR | CPU 使用率计算错误 |
| 20015 | DEPENDENCY_ERROR | 依赖信息查找失败 |
| 20016 | DEPENDENCY_REPORT_ERROR | 依赖信息上报失败 |

### 4.5 BurstFilter.java

**职责**: 使用令牌桶（Token Bucket）算法限制日志输出频率。

**工作原理**:
1. 初始化时创建容量为 `maxBurst` 的令牌桶
2. 每条日志消费一个令牌
3. 当令牌用尽时，后续日志被拒绝（返回 DENY）
4. 经过 `refillInterval` 秒后，令牌桶自动重置为满容量

**配置参数**:
- `maxBurst`: 令牌桶最大容量
- `refillInterval`: 令牌补充间隔（秒）
- `refillAmount`: 每次补充的令牌数

### 4.6 OpenraspDailyRollingFileAppender.java

**职责**: 在 DailyRollingFileAppender 基础上增加 MaxBackupIndex 配置。

**支持的滚动周期**:
- 分钟级 (TOP_OF_MINUTE)
- 小时级 (TOP_OF_HOUR)
- 半天级 (HALF_DAY)
- 天级 (TOP_OF_DAY)
- 周级 (TOP_OF_WEEK)
- 月级 (TOP_OF_MONTH)

**日志清理策略**: 在 rollover 时删除最近的超过时间范围的文件。

### 4.7 SyslogTcpAppender.java

**职责**: 通过 TCP 协议向远程 Syslog 服务器发送日志。

**支持的 Syslog Facility**:
- LOG_USER (默认)
- LOG_AUTH (安全/授权)
- LOG_DAEMON (系统守护进程)
- LOG_LOCAL0-LOG_LOCAL7 (本地使用)

**重连机制**: 连接断开后，通过 Connector 线程每 30 秒尝试重连。

---

## 五、Dependency 依赖检测模块

### 5.1 模块总览

| 类名 | 职责 |
|------|------|
| `Dependency` | 依赖信息模型 |
| `DependencyFinder` | 依赖信息收集器 |
| `DependencyReport` | 依赖信息上报任务 |

### 5.2 Dependency.java

**职责**: 保存从 JAR 文件中提取的项目依赖信息。

**字段**:
- `product`: 依赖名称（如 spring-core）
- `version`: 依赖版本号（如 5.3.0）
- `vendor`: 依赖厂商/组织（如 org.springframework）
- `path`: JAR 文件路径
- `source`: 信息来源（pom/manifest_implementation/manifest_specification/manifest_bundle）

**用途**: 云控中心根据已知漏洞库检查项目中是否存在有漏洞的依赖。

### 5.3 DependencyFinder.java

**职责**: 扫描所有已加载的 JAR 文件，提取依赖信息。

**信息提取优先级**:
1. `pom.properties`: Maven 项目标准元数据（优先级最高）
2. `MANIFEST.MF implementation-*`: Java 标准 JAR 清单文件
3. `MANIFEST.MF specification-*`: 规范信息
4. `MANIFEST.MF bundle-*`: OSGi 信息

**并发安全**: 使用 `ConcurrentSkipListSet` 存储 JAR 路径，最大缓存 10000 个 JAR 路径。

### 5.4 DependencyReport.java

**职责**: 定期收集项目中所有已加载的 JAR 依赖信息并上报到云控中心。

**上报策略（渐进式间隔）**:
- 前 3 次: 每 15 秒上报一次（快速收集初始依赖信息）
- 第 4-6 次: 每 120 秒上报一次（中期观察）
- 之后: 使用配置项 `cloud.dependency_check_interval` 的值

---

## 六、Exceptions 异常体系模块

### 6.1 模块总览

| 类名 | 职责 | 继承关系 |
|------|------|---------|
| `SecurityException` | Hook 点拦截异常 | RuntimeException |
| `AnnotationScannerException` | 注解扫描异常 | RuntimeException |
| `AttachRaspException` | Attach 模式启动异常 | RuntimeException |
| `ConfigLoadException` | 配置加载异常 | RuntimeException |

### 6.2 SecurityException.java

**职责**: 当 RASP 检测到恶意请求时，通过抛出此异常来阻断攻击操作。

**设计特点**:
1. 继承 RuntimeException，无需显式捕获
2. 重写 `getStackTrace()` 返回空数组，避免生成堆栈信息的性能开销（安全拦截是高频操作，堆栈生成代价较大）

**使用场景**:
```
HookHandler.doCheck() -> 检测到 SQL 注入 -> throw new SecurityException("SQL injection detected")
-> 应用服务器返回 403/500 错误页面
```

### 6.3 AnnotationScannerException.java

**职责**: 在扫描 Java 类中的特定注解时，如果发生异常则抛出此异常。

### 6.4 AttachRaspException.java

**职责**: 处理 RASP Agent 通过 Attach 机制动态加载到运行中的 JVM 时发生的异常。

**Attach 模式 vs Premain 模式**:
- **Premain**: JVM 启动时通过 `-javaagent` 参数加载，是标准方式
- **Attach**: JVM 运行时通过 Attach API 动态加载，用于已运行的应用

### 6.5 ConfigLoadException.java

**职责**: 在加载 RASP 配置文件（openrasp.yml）或云控下发配置时发生的错误。

**常见异常场景**:
- 配置文件格式错误（YAML 语法不合法）
- 配置项值类型不匹配
- 必要配置项缺失
- 配置文件读取权限不足

---

## 七、模块间依赖关系

```
Boot 模块
  └─> Detector 模块
        └─> Cloud 模块 (Register, CloudManager)
              ├─> Messaging 模块 (LogTool, ErrorType)
              └─> Dependency 模块 (DependencyReport)
                    └─> Cloud 模块 (CloudHttp)

Cloud 模块
  ├─> Messaging 模块 (日志记录)
  ├─> Config 模块 (配置读取)
  └─> Plugin 模块 (插件更新)

Messaging 模块
  ├─> Cloud 模块 (HttpAppender 日志上传)
  └─> Config 模块 (日志配置)
```

---

## 八、设计模式总结

| 设计模式 | 应用场景 |
|---------|---------|
| **模板方法模式** | ServerDetector (服务器探测)、CloudTimerTask (定时任务) |
| **单例模式** | ServerDetectorManager、CloudCacheModel |
| **适配器模式** | CloudHttp 实现 Request 接口 |
| **策略模式** | 不同的 ServerDetector 子类 |
| **观察者模式** | 配置变更通知 |
| **装饰器模式** | OpenraspDailyRollingFileAppender 扩展 FileAppender |
