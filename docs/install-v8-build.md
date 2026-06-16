# OpenRASP 安装工具、V8引擎与构建系统 代码分析文档

## 目录

1. [安装工具架构](#1-安装工具架构)
2. [各服务器安装流程](#2-各服务器安装流程)
3. [PHP 安装分析](#3-php-安装分析)
4. [V8 引擎集成机制](#4-v8-引擎集成机制)
5. [构建流程说明](#5-构建流程说明)
6. [Docker 部署说明](#6-docker-部署说明)
7. [SIEM 集成说明](#7-siem-集成说明)

---

## 1. 安装工具架构

### 1.1 整体设计模式

安装工具采用 **工厂模式 + 模板方法模式** 的经典组合设计:

```
App (入口/命令行解析)
  |
  +-- InstallerFactory (抽象工厂)
  |     +-- LinuxInstallerFactory (Linux工厂)
  |     +-- WindowsInstallerFactory (Windows工厂)
  |
  +-- Installer (安装接口)
  |     +-- BaseStandardInstaller (模板基类)
  |           +-- GenericInstaller (通用安装器,不修改启动脚本)
  |           +-- linux.TomcatInstaller
  |           +-- linux.Jboss4Installer
  |           +-- linux.JbossEAPInstaller
  |           +-- linux.WeblogicInstaller
  |           +-- windows.TomcatInstaller
  |           +-- windows.Jboss4Installer
  |           +-- windows.JbossEAPInstaller
  |           +-- windows.WeblogicInstaller
  |           +-- windows.ResinInstaller
  |
  +-- UninstallerFactory (卸载抽象工厂)
  |     +-- LinuxUninstallerFactory
  |     +-- WindowsUninstallerFactory
  |
  +-- Uninstaller (卸载接口)
        +-- BaseStandardUninstaller (模板基类)
              +-- 各服务器对应的Uninstaller实现
```

### 1.2 核心入口 -- App.java

**文件路径**: `rasp-install/java/src/main/java/com/baidu/rasp/App.java`

App.java 是整个安装工具的主入口类,负责:

- **命令行参数解析**: 使用 Apache Commons CLI 库解析 `-install`, `-uninstall`, `-appid`, `-appsecret`,
  `-backendurl`, `-raspid`, `-heartbeat`, `-keepconf`, `-pid`, `-nodetect`, `-nodep`, `-prepend`, `-debuglevel` 等参数
- **平台判断**: 通过 `System.getProperty("os.name")` 判断操作系统,创建对应的 InstallerFactory
- **参数校验**: 对 appId (40位小写字母数字), appSecret (43-45位), raspId (16-512位字母数字),
  backendurl (合法URL), heartbeat (10-1800) 等参数进行正则校验
- **安装/卸载分发**: 根据 `-install` 或 `-uninstall` 参数调用对应的安装/卸载流程
- **支持的服务器类型常量**: Tomcat, JBoss 4-6, Resin, Weblogic, JbossEAP, Wildfly

关键静态变量:
```java
public static boolean isAttach = false;   // 是否使用attach模式(热加载)
public static boolean keepConfig = false; // 是否保留已有配置
public static boolean noDetect = false;   // 是否跳过服务器类型检测
public static boolean isPrepend = false;  // 是否将javaagent追加到末尾
```

### 1.3 热加载机制 -- Attacher.java

**文件路径**: `rasp-install/java/src/main/java/com/baidu/rasp/Attacher.java`

Attacher 使用 JDK 的 `com.sun.tools.attach.VirtualMachine` API 实现运行时热加载:
- 通过 PID 连接到目标 JVM 进程
- 调用 `VirtualMachine.loadAgent()` 加载 `rasp.jar` 到目标进程
- 支持 `install` (加载agent) 和 `unload` (卸载agent) 两种模式
- 适用于 SpringBoot 等无法修改启动脚本的场景

### 1.4 工具类

**Util.java**: 提供 `getJavaPath()` 方法,返回当前 JVM 的 java 可执行文件路径。

**RaspError.java**: 自定义异常类,定义了错误码体系:
| 错误码 | 含义 |
|--------|------|
| E10001 | 启动脚本中未找到插入标记 |
| E10002 | 文件或目录不存在 |
| E10003 | 启动脚本未找到 |
| E10004 | 无法确定应用服务器类型 |
| E10005 | 命令行参数错误 |
| E10006 | 附加 JavaAgent 失败 |
| E10007 | 不支持的应用服务器类型 |

### 1.5 服务器类型自动检测 -- InstallerFactory.java

**文件路径**: `rasp-install/java/src/main/java/com/baidu/rasp/install/InstallerFactory.java`

`detectServerName()` 方法通过检测特定文件来识别服务器类型:

| 服务器 | 检测文件 |
|--------|----------|
| Tomcat | `bin/catalina.sh`, `bin/catalina.bat`, `conf/catalina.properties`, `conf/catalina.policy` |
| JBoss 4-6 | `bin/probe.sh`, `bin/probe.bat`, `bin/twiddle.sh`, `bin/twiddle.bat` |
| Resin | `bin/httpd.sh`, `bin/resin.sh` |
| Weblogic | `bin/startWebLogic.sh`, `bin/startWebLogic.bat` |
| JbossEAP/Wildfly | `bin/standalone.sh`, `bin/standalone.bat` (通过 `isWildfly()` 进一步区分) |

Wildfly 与 JbossEAP 的区分方法:
1. 检查 `bin/init.d/` 目录下是否存在包含 "wildfly" 的文件
2. 若不存在,检查 `README.txt` 内容是否包含 "wildfly"

当使用 `-nodetect` 参数时,不检测服务器类型,直接使用 `GenericInstaller`,该安装器不会修改启动脚本,
仅复制 rasp 文件和生成配置文件。

### 1.6 模板基类 -- BaseStandardInstaller.java

**文件路径**: `rasp-install/java/src/main/java/com/baidu/rasp/install/BaseStandardInstaller.java`

这是安装器的核心抽象基类,定义了标准安装流程的模板方法 `install()`:

```
install() 流程:
  1. 获取当前 jar 包路径,定位 rasp 目录
  2. 创建安装目录 (serverRoot/rasp)
  3. 复制 rasp 文件到安装目录 (旧 jar 文件会带 UUID 后缀备份)
  4. 设置目录权限 (Linux: chmod -R a+w; Windows: cacls everyone:F)
  5. 如果启用云控,删除官方插件 (official.js)
  6. 生成 openrasp.yml 配置文件
  7. 如果需要修改脚本 (needModifyScript=true):
     a. 读取启动脚本
     b. 调用子类的 modifyStartScript() 修改脚本内容
     c. 写回脚本
     d. 如果指定了 -pid,执行热加载
```

三个抽象方法需要子类实现:
- `getInstallPath(serverRoot)`: 返回安装路径
- `getScript(installPath)`: 返回要修改的启动脚本路径
- `modifyStartScript(content)`: 修改启动脚本内容,注入 javaagent 参数

配置生成逻辑:
- 使用 SnakeYAML 库生成 YAML 格式配置
- 支持追加云控配置 (`cloud.enable`, `cloud.backend_url`, `cloud.app_id`, `cloud.app_secret`)
- 支持设置 `debug.level`, `rasp.id`, `heartbeat_interval`, `dependency_check.enable`
- 如果不是首次安装且未指定 `-keepconf`,会备份旧配置为 `openrasp.yml.bak`

---

## 2. 各服务器安装流程

### 2.1 Tomcat 安装

#### Linux TomcatInstaller

**文件路径**: `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/TomcatInstaller.java`

**安装路径**: `$CATALINA_HOME/rasp`

**启动脚本**: `$CATALINA_HOME/bin/catalina.sh` (也支持 yum 安装的 `.conf` 文件)

**脚本修改逻辑**:
- 插入点: `[ "$1" = "start" ]` 或 `[ "$1" = "run" ]` 行之后
- 注入的配置用 `### BEGIN OPENRASP ###` / `### END OPENRASP ###` 标记包裹
- JDK 9+ 会额外注入 `JDK_JAVA_OPTIONS` 以解决模块系统兼容性问题:
  `--add-opens=java.base/jdk.internal.loader=ALL-UNNAMED`
- 支持 `-prepend` 模式,将 javaagent 追加到 JAVA_OPTS 末尾而非开头
- 支持 RASP_DISABLE 环境变量禁用 agent

#### Windows TomcatInstaller

**文件路径**: `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/TomcatInstaller.java`

**启动脚本**: `$CATALINA_HOME\bin\catalina.bat`

**脚本修改逻辑**:
- 插入点: `:setArgs` 标签之后
- 使用 `rem BEGIN OPENRASP` / `rem END OPENRASP` 标记 (batch 注释语法)
- Windows 路径使用反斜杠 `\`

### 2.2 JBoss 4-6 安装

#### Linux Jboss4Installer

**文件路径**: `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/Jboss4Installer.java`

**安装路径**: `$JBOSS_HOME/rasp`

**启动脚本**: `$JBOSS_HOME/bin/run.sh`

**脚本修改逻辑**:
- 插入点: `JAVA_OPTS=` 行之后
- 使用正则 `OPENRASP_REGEX` 匹配并删除已有配置,避免重复注入
- 注入: `JAVA_OPTS="-javaagent:${JBOSS_HOME}/rasp/rasp.jar ${JAVA_OPTS}"`

#### Windows Jboss4Installer

**启动脚本**: `$JBOSS_HOME\bin\run.bat`

**脚本修改逻辑**:
- 插入点: `rem Setup JBoss specific properties` 行之后
- 使用 `set JAVA_OPTS=-javaagent:%JBOSS_HOME%\rasp\rasp.jar %JAVA_OPTS%`

### 2.3 JBoss EAP / Wildfly 安装

#### Linux JbossEAPInstaller

**文件路径**: `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/JbossEAPInstaller.java`

**安装路径**: `$JBOSS_HOME/rasp`

**启动脚本**: `$JBOSS_HOME/bin/standalone.sh`

**脚本修改逻辑**:
- 插入点: `#Display our environment` 注释行之前
- Wildfly 和 JbossEAP 使用相同的安装器,共享 `standalone.sh` 脚本

#### Windows JbossEAPInstaller

**启动脚本**: `$JBOSS_HOME\bin\standalone.bat`

**脚本修改逻辑**:
- 插入点: `rem Setup JBoss specific properties` 行之后

### 2.4 Weblogic 安装

#### Linux WeblogicInstaller

**文件路径**: `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/WeblogicInstaller.java`

**安装路径**: `$DOMAIN_HOME/rasp`

**启动脚本**: `$DOMAIN_HOME/bin/startWebLogic.sh`

**脚本修改逻辑**:
- 插入点: `JAVA_OPTIONS="${SAVE_JAVA_OPTIONS}` 行之后
- Weblogic 使用 `JAVA_OPTIONS` 而非 `JAVA_OPTS` 变量
- 使用正则匹配删除已有配置

#### Windows WeblogicInstaller

**启动脚本**: `$DOMAIN_HOME\bin\startWebLogic.cmd`

**脚本修改逻辑**:
- 插入点: `set JAVA_OPTIONS=%SAVE_JAVA_OPTIONS%` 行之后

### 2.5 Resin 安装 (跨平台)

**文件路径**: `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/ResinInstaller.java`

Resin 安装器是跨平台的,Linux 和 Windows 都使用同一个实现。

**安装路径**: `$RESIN_HOME/rasp`

**配置文件** (非启动脚本):
- Resin 3: `$RESIN_HOME/conf/resin.conf`
- Resin 4+: `$RESIN_HOME/conf/cluster-default.xml`

**配置修改逻辑**:
- 插入点: `<server-default>` 标签之后
- 注入 XML 格式的 JVM 参数:
  ```xml
  <!-- BEGIN OPENRASP - DO NOT MODIFY -->
  <jvm-arg>-javaagent:/path/to/rasp/rasp.jar</jvm-arg>
  <!-- END OPENRASP -->
  ```
- 通过执行 `java -classpath ./resin.jar com.caucho.Version` 获取 Resin 版本号

### 2.6 卸载流程

卸载类与安装类一一对应,继承自 `BaseStandardUninstaller`,核心流程:

```
uninstall() 流程:
  1. 设置 rasp 目录权限
  2. 如果指定了 -pid,执行热卸载 (Attacher)
  3. 读取启动脚本
  4. 删除 OPENRASP BEGIN/END 标记之间的内容
  5. 写回脚本
  6. 递归删除 rasp 目录及其所有内容
```

`getUninstallContent()` 方法通用逻辑:扫描脚本内容,删除 `BEGIN OPENRASP` 到 `END OPENRASP` 之间的所有行。

---

## 3. PHP 安装分析

### 3.1 架构概述

PHP 安装工具由三个文件组成:

| 文件 | 职责 |
|------|------|
| `util.php` | 工具函数库,OS检测,文件操作,日志输出 |
| `install.php` | 安装主脚本 |
| `uninstall.php` | 卸载主脚本 |

### 3.2 工具函数库 -- util.php

**文件路径**: `rasp-install/php/util.php`

**核心功能**:

- **OS检测**: `get_OS()` 通过 `PHP_OS` 判断当前操作系统 (win32/linux/mac)
- **Linux发行版检测**: `get_linux_release_name()` 通过 `/etc/debian_version` 和 `/etc/redhat-release` 区分 Ubuntu 和 CentOS
- **INI路径获取**: `get_ini_scanned_path()` 获取 PHP 扫描附加 ini 文件的目录
- **文件操作**: `clear_dir()` (递归清空目录), `recurse_copy()` (递归复制), `zip_data()` (ZIP压缩)
- **日志系统**: `major_tips()` (步骤提示), `log_tips()` (日志输出,ERROR级别会终止程序)

**全局变量**:
```php
$lib_filename      = 'openrasp.so';           // 动态库文件名 (Windows: php_openrasp.dll)
$extension_dir     = ini_get('extension_dir'); // PHP扩展目录
$ini_scanned_file  = 'z_openrasp.ini';        // 以z开头确保在json/pdo之后加载
$openrasp_work_sub_folders = array(
    'conf'=>0777, 'assets'=>0755, 'logs'=>0777, 'locale'=>0755, 'plugins'=>0777
);
```

### 3.3 安装脚本 -- install.php

**文件路径**: `rasp-install/php/install.php`

**安装流程**:

```
1. 环境检查
   - SELinux 检查 (必须禁用)
   - PHP 版本检查 (最低 5.3)

2. 参数解析
   - -d <root_dir>        OpenRASP 工作目录 (必需)
   - --backend-url <url>  云端管理地址
   - --app-id <id>        应用ID
   - --app-secret <secret> 应用密钥
   - --rasp-id <id>       RASP实例ID
   - --heartbeat <interval> 心跳间隔
   - --keep-ini           不更新PHP ini配置
   - --keep-plugin        不更新官方插件
   - --keep-conf          不更新openrasp.yml
   - --without-plugin     不安装官方插件
   - --iast               启用IAST模式

3. 依赖检查
   - 检查 json, PDO 扩展是否已加载

4. 安装动态库
   - 根据 OS/PHP版本/架构/ZTS 状态选择对应的 .so/.dll 文件
   - 复制到 extension_dir 目录

5. 更新 php.ini
   - Ubuntu: 写入 mods-available 目录,为各 SAPI (apache2/cli/fpm) 创建符号链接
   - 其他系统: 直接修改 php.ini 或扫描目录下的 ini 文件
   - 使用 ;OPENRASP BEGIN / ;OPENRASP END 标记包裹配置段
   - Windows WAMP 环境: 同时更新 phpForApache.ini

6. 初始化工作目录
   - 创建 conf, assets, logs, locale, plugins 子目录
   - 复制/更新官方插件 (official.js)
   - 复制/更新 openrasp.yml 配置文件
   - 启用云控时清除本地插件
```

**IniConfig 类**: 封装了所有 PHP ini 配置项的管理,包括:
- `openrasp.extension` - 扩展文件名
- `openrasp.root_dir` - 工作目录
- `openrasp.backend_url` - 云端地址
- `openrasp.app_id` / `openrasp.app_secret` - 云控认证信息
- `openrasp.rasp_id` - 实例ID
- `openrasp.remote_management_enable` - 远程管理开关
- `openrasp.heartbeat_interval` - 心跳间隔
- `openrasp.ssl_verifypeer` - SSL证书验证
- `openrasp.iast_enable` - IAST开关

**RaspOption 类**: 自定义命令行参数解析器,支持短选项 (-d), 长选项 (--backend-url),
无值选项,必需值选项,可选值选项。

### 3.4 卸载脚本 -- uninstall.php

**文件路径**: `rasp-install/php/uninstall.php`

**卸载流程**:

```
1. 检查 OpenRASP 扩展是否已加载

2. 处理 INI 文件
   - 删除扫描目录下的 z_openrasp.ini
   - Ubuntu: 删除各 SAPI 的符号链接
   - 直接修改模式: 从 php.ini 中删除 OPENRASP BEGIN/END 之间的配置段

3. 删除动态库
   - 删除 extension_dir 下的 openrasp.so / php_openrasp.dll
   - 清理 .bak 备份文件

4. 删除工作目录
   - 递归删除 conf, assets, logs, locale, plugins 子目录
   - 删除 snapshot.dat 快照文件
   - 删除 root_dir 目录 (如果为空)
```

---

## 4. V8 引擎集成机制

### 4.1 架构概述

OpenRASP 使用 Google V8 JavaScript 引擎来执行安全检测插件。V8 引擎通过 CGO (Go语言调用C/C++) 封装为 Go 包,
供上层 Go 语言编写的 RASP agent 调用。

```
Go Agent
  |
  +-- v8 包 (openrasp-v8/go/)
  |     +-- v8.go              -- V8 生命周期管理 + 检测入口
  |     +-- request-context.go  -- 请求上下文延迟加载
  |     +-- log.go              -- 插件日志回调
  |     +-- underlying-buffer.go -- Go/C 内存零拷贝桥接
  |
  +-- CGO 层 (export.h / C/C++)
  |     +-- openrasp-v8.pc      -- pkg-config 配置
  |
  +-- V8 引擎
  |     +-- base/js/console.js  -- console.log 实现
  |     +-- base/js/rasp.js     -- RASP 类定义
  |     +-- base/js/flex.js     -- SQL/Bash 词法分析封装
  |
  +-- 安全检测插件 (plugin.js)
```

### 4.2 Go 绑定层 -- v8.go

**文件路径**: `openrasp-v8/go/v8.go`

核心函数:

- **`Initialize(cb PluginLogCB) bool`**: 初始化 V8 引擎,注册日志回调函数。使用 `sync.RWMutex` 保证线程安全。
- **`Dispose() bool`**: 销毁 V8 引擎,不可重新初始化。
- **`CreateSnapshot(config string, plugins []Plugin) bool`**: 创建 V8 快照。
  先清除已有插件,逐个添加新插件源码和文件名,最后创建快照。快照机制使得插件只需编译一次,后续检测可直接使用。
- **`Check(requestType string, requestParams []byte, requestContext *ContextGetters, timeout int) []byte`**:
  核心检测函数。注册请求上下文,调用 C 层的 Check 函数,返回 JSON 格式的检测结果。支持超时控制。
- **`ExecScript(source string, filename string) string`**: 执行任意 JavaScript 脚本。

**Plugin 结构体**:
```go
type Plugin struct {
    Source   string  // 插件 JavaScript 源码
    Filename string  // 插件文件名
}
```

### 4.3 请求上下文 -- request-context.go

**文件路径**: `openrasp-v8/go/request-context.go`

`ContextGetters` 结构体定义了请求上下文的所有字段,每个字段都是一个延迟求值的 getter 函数:

```go
type ContextGetters struct {
    Url         func() interface{}  // 完整URL
    Path        func() interface{}  // 请求路径
    Querystring func() interface{}  // 查询字符串
    Method      func() interface{}  // HTTP方法
    Protocol    func() interface{}  // 协议 (http/https)
    RemoteAddr  func() interface{}  // 客户端IP
    Header      func() interface{}  // 请求头 (JSON)
    Parameter   func() interface{}  // 请求参数 (JSON)
    Json        func() interface{}  // JSON请求体 (JSON)
    Server      func() interface{}  // 服务器信息 (JSON)
    AppBasePath func() interface{}  // 应用根路径
    Body        func() interface{}  // 请求体 (二进制)
}
```

上下文管理机制:
- 使用 `map[int]*ContextGetters` 存储活跃上下文
- `RegisterContext()` 注册上下文并返回唯一索引
- `LookupContext()` 通过索引查找上下文
- `UnregisterContext()` 注销上下文
- 每个 getter 都通过 `//export` 导出为 C 回调函数,V8 引擎按需调用

### 4.4 零拷贝桥接 -- underlying-buffer.go

**文件路径**: `openrasp-v8/go/underlying-buffer.go`

通过 `reflect.StringHeader` 和 `reflect.SliceHeader` 实现 Go 与 C 之间的内存零拷贝:

- `underlyingString(s string) C.Buffer`: 将 Go string 直接传递给 C,无数据复制
- `underlyingBytes(b []byte) C.Buffer`: 将 Go byte slice 直接传递给 C
- `underlying(i interface{}) C.Buffer`: 统一接口,支持 string 和 []byte

C 层的 `Buffer` 结构体包含 `data` 指针和 `raw_size` 长度。

### 4.5 日志回调 -- log.go

**文件路径**: `openrasp-v8/go/log.go`

- `PluginLogCB` 类型: 日志回调函数签名 `func(str string)`
- `pluginLog` 函数: C 层通过 `//export pluginLog` 调用 Go 层的日志回调
- V8 中的 `console.log()` 最终会通过此回调输出到 Go 层

### 4.6 V8 内置 JavaScript 运行时

#### console.js

**文件路径**: `openrasp-v8/base/js/console.js`

从 Node.js 移植的 `console` 对象实现,提供:
- `console.log()` / `console.info()` - 标准输出
- `console.warn()` / `console.error()` - 错误输出
- `console.dir()` - 对象检查输出
- `console.time()` / `console.timeEnd()` - 计时
- `console.trace()` - 堆栈追踪
- `format()` - 格式化字符串 (%s, %d, %j)
- `inspect()` - 深度对象检查 (支持循环引用检测)

输出通过全局的 `stdout` 和 `stderr` 对象的 `write` 方法,最终映射到 C 层的回调函数。

#### rasp.js

**文件路径**: `openrasp-v8/base/js/rasp.js`

`RASP` 类是插件开发的核心 API:

```javascript
class RASP {
    constructor(name)          // 创建插件实例,name为插件名称
    register(checkPoint, func) // 注册检测函数到指定检测点
    log(...)                   // 带插件名前缀的日志输出
    make_result(result)        // 规范化检测结果

    // 静态方法
    static check(checkPoint, params, context) // 执行检测
    static sql_tokenize(query)                // SQL词法分析
    static cmd_tokenize(query)                // Bash词法分析
    static request(config)                    // 同步HTTP请求
    static request_async(config)              // 异步HTTP请求
    static get_jsengine()                     // 返回 'v8'
    static get_version()                      // 返回版本号
}
```

检测点注册机制:
- `RASP.checkPoints` 对象存储所有注册的检测函数,键为检测点名称,值为函数数组
- `RASP.plugins` 对象存储所有插件实例
- `check()` 遍历指定检测点的所有函数,收集结果
- `make_result()` 规范化返回值结构: `{action, message, name, confidence}`
- 支持同步和 Promise 异步两种返回模式

#### flex.js

**文件路径**: `openrasp-v8/base/js/flex.js`

封装了 C 层的 `flex_tokenize` 词法分析器,提供统一的 `tokenize(query, type)` 接口:
- 支持 `sql` 和 `bash` 两种类型
- 返回 token 数组,每个 token 包含 `{start, stop, text}` 属性
- 用于 SQL 注入和命令注入的语义分析

### 4.7 测试用例分析 -- v8_test.go

**文件路径**: `openrasp-v8/go/v8_test.go`

测试覆盖了完整的 V8 集成生命周期:

- `TestInitilize`: 验证 V8 初始化
- `TestCreateSnapshot`: 验证快照创建,包含插件注册和日志回调
- `TestExecScript`: 验证脚本执行 (1+1=2)
- `TestCheck`: 验证检测流程
  - `ignore` 动作: 返回空结果
  - `block` 动作: 返回阻断结果 JSON
  - 超时: 返回超时日志结果
- `TestPluginLog`: 验证 console.log 回调
- `TestParams`: 验证请求参数传递
- `TestContext`: 验证完整的请求上下文传递 (URL/Path/Method/Header/Parameter/Body等)

---

## 5. 构建流程说明

### 5.1 Java Agent 构建 -- build-java.sh

**文件路径**: `build-java.sh`

构建流程分5步:

```
步骤1: 构建 RaspInstall.jar
  - 使用 Maven 编译 rasp-install/java 模块
  - 输出 RaspInstall.jar

步骤2: 复制 OpenRASP 插件
  - 复制 plugins/official/plugin.js 到输出目录的 rasp/plugins/official.js

步骤3: 复制配置文件
  - 复制 rasp-install/java/src/main/resources/openrasp.yml

步骤4: 获取 openrasp-v8 原生库
  - git submodule update --init
  - 执行 openrasp-v8/java/fetch_native_libraries.sh
  - 可通过 SKIP_V8=1 跳过

步骤5: 构建 OpenRASP Agent
  - 使用 Maven 编译 agent/java 模块
  - 输出 rasp.jar 和 rasp-engine.jar
```

输出目录结构:
```
rasp-YYYY-MM-DD/
  RaspInstall.jar
  rasp/
    rasp.jar
    rasp-engine.jar
    plugins/official.js
    conf/openrasp.yml
```

打包为 `rasp-java.tar.gz` 和 `rasp-java.zip`。

**Mac 环境特殊处理**: 自动查找 JDK 1.8 路径设置 JAVA_HOME。

### 5.2 PHP5 扩展构建 -- build-php5.sh

**文件路径**: `build-php5.sh`

```
1. 环境检测
   - 获取 PHP 版本、架构 (uname -m)、ZTS 状态
   - 检测操作系统 (linux/macos)

2. 编译 openrasp-v8
   - cmake -DCMAKE_BUILD_TYPE=RelWithDebInfo -DENABLE_LANGUAGES=php
   - make

3. 编译 PHP5 扩展
   - cd agent/php5
   - phpize + configure --with-openrasp-v8 + make
   - macOS: 使用 homebrew 的 gettext
   - Linux: 启用 --enable-openrasp-remote-manager,多核编译

4. 组装输出目录
   - 复制 openrasp.so 到按 OS/PHP版本/架构 分类的目录
   - 复制插件、安装脚本、配置文件、locale 文件

5. 打包为 rasp-php.tar.bz2
```

### 5.3 PHP7 扩展构建 -- build-php7.sh

**文件路径**: `build-php7.sh`

与 PHP5 构建流程基本相同,区别在于:
- 编译目录为 `agent/php7`
- 其他步骤完全一致

### 5.4 Cloud 控制台构建 -- build-cloud.sh

**文件路径**: `build-cloud.sh`

```
1. 前端构建 (build_vue)
   - cd rasp-vue
   - npm ci + npm run build
   - 支持淘宝 npm 镜像 (USE_TAOBAO_NPM=1)

2. 后端构建 (build_cloud)
   - cd cloud
   - 设置 GOPATH, 安装 bee 工具
   - go mod download
   - 写入版本信息 (commit hash + build time)
   - 使用 bee pack 打包
   - Linux: strip 二进制包
   - 安装默认插件到 resources 目录
   - 同时构建 Linux 和 macOS 版本 (可 NO_DARWIN=1 跳过)
```

**Mac 环境要求**: 需要安装 coreutils 和 gnu-tar。

### 5.5 CI 配置 -- .travis.yml

**文件路径**: `.travis.yml`

Travis CI 配置了完整的测试矩阵:

**PHP 测试** (7个环境):
| PHP版本 | GCC版本 | 备注 |
|---------|---------|------|
| 5.4 | gcc-4.9 | trusty |
| 5.6 | gcc-5 | trusty |
| 7.0 | gcc-4.9 | |
| 7.1 | gcc-5 | |
| 7.2 | gcc-6 | |
| 7.3 | gcc-7 | |
| 7.4 | gcc-7 | |

**Java 测试** (14个环境):
| 服务器 | JDK | 备注 |
|--------|-----|------|
| tomcat6 | openjdk7 | trusty |
| tomcat7 | openjdk7 | trusty |
| tomcat8 | openjdk8 | |
| tomcat8 | oraclejdk11 | |
| jetty9 | oraclejdk8 | trusty |
| jboss4 | openjdk7 | trusty |
| jboss5 | openjdk7 | trusty |
| jboss6 | openjdk7 | trusty |
| jboss7 | openjdk7 | trusty |
| wildfly8 | openjdk7 | trusty |
| wildfly10 | openjdk8 | |
| resin4 | openjdk7 | trusty |
| springboot | openjdk7 | trusty |
| dubbo | openjdk7 | trusty |

依赖服务: MySQL, PostgreSQL, MongoDB

构建流程:
- `before_script`: 执行 `travis/$OPENRASP_LANG/before_script.sh`
- `script`: 执行 `travis/$OPENRASP_LANG/script.sh` (带重试)

---

## 6. Docker 部署说明

### 6.1 Dockerfile 分析

**文件路径**: `docker/tomcat/Dockerfile`

基于官方 `tomcat:8.0` 镜像构建:

```dockerfile
FROM tomcat:8.0

# 构建参数 (可自定义版本)
ARG version_testcase    # 测试用例版本,默认 v1.0.8
ARG version_rasp        # RASP 版本,默认 v0.40

# 环境变量
ENV TOMCAT_HOME /usr/local/tomcat
ENV PATH $TOMCAT_HOME/bin:$PATH

# 下载测试用例 WAR 包
ADD ".../vulns.war" "$TOMCAT_HOME"/webapps

# 下载并安装 RASP
ADD ".../rasp-java.tar.gz" /tmp/rasp-java.tar.gz
RUN cd /tmp \
    && tar -zxvf rasp-java.tar.gz \
    && java -jar rasp-*/RaspInstall.jar -install "$TOMCAT_HOME"

EXPOSE 8080
CMD ["catalina.sh", "run"]
```

**构建命令**:
```bash
docker build . --build-arg version_testcase=v1.0.8 --build-arg version_rasp=v0.40
```

该 Dockerfile 展示了 RASP 的典型部署方式:
1. 基于目标应用服务器的基础镜像
2. 下载 RASP 安装包
3. 使用 RaspInstall.jar 静默安装
4. 启动应用服务器

---

## 7. SIEM 集成说明

### 7.1 Splunk 集成

**文件路径**: `siem/splunk/rasp-app/`

OpenRASP 提供了完整的 Splunk App,包含:

**应用配置** (`default/app.conf`):
- 应用ID: `OpenRASP4Splunk`
- 版本: 1.2
- 可见标签: OpenRASP

**数据模型** (`default/data/models/RASP_alerts.json`):
- 定义了 RASP 告警数据模型,用于 Splunk 的数据透视表查询

**视图** (5个仪表板):

1. **overview.xml** - 总览仪表板
   - 告警总数和阻断请求数 (单值面板)
   - Top 10 来源IP (柱状图)
   - Top 10 目标主机 (柱状图)
   - Top 10 攻击类别 (表格)
   - Top 10 攻击签名 (表格)
   - Top 10 URI路径 (表格)
   - Top 10 请求Content-Type (表格)
   - 动作分布 (饼图: block/log/ignore)
   - Top 10 来源国家 (柱状图)
   - 严重等级分布 (饼图)
   - HTTP方法分布 (饼图)
   - User-Agent家族分布 (饼图)
   - HTTP响应状态分布 (饼图)

2. **tracking.xml** - 告警追踪
   - 按时间、IP、类别、签名等维度详细追踪告警

3. **domain.xml** - 域名分析
   - 按目标域名聚合分析

4. **assets.xml** - 资产分析
   - 按服务器资产维度分析

5. **historical.xml** - 历史趋势
   - 告警时间趋势分析

**配置文件**:
- `default/macros.conf` - 宏定义
- `default/savedsearches.conf` - 保存的搜索
- `default/datamodels.conf` - 数据模型配置
- `local/inputs.conf` - 数据输入配置
- `local/props.conf` - 字段提取配置

### 7.2 Kibana 集成

**文件路径**: `siem/kibana/`

提供两套 Kibana 仪表板:
- `dashboard/` - Kibana 5.x/6.x 版本
- `dashboard6/` - Kibana 6.x 专用版本

每个版本包含:
- `Dashboard.json` - 仪表板布局定义
- `Searches.json` - 保存的搜索
- `Visualizations.json` - 可视化组件定义

这些 JSON 文件可以通过 Kibana 的 "Import" 功能直接导入,实现 RASP 告警数据在 ELK 技术栈中的可视化分析。

---

## 附录: 关键设计决策总结

1. **工厂模式分平台**: 安装器和卸载器都按 Linux/Windows 分别实现实例工厂,通过 App 类的 OS 检测自动选择。
   ResinInstaller 是唯一跨平台的实现。

2. **脚本注入标记**: 所有安装器都使用 `BEGIN OPENRASP` / `END OPENRASP` 标记包裹注入内容,
   使得卸载时可以精确定位和删除。Linux 使用 `#` 注释,Windows bat 使用 `rem`, XML 使用 `<!-- -->`.

3. **V8 快照机制**: 插件在安装时创建 V8 快照,避免每次检测都重新解析 JavaScript,显著提升性能。

4. **延迟上下文加载**: 请求上下文通过 getter 函数实现按需加载,只有当插件实际访问某个字段时才会获取值。

5. **零拷贝数据传递**: Go 与 C 之间通过 `reflect.StringHeader`/`reflect.SliceHeader` 共享内存,
   避免了大数据量场景下的内存复制开销。

6. **PHP ini 加载顺序**: 使用 `z_openrasp.ini` 文件名,确保在 json 和 PDO 扩展之后加载,
   因为 OpenRASP 依赖这两个扩展。

7. **云控与本地模式**: 支持两种部署模式 -- 本地模式使用官方插件,云控模式连接后端管理平台获取策略。
   启用云控时会自动删除本地官方插件。
