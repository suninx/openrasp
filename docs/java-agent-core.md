# OpenRASP Java Agent 核心模块分析文档

## 目录

- [1. 模块总览](#1-模块总览)
- [2. 核心类分析](#2-核心类分析)
  - [2.1 HookHandler - Hook 处理器](#21-hookhandler---hook-处理器)
  - [2.2 EngineBoot - 引擎启动](#22-engineboot---引擎启动)
  - [2.3 config/ - 配置管理](#23-config---配置管理)
  - [2.4 transformer/ - 类转换器](#24-transformer---类转换器)
  - [2.5 request/ - 请求抽象](#25-request---请求抽象)
  - [2.6 response/ - 响应处理](#26-response---响应处理)
  - [2.7 tool/ - 工具类](#27-tool---工具类)
- [3. 设计模式分析](#3-设计模式分析)
- [4. 类依赖关系](#4-类依赖关系)
- [5. 关键流程](#5-关键流程)

---

## 1. 模块总览

OpenRASP（Runtime Application Self-Protection）是一个运行时应用自我保护系统。Java Agent 核心模块通过字节码插桩技术，在应用运行时拦截关键方法调用，执行安全检测逻辑。

### 核心架构

```
┌─────────────────────────────────────────────────────────────────┐
│                        Java Application                         │
├─────────────────────────────────────────────────────────────────┤
│                    OpenRASP Java Agent                           │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐  │
│  │ EngineBoot   │  │ HookHandler  │  │ CustomClassTransformer│  │
│  │ (引擎启动)   │  │ (Hook调度)   │  │ (字节码转换)          │  │
│  └──────────────┘  └──────────────┘  └──────────────────────┘  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐  │
│  │ Config       │  │ AbstractRequest│ │ HttpServletResponse  │  │
│  │ (配置管理)   │  │ (请求抽象)    │  │ (响应处理)           │  │
│  └──────────────┘  └──────────────┘  └──────────────────────┘  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                    tool/ (工具类)                         │  │
│  │  Reflection | JsonStringify | FileUtil | LRUCache | ...  │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

### 模块职责

| 模块 | 包路径 | 职责 |
|------|--------|------|
| HookHandler | `com.baidu.openrasp` | Hook 点调度中枢，管理请求生命周期和检测入口 |
| EngineBoot | `com.baidu.openrasp` | 引擎启动入口，初始化所有子系统 |
| config | `com.baidu.openrasp.config` | 配置管理，支持本地文件和云控配置 |
| transformer | `com.baidu.openrasp.transformer` | 字节码转换，通过 Javassist 修改目标类 |
| request | `com.baidu.openrasp.request` | 请求抽象，适配不同服务器的请求对象 |
| response | `com.baidu.openrasp.response` | 响应处理，实现请求阻断和错误响应 |
| tool | `com.baidu.openrasp.tool` | 通用工具类（反射、JSON、文件、缓存等） |

---

## 2. 核心类分析

### 2.1 HookHandler - Hook 处理器

**文件路径**: `com/baidu/openrasp/HookHandler.java`

**职责说明**:
- 作为所有 Hook 点的统一入口，接收来自字节码插桩后的方法调用
- 管理请求生命周期（请求进入、请求退出）
- 通过 ThreadLocal 维护线程级别的开关状态
- 调度插件检测器执行安全检测逻辑
- 根据检测结果决定是否阻断请求

**核心字段**:

| 字段 | 类型 | 说明 |
|------|------|------|
| `enableHook` | `AtomicBoolean` | 全局 Hook 总开关 |
| `enableCurrThreadHook` | `ThreadLocal<Boolean>` | 当前线程 Hook 开关 |
| `requestCache` | `ThreadLocal<AbstractRequest>` | 请求对象缓存 |
| `responseCache` | `ThreadLocal<HttpServletResponse>` | 响应对象缓存 |
| `enableXssHook` | `ThreadLocal<Boolean>` | XSS 检测开关 |
| `requestSum` | `AtomicLong` | 全局请求计数器 |

**关键方法**:

```java
// HTTP 请求进入 Hook 点
public static void checkRequest(Object servlet, Object request, Object response)

// Dubbo 请求进入 Hook 点
public static void checkDubboRequest(Object request)

// 请求退出清理
public static void onServiceExit()

// 请求线程检测入口
public static void doCheck(CheckParameter.Type type, Map params)

// 屏蔽 Hook（防止递归检测）
public static void preShieldHook()
public static void postShieldHook()
```

**线程安全设计**:
- 全局开关使用 `AtomicBoolean` 保证原子性
- 线程级开关使用 `ThreadLocal` 隔离线程状态
- 请求/响应缓存使用 `ThreadLocal` 保证线程隔离

**Shield（屏蔽）机制**:
当 RASP 内部需要执行可能触发 Hook 的操作时，临时关闭当前线程的 Hook 检测，避免 RASP 自身操作被误判为攻击。

---

### 2.2 EngineBoot - 引擎启动

**文件路径**: `com/baidu/openrasp/EngineBoot.java`

**职责说明**:
- 实现 `Module` 接口，作为 Java Agent 的启动入口
- 按顺序初始化各个子系统
- 管理引擎的生命周期（启动/释放）

**启动流程**:

```
start()
  ├── 加载 V8 原生库（JavaScript 执行引擎）
  ├── 加载配置文件（openrasp.yml）
  ├── 缓存 RASP 构建信息
  ├── 初始化 JavaScript 插件系统
  ├── 初始化检测器管理器（CheckerManager）
  ├── 注册字节码转换器（CustomClassTransformer）
  ├── 配置崩溃上报（CrashReporter）
  └── 清理临时目录
```

**释放流程**:

```
release()
  ├── 停止云控管理器
  ├── 释放 CPU 监控
  ├── 移除字节码转换器
  ├── 销毁 V8 引擎
  └── 释放检测器资源
```

---

### 2.3 config/ - 配置管理

#### 2.3.1 Config.java

**职责说明**:
- 解析 `conf/openrasp.yml` 配置文件
- 提供所有配置项的访问接口
- 支持配置文件的热更新（通过文件监控）
- 支持云控配置的动态下发
- 维护全局 LRU 缓存实例

**设计模式**: 单例模式 + 观察者模式

**配置来源优先级**:
1. 云控下发配置（cloud.enable=true 时）
2. 本地配置文件（openrasp.yml）
3. 默认值（ConfigItem 中定义）

**核心配置项分类**:

| 分类 | 配置项 | 说明 |
|------|--------|------|
| 插件配置 | `plugin.timeout.millis` | 插件执行超时时间 |
| 插件配置 | `plugin.maxstack` | 调用栈最大深度 |
| 拦截配置 | `block.status_code` | 拦截响应状态码 |
| 拦截配置 | `block.redirect_url` | 拦截重定向 URL |
| 云控配置 | `cloud.enable` | 云控开关 |
| 云控配置 | `cloud.backend_url` | 云控服务器地址 |
| 日志配置 | `syslog.enable` | Syslog 开关 |
| 检测配置 | `algorithm.config` | 算法检测配置 |

**热更新机制**:
- 通过 `FileScanMonitor` 监控配置文件目录
- 文件变化时触发 `reloadConfig()` 方法
- 重新解析配置并更新全局状态

---

#### 2.3.2 ConfigItem.java

**职责说明**:
- 定义所有可配置项的枚举常量
- 每个枚举值关联一个 `ConfigSetter` 实例
- 通过 `isProperties` 标记区分本地配置项和云控配置项

**设计模式**: 策略模式（Strategy Pattern）

每个 ConfigItem 枚举值通过 ConfigSetter 实现不同的配置校验和设置逻辑，避免了大量的 if-else 分支判断。

**枚举结构**:

```java
public enum ConfigItem {
    PLUGIN_TIMEOUT_MILLIS(new ConfigSetter<String>("plugin.timeout.millis") {
        @Override
        public synchronized void setValue(String timeout) {
            // 校验和设置逻辑
        }
        @Override
        public String getDefaultValue() {
            return "100";
        }
    }),
    // ... 其他配置项
}
```

---

#### 2.3.3 ConfigSetter.java

**职责说明**:
- 定义配置项的设置接口（setValue）
- 提供默认值设置逻辑（setDefaultValue）
- 每个配置项通过匿名内部类实现具体的校验和设置逻辑

**设计模式**: 模板方法模式（Template Method Pattern）

```java
public abstract class ConfigSetter<T> {
    String itemName;           // 配置项名称
    abstract void setValue(T value);  // 设置值（子类实现）
    abstract T getDefaultValue();     // 获取默认值（子类实现）
    
    boolean setDefaultValue() {       // 模板方法
        setValue(getDefaultValue());
    }
}
```

---

#### 2.3.4 AlgorithmConfigUtil.java

**职责说明**:
- 解析 `algorithm.config` 配置中的 SQL 异常错误码
- 解析 `algorithm.config` 配置中的日志敏感信息正则表达式
- 将解析结果设置到 Config 全局配置中

**配置格式**:

```yaml
algorithm.config:
  sql_exception:
    mysql:
      error_code: ["1064", "1105"]
      error_state: ["42000"]
  log_regex:
    regex:
      - name: "credit_card"
        value: "\\d{16}"
```

---

#### 2.3.5 CustomResponseHtml.java

**职责说明**:
- 管理需要注入到 HTML 页面中的 JavaScript 脚本内容
- 监控 `assets/inject.html` 文件变化，支持热更新
- 提供单例访问接口

**使用场景**:
当配置了 `inject.urlprefix` 后，匹配的 HTML 响应会自动注入 `assets/inject.html` 中的 JavaScript 代码，用于客户端安全检测。

---

### 2.4 transformer/ - 类转换器

#### CustomClassTransformer.java

**职责说明**:
- 实现 `ClassFileTransformer` 接口，拦截类加载过程
- 通过 Javassist 库修改目标类的字节码
- 管理所有 `AbstractClassHook` 实例的注册和生命周期
- 支持对已加载类的重新转换（retransform）
- 检测服务器类型（Tomcat/JBoss/Jetty 等）

**设计模式**: 观察者模式 + 责任链模式

**Hook 注册流程**:

```
构造函数
  ├── inst.addTransformer(this, true)  // 注册为 ClassFileTransformer
  └── addAnnotationHook()              // 扫描并注册 Hook
        └── AnnotationScanner.getClassWithAnnotation("com.baidu.openrasp.hook", HookAnnotation.class)
```

**字节码转换流程**:

```
transform(loader, className, ...)
  ├── 记录 JAR 依赖路径
  ├── 缓存 JSP ClassLoader
  ├── 遍历所有注册的 Hook
  │     └── hook.isClassMatched(className)
  │           └── hook.transformClass(ctClass)  // Javassist 修改字节码
  ├── 更新必要 Hook 完成状态
  └── 检测服务器类型
```

**必要 Hook 机制**:
- `necessaryHookType`: HTTP 必要 Hook 集合（如 Servlet Request Hook）
- `dubboNecessaryHookType`: Dubbo 必要 Hook 集合
- 只有所有必要 Hook 都完成注册后，才允许执行检测（`isNecessaryHookComplete = true`）

**JSP ClassLoader 缓存**:
缓存 JSP 页面的 ClassLoader，用于后续对 JSP 编译后的类进行 Hook。

---

### 2.5 request/ - 请求抽象

#### 2.5.1 AbstractRequest.java

**职责说明**:
- 为不同服务器的请求对象提供统一抽象
- 定义请求信息的访问接口（URL、参数、Header 等）
- 管理请求体的读取和缓存
- 提供请求 ID 生成和管理

**设计模式**: 适配器模式（Adapter Pattern）

**实现类层次结构**:

```
AbstractRequest (抽象基类)
  ├── HttpServletRequest    (适配 javax.servlet.http.HttpServletRequest)
  ├── CoyoteRequest         (适配 org.apache.coyote.Request)
  ├── DubboRequest          (适配 Apache Dubbo RPC 请求)
  └── EmptyRequest          (空请求实现)
```

**核心字段**:

| 字段 | 类型 | 说明 |
|------|------|------|
| `request` | `Object` | 原始请求对象 |
| `requestId` | `String` | 请求唯一标识（UUID） |
| `canGetParameter` | `boolean` | 是否可以获取参数 |
| `bodyOutputStream` | `ByteArrayOutputStream` | 请求体字节流 |
| `formItemCache` | `HashMap<String, String[]>` | 表单项缓存 |
| `fileParamCache` | `LinkedList<RequestFileItem>` | 文件上传缓存 |

---

#### 2.5.2 HttpServletRequest.java

**职责说明**:
- 适配 `javax.servlet.http.HttpServletRequest` 接口
- 通过反射调用原始请求对象的方法
- 处理 WebLogic 等特殊服务器的兼容性问题
- 合并普通参数和 multipart 表单参数

**反射调用设计**:
由于 OpenRASP 运行在 Java Agent 中，无法直接引用 Servlet API 类，所有方法调用都通过 `Reflection` 工具类以反射方式执行。

---

#### 2.5.3 CoyoteRequest.java

**职责说明**:
- 适配 `org.apache.coyote.Request`（Tomcat 内部请求对象）
- 处理 `MessageBytes` 类型的转换
- 用于在 Servlet 处理之前的早期 Hook 点获取请求信息

---

#### 2.5.4 DubboRequest.java

**职责说明**:
- 适配 Apache Dubbo 框架的 RPC 请求
- 大多数 HTTP 相关方法返回 null
- 协议标识为 "dubbo"

---

#### 2.5.5 EmptyRequest.java

**职责说明**:
- 用于非请求线程中的安全检测
- 所有请求相关方法返回 null
- 仅提供基本的服务器上下文信息

---

#### 2.5.6 RequestFileItem.java

**职责说明**:
- 封装 multipart/form-data 请求中的文件上传信息
- 存储表单项名称（name）和文件名（filename）

---

### 2.6 response/ - 响应处理

#### HttpServletResponse.java

**职责说明**:
- 封装 `javax.servlet.http.HttpServletResponse` 对象
- 提供响应头操作接口
- 实现请求阻断时的错误响应发送逻辑
- 根据 Content-Type 选择合适的阻断响应格式

**阻断响应策略**:

| 请求类型 | 响应格式 | Content-Type |
|----------|----------|--------------|
| JSON 请求 | JSON 错误信息 | `application/json` |
| XML 请求 | XML 错误信息 | `application/xml` |
| HTML 请求 | HTML 错误信息或重定向 | `text/html` |
| XSS 检测 | 替换响应体 | 保持原类型 |

**sendError 方法流程**:

```
sendError(parameter)
  ├── 获取 Content-Type
  ├── 选择响应格式（JSON/XML/HTML）
  ├── 替换 %request_id% 占位符
  ├── 如果是 XSS 检测
  │     └── 调用服务器特定的响应体替换逻辑
  └── 如果是其他检测
        ├── resetBuffer()  // 重置响应缓冲区
        ├── setStatus()    // 设置状态码
        ├── setHeader()    // 设置 Location（3xx 时）
        └── sendContent()  // 发送错误内容
```

---

### 2.7 tool/ - 工具类

#### 2.7.1 Reflection.java

**职责说明**:
- 提供便捷的方法反射调用接口
- 支持实例方法、静态方法的反射调用
- 支持私有字段的反射访问
- 自动处理方法的可访问性设置

**核心方法**:

```java
// 调用实例方法
Object invokeMethod(Object object, String methodName, Class[] paramTypes, Object... parameters)

// 调用方法并返回 String
String invokeStringMethod(Object object, String methodName, Class[] paramTypes, Object... parameters)

// 获取私有字段
Object getField(Object object, String fieldName)

// 获取父类私有字段
Object getSuperField(Object paramClass, String fieldName)

// 调用静态方法
Object invokeStaticMethod(String className, String methodName, Class[] paramTypes, Object... parameters)
```

---

#### 2.7.2 JsonStringify.java

**职责说明**:
- 处理字符串中的 JSON 特殊字符转义
- 提供 JsonObject 元素的安全访问方法

**转义规则**:

| 字符 | 转义结果 |
|------|----------|
| `"` | `\"` |
| `\` | `\\` |
| `/` | `\/` |
| 换行符 | `\n` |
| 回车符 | `\r` |
| 制表符 | `\t` |

---

#### 2.7.3 FileUtil.java

**职责说明**:
- 提供文件读取功能
- 获取文件真实路径（处理符号链接、Windows ADS 绕过）
- 获取 RASP 安装根目录
- 提供流复制功能

**安全考虑**:
`getRealPath` 方法处理了 Windows NTFS Alternate Data Streams (ADS) 的绕过问题，通过截取 `::$` 前的路径获取真实文件位置。

---

#### 2.7.4 LRUCache.java

**职责说明**:
- 基于 `LinkedHashMap` 实现 LRU 淘汰策略
- 使用 `ReentrantLock` 保证线程安全
- 主要用于 SQL 检测结果缓存

**设计模式**: 装饰器模式

在 `LinkedHashMap` 基础上添加线程安全和容量限制功能。

---

#### 2.7.5 Sampler.java

**职责说明**:
- 实现基于时间窗口的请求采样
- 限制每个时间窗口内的最大采样数量（burst）
- 用于控制日志上报频率

**设计模式**: 令牌桶算法

**工作原理**:
1. 每个时间窗口（interval 秒）重置计数器
2. 在窗口内，每次 `check()` 调用计数器加 1
3. 当计数器超过 burst 阈值时，返回 false（不采样）
4. 当时间窗口过期时，重置计数器

---

#### 2.7.6 FilterConstructor.java

**职责说明**:
- 继承 SnakeYAML 的 Constructor 类
- 限制 YAML 反序列化时可实例化的类（白名单机制）
- 防止 YAML 反序列化漏洞攻击

**安全考虑**:
SnakeYAML 默认支持任意类的反序列化，可能导致远程代码执行。此类通过白名单机制，只允许 `java.util.Map` 类的反序列化。

---

#### 2.7.7 TimeUtils.java

**职责说明**:
- 提供 ISO 8601 格式的时间字符串生成
- 用于日志时间戳和云控通信

**ISO 8601 格式**: `yyyy-MM-dd'T'HH:mm:ss'Z'`（UTC 时区）

---

## 3. 设计模式分析

### 3.1 单例模式（Singleton Pattern）

**应用**: `Config` 类

```java
public class Config {
    static Config instance = new Config();
    public static Config getConfig() {
        return instance;
    }
}
```

**目的**: 保证全局配置的唯一性，避免配置不一致。

---

### 3.2 适配器模式（Adapter Pattern）

**应用**: `AbstractRequest` 及其实现类

```
AbstractRequest (目标接口)
  ├── HttpServletRequest    (适配 Servlet API)
  ├── CoyoteRequest         (适配 Tomcat Coyote)
  ├── DubboRequest          (适配 Dubbo RPC)
  └── EmptyRequest          (空实现)
```

**目的**: 将不同服务器的请求对象适配为统一接口，使插件检测逻辑无需关心底层服务器差异。

---

### 3.3 策略模式（Strategy Pattern）

**应用**: `ConfigItem` + `ConfigSetter`

每个配置项通过 `ConfigSetter` 匿名内部类实现不同的校验和设置逻辑。

**目的**: 避免大量的 if-else 分支判断，提高代码可维护性。

---

### 3.4 模板方法模式（Template Method Pattern）

**应用**: `ConfigSetter.setDefaultValue()`

```java
boolean setDefaultValue() {  // 模板方法
    try {
        setValue(getDefaultValue());  // 调用子类实现
    } catch (Throwable t) {
        // 异常处理
    }
}
```

---

### 3.5 观察者模式（Observer Pattern）

**应用**: `Config` + `FileScanListener`

配置类实现文件扫描监听器接口，当配置文件变化时自动重新加载。

**应用**: `CustomClassTransformer` + `ClassFileTransformer`

字节码转换器作为类加载事件的观察者，拦截并修改目标类。

---

### 3.6 责任链模式（Chain of Responsibility）

**应用**: `CustomClassTransformer.hooks`

多个 Hook 按顺序尝试匹配和转换目标类，每个 Hook 只处理自己关心的类。

---

### 3.7 门面模式（Facade Pattern）

**应用**: `HookHandler`

将复杂的检测流程封装为简单的静态方法调用，降低 Hook 点与检测引擎的耦合度。

---

## 4. 类依赖关系

### 4.1 核心依赖图

```
EngineBoot
  ├── Config (配置)
  ├── CustomClassTransformer (字节码转换)
  │     ├── AbstractClassHook (Hook 基类)
  │     └── ServerDetectorManager (服务器检测)
  ├── CheckerManager (检测器管理)
  └── JS (V8 引擎)

HookHandler
  ├── Config (配置)
  ├── CheckerManager (检测器管理)
  ├── AbstractRequest / HttpServletRequest / DubboRequest (请求)
  ├── HttpServletResponse (响应)
  └── CustomClassTransformer (状态检查)

Config
  ├── ConfigItem (配置项枚举)
  │     └── ConfigSetter (配置设置器)
  ├── AlgorithmConfigUtil (算法配置)
  ├── CustomResponseHtml (自定义 HTML)
  ├── FileScanMonitor (文件监控)
  └── LRUCache (缓存)

HttpServletRequest
  ├── AbstractRequest (基类)
  ├── Reflection (反射工具)
  └── Config (配置)

HttpServletResponse
  ├── Reflection (反射工具)
  ├── Config (配置)
  └── HookHandler (请求缓存)
```

### 4.2 数据流

```
请求进入
  │
  ▼
HookHandler.checkRequest()
  │
  ├── 创建 HttpServletRequest
  ├── 创建 HttpServletResponse
  ├── 缓存到 ThreadLocal
  │
  ▼
HookHandler.doCheck()
  │
  ├── 检查全局开关
  ├── 检查线程开关
  ├── 检查 CPU 使用率
  ├── 检查 URL 白名单
  │
  ▼
CheckerManager.check()
  │
  ├── JavaScript 插件检测
  └── 本地算法检测
      │
      ▼
  检测结果
      │
      ├── 安全 -> 继续执行
      └── 危险 -> handleBlock()
                    │
                    ├── HttpServletResponse.sendError()
                    └── throw SecurityException
```

---

## 5. 关键流程

### 5.1 引擎启动流程

```
Java Agent premain()
  │
  ▼
ModuleLoader.load()
  │
  ▼
EngineBoot.start()
  │
  ├── 1. Loader.load()           // 加载 V8 原生库
  ├── 2. loadConfig()            // 加载配置文件
  ├── 3. Agent.readVersion()     // 读取版本信息
  ├── 4. JS.Initialize()         // 初始化 JS 引擎
  ├── 5. CheckerManager.init()   // 初始化检测器
  ├── 6. initTransformer()       // 注册字节码转换器
  │       └── new CustomClassTransformer(inst)
  │             └── addAnnotationHook()  // 扫描并注册 Hook
  ├── 7. CrashReporter.install() // 配置崩溃上报
  └── 8. deleteTmpDir()          // 清理临时目录
```

### 5.2 请求处理流程

```
HTTP 请求到达
  │
  ▼
[Servlet.service() / Filter.doFilter()] ← 字节码插桩点
  │
  ▼
HookHandler.checkRequest()
  │
  ├── enableCurrThreadHook.set(true)
  ├── 创建 HttpServletRequest
  ├── 创建 HttpServletResponse
  ├── 设置自定义响应头
  ├── 缓存到 ThreadLocal
  │
  ▼
HookHandler.doCheck(REQUEST, {})
  │
  ▼
CheckerManager.check()
  │
  ▼
[业务代码执行]
  │
  ├── [SQL 执行] ← 字节码插桩点
  │     └── HookHandler.doCheck(SQL, {query, ...})
  │
  ├── [命令执行] ← 字节码插桩点
  │     └── HookHandler.doCheck(COMMAND, {cmd, ...})
  │
  └── [文件操作] ← 字节码插桩点
        └── HookHandler.doCheck(FILE, {path, ...})
  │
  ▼
HookHandler.onServiceExit()
  │
  ├── enableCurrThreadHook.set(false)
  └── requestCache.set(null)
```

### 5.3 字节码插桩流程

```
类加载事件
  │
  ▼
CustomClassTransformer.transform()
  │
  ├── 遍历 hooks 集合
  │     └── hook.isClassMatched(className)
  │           └── 匹配成功
  │                 ├── ClassPool.makeClass()  // 创建 CtClass
  │                 └── hook.transformClass()  // 修改字节码
  │                       └── 在目标方法前后插入 Hook 代码
  │
  ├── 检测服务器类型
  └── 返回修改后的字节码
```

---

## 附录：文件清单

| 文件 | 路径 | 说明 |
|------|------|------|
| HookHandler.java | `com/baidu/openrasp/` | Hook 处理器 |
| EngineBoot.java | `com/baidu/openrasp/` | 引擎启动 |
| Config.java | `com/baidu/openrasp/config/` | 配置管理 |
| ConfigItem.java | `com/baidu/openrasp/config/` | 配置项枚举 |
| ConfigSetter.java | `com/baidu/openrasp/config/` | 配置设置器 |
| AlgorithmConfigUtil.java | `com/baidu/openrasp/config/` | 算法配置工具 |
| CustomResponseHtml.java | `com/baidu/openrasp/config/` | 自定义响应 HTML |
| CustomClassTransformer.java | `com/baidu/openrasp/transformer/` | 类转换器 |
| AbstractRequest.java | `com/baidu/openrasp/request/` | 请求抽象基类 |
| HttpServletRequest.java | `com/baidu/openrasp/request/` | Servlet 请求适配器 |
| CoyoteRequest.java | `com/baidu/openrasp/request/` | Tomcat Coyote 请求适配器 |
| DubboRequest.java | `com/baidu/openrasp/request/` | Dubbo 请求适配器 |
| EmptyRequest.java | `com/baidu/openrasp/request/` | 空请求实现 |
| RequestFileItem.java | `com/baidu/openrasp/request/` | 文件上传项 |
| HttpServletResponse.java | `com/baidu/openrasp/response/` | 响应处理 |
| Reflection.java | `com/baidu/openrasp/tool/` | 反射工具 |
| JsonStringify.java | `com/baidu/openrasp/tool/` | JSON 工具 |
| FileUtil.java | `com/baidu/openrasp/tool/` | 文件工具 |
| LRUCache.java | `com/baidu/openrasp/tool/` | LRU 缓存 |
| Sampler.java | `com/baidu/openrasp/tool/` | 请求采样器 |
| FilterConstructor.java | `com/baidu/openrasp/tool/` | 安全 YAML 构造器 |
| TimeUtils.java | `com/baidu/openrasp/tool/` | 时间工具 |
