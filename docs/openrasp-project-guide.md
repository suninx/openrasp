# OpenRASP 项目理解长文档

- 生成时间: 2026-06-16 02:34:19
- 生成脚本: `tools/generate_openrasp_project_guide.py`
- 证据来源: 当前仓库 README、`docs/`、Java 源码路径、类名、包名、方法签名、Javadoc 和插件/配置文件。
- 文档目标: 帮助读者从项目定位、启动链路、Hook 检测、配置云控、日志、安装器、V8 绑定和测试样例理解 OpenRASP。

## 使用说明

这份文档按源码事实生成, 不是替代源码的二手说明。阅读时建议先看前 24 章建立整体模型, 再使用后半部分的 Java 文件导读定位具体类。涉及配置键、云控接口、Hook 类型和服务器支持范围时, 必须回到对应源码路径核对, 因为 README、历史文档和当前代码可能存在时间差。

## 文档素材索引

- `README.md`: 3094 字符; 标题线索: OpenRASP；Introduction；Quick Start；GitBook Documentation；FAQ；1. List of supported web application servers；2. Performance impact on application servers；3. Integration with existing SIEM or SOC；4. How to develop a new plugin?；Contact。
- `cloud/src/rasp-cloud/README.md`: 193 字符; 标题线索: OpenRASP remote management tool。
- `docs/java-comment-coverage.md`: 31310 字符; 标题线索: Java 中文注释覆盖报告；本次补充中文注释的文件；已有中文注释的文件。
- `openrasp-v8/README.md`: 2105 字符; 标题线索: openrasp-v8；Features；OpenRASP attack detect engine in JavaScript；Lexical analyzer；HTTP request；Platform independent；Support multiple languages；Build。
- `plugins/addons/readme.md`: 44 字符; 标题线索: 说明。
- `rasp-install/java/readme.md`: 99 字符; 标题线索: RaspInstall 源代码。
- `rasp-vue/README.md`: 120 字符; 标题线索: OpenRASP 管理后台 - 前端界面；编译方法。
- `readme-zh_CN.md`: 1440 字符; 标题线索: OpenRASP；背景；里程碑；项目简介；开始使用；常见问题；1. OpenRASP 都支持哪些应用服务器?；2. OpenRASP 是否会影响服务器的性能?；3. 如何集成到现有的 SIEM/SOC 平台中?；4. 如何开发一个检测插件?；联系我们。

## Java 模块统计

- Java Agent Boot: 5 个 Java 文件。
- Java Agent Engine: 10 个 Java 文件。
- Java Agent Hook: 139 个 Java 文件。
- Java 卸载器: 16 个 Java 文件。
- Java 安装器: 15 个 Java 文件。
- Java 集成测试: 5 个 Java 文件。
- V8 Java API: 7 个 Java 文件。
- V8 benchmark: 5 个 Java 文件。
- V8 native loader: 7 个 Java 文件。
- V8 测试: 2 个 Java 文件。
- 云控通信: 20 个 Java 文件。
- 安装器入口: 4 个 Java 文件。
- 安装器测试: 24 个 Java 文件。
- 工具与模型: 23 个 Java 文件。
- 日志系统: 9 个 Java 文件。
- 服务器探测: 16 个 Java 文件。
- 检测与插件: 34 个 Java 文件。
- 请求/响应封装: 7 个 Java 文件。
- 配置系统: 5 个 Java 文件。

## 模块阅读总览

本节按当前 Java 文件分组给出更细的阅读路线。它不是重复模块统计, 而是说明每组文件在排查、改造和代码审查时应该优先关注什么。实际阅读时建议从文件数较少的启动、配置、日志模块入手, 再进入 Hook、检测、云控、安装器和 V8 绑定等大模块。

### Java Agent Boot
当前分组包含 5 个 Java 文件。代表路径包括: agent/java/boot/src/main/java/com/baidu/openrasp/Agent.java；agent/java/boot/src/main/java/com/baidu/openrasp/JarFileHelper.java；agent/java/boot/src/main/java/com/baidu/openrasp/Module.java；agent/java/boot/src/main/java/com/baidu/openrasp/ModuleContainer.java；agent/java/boot/src/main/java/com/baidu/openrasp/ModuleLoader.java。阅读这一组文件时, 先从进程入口、模块加载和引擎启动顺序建立主线。它们决定 rasp.jar 如何进入 Bootstrap ClassPath, rasp-engine.jar 如何被隔离加载, 以及配置、日志、Transformer、插件和服务器探测何时启动。排查启动失败时, 应把参数解析、Jar 路径、ClassLoader、临时目录、模块生命周期和异常日志分开定位, 不要直接跳到检测规则层。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### Java Agent Engine
当前分组包含 10 个 Java 文件。代表路径包括: agent/java/engine/src/main/java/com/baidu/openrasp/EngineBoot.java；agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java；agent/java/engine/src/main/java/com/baidu/openrasp/dependency/Dependency.java；agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyFinder.java；agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyReport.java。阅读这一组文件时, 先从进程入口、模块加载和引擎启动顺序建立主线。它们决定 rasp.jar 如何进入 Bootstrap ClassPath, rasp-engine.jar 如何被隔离加载, 以及配置、日志、Transformer、插件和服务器探测何时启动。排查启动失败时, 应把参数解析、Jar 路径、ClassLoader、临时目录、模块生命周期和异常日志分开定位, 不要直接跳到检测规则层。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### Java Agent Hook
当前分组包含 139 个 Java 文件。代表路径包括: agent/java/engine/src/main/java/com/baidu/openrasp/hook/AbstractClassHook.java；agent/java/engine/src/main/java/com/baidu/openrasp/hook/DNSHook.java；agent/java/engine/src/main/java/com/baidu/openrasp/hook/DeserializationHook.java；agent/java/engine/src/main/java/com/baidu/openrasp/hook/JNDIHook.java；agent/java/engine/src/main/java/com/baidu/openrasp/hook/JspCompilationContextHook.java。这一组文件是运行时防护的入口密集区。阅读时要把目标类名、方法签名、插入时机、参数下标、事件类型和异常兜底放在同一张表里看。同一个检测点往往对应多个服务器或框架版本的 Hook, 因此真正的边界不是文件名, 而是 @HookAnnotation、isClassMatched、hookMethod 和 HookHandler 最终收到的 CheckParameter。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### Java 卸载器
当前分组包含 16 个 Java 文件。代表路径包括: rasp-install/java/src/main/java/com/baidu/rasp/uninstall/BaseStandardUninstaller.java；rasp-install/java/src/main/java/com/baidu/rasp/uninstall/Uninstaller.java；rasp-install/java/src/main/java/com/baidu/rasp/uninstall/UninstallerFactory.java；rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/Jboss4Uninstaller.java；rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/JbossEAPUninstaller.java。这一组文件处理安装、卸载、备份、恢复、脚本标记、attach 和平台差异。阅读时应按服务器类型和操作系统拆分路径, 单独核对 Linux shell、Windows bat、Tomcat、JBoss、Resin、WebLogic、WildFly/JBoss EAP 等分支。安装器代码的核心风险是文件副作用和幂等性, 不是普通业务对象的返回值。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### Java 安装器
当前分组包含 15 个 Java 文件。代表路径包括: rasp-install/java/src/main/java/com/baidu/rasp/install/BaseStandardInstaller.java；rasp-install/java/src/main/java/com/baidu/rasp/install/GenericInstaller.java；rasp-install/java/src/main/java/com/baidu/rasp/install/Installer.java；rasp-install/java/src/main/java/com/baidu/rasp/install/InstallerFactory.java；rasp-install/java/src/main/java/com/baidu/rasp/install/linux/Jboss4Installer.java。这一组文件处理安装、卸载、备份、恢复、脚本标记、attach 和平台差异。阅读时应按服务器类型和操作系统拆分路径, 单独核对 Linux shell、Windows bat、Tomcat、JBoss、Resin、WebLogic、WildFly/JBoss EAP 等分支。安装器代码的核心风险是文件副作用和幂等性, 不是普通业务对象的返回值。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### Java 集成测试
当前分组包含 5 个 Java 文件。代表路径包括: agent/java/integration-test/dubbo-master/dubbo-consumer/src/main/java/com/dubbo/consumer/UserController.java；agent/java/integration-test/dubbo-master/dubbo-interface/src/main/java/com/dubbo/demo_interface/api/IUserService.java；agent/java/integration-test/dubbo-master/dubbo-provider/src/main/java/com/dubbo/provider/main/Provider.java；agent/java/integration-test/dubbo-master/dubbo-provider/src/main/java/com/dubbo/provider/serviceImpl/UserService.java；agent/java/integration-test/springboot-jsp-master/src/main/java/com/hellokoding/springboot/WebApplication.java。这一组文件承担支撑、模型、封装或验证职责。阅读时先确认它服务于哪条主链路, 再看字段如何被上游填充、下游如何消费。测试和样例文件要反向阅读: 先看断言和触发入口, 再回到生产代码确认对应副作用。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### V8 Java API
当前分组包含 7 个 Java 文件。代表路径包括: openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/ByteArrayOutputStream.java；openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Context.java；openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/CrashReporter.java；openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Loader.java；openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Logger.java。这一组文件是 Java 侧访问 V8 native 的 API 门面。V8.java 暴露 Initialize、Dispose、CreateSnapshot、Check、ExecuteScript 等 JNI 入口, Context.java 定义插件上下文 key 的抽象读取契约, Logger 和 StackGetter 供 native 层回调 Java 日志和堆栈。阅读时要把调用方 JS.java 和 openrasp-v8 native 实现一起核对。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### V8 benchmark
当前分组包含 5 个 Java 文件。代表路径包括: openrasp-v8/java/bench/src/main/java/org/sample/Context.java；openrasp-v8/java/bench/src/main/java/org/sample/Logger.java；openrasp-v8/java/bench/src/main/java/org/sample/MyBenchmark.java；openrasp-v8/java/bench/src/main/java/org/sample/Params.java；openrasp-v8/java/bench/src/main/java/org/sample/StackGetter.java。这一组文件用于验证或压测 V8 Java 绑定, 不等同于生产检测链路。阅读时先看测试如何构造 Context、Logger、StackGetter 和参数, 再回到 V8.java、NativeLoader 和 Agent 侧 JS.java 核对真实调用边界。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### V8 native loader
当前分组包含 7 个 Java 文件。代表路径包括: openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/BaseJniExtractor.java；openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/DefaultJniExtractor.java；openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/JniExtractor.java；openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/MxSysInfo.java；openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/NativeLibraryUtil.java。这一组文件负责从 classpath、Web 应用目录或临时目录抽取并加载 openrasp_v8_java 原生库。阅读重点是 NativeLoader、JniExtractor、NativeLibraryUtil、平台架构识别和同一 JNI 库不能被多个 ClassLoader 重复加载的限制。这里的失败通常表现为 UnsatisfiedLinkError 或 IOException。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### V8 测试
当前分组包含 2 个 Java 文件。代表路径包括: openrasp-v8/java/src/test/java/com/baidu/openrasp/v8/ContextImpl.java；openrasp-v8/java/src/test/java/com/baidu/openrasp/v8/V8Test.java。这一组文件用于验证或压测 V8 Java 绑定, 不等同于生产检测链路。阅读时先看测试如何构造 Context、Logger、StackGetter 和参数, 再回到 V8.java、NativeLoader 和 Agent 侧 JS.java 核对真实调用边界。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### 云控通信
当前分组包含 20 个 Java 文件。代表路径包括: agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java；agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java；agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java；agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java；agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java。这一组文件负责注册、心跳、配置同步、插件同步、统计上报、依赖上报和远程日志发送。阅读时要区分网络层失败、HTTP 状态失败、业务 status 失败、云控关闭和本地降级五种情况。线程调度、重试间隔、缓存模型和日志限流也应一起看, 因为它们决定故障时 Agent 是暂停、重试还是继续本地运行。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### 安装器入口
当前分组包含 4 个 Java 文件。代表路径包括: rasp-install/java/src/main/java/com/baidu/rasp/App.java；rasp-install/java/src/main/java/com/baidu/rasp/Attacher.java；rasp-install/java/src/main/java/com/baidu/rasp/RaspError.java；rasp-install/java/src/main/java/com/baidu/rasp/Util.java。这一组文件处理安装、卸载、备份、恢复、脚本标记、attach 和平台差异。阅读时应按服务器类型和操作系统拆分路径, 单独核对 Linux shell、Windows bat、Tomcat、JBoss、Resin、WebLogic、WildFly/JBoss EAP 等分支。安装器代码的核心风险是文件副作用和幂等性, 不是普通业务对象的返回值。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### 安装器测试
当前分组包含 24 个 Java 文件。代表路径包括: rasp-install/java/src/test/java/AppTest.java；rasp-install/java/src/test/java/AttacherTest.java；rasp-install/java/src/test/java/BaseStandardInstallerTest.java；rasp-install/java/src/test/java/BaseStandardUninstallerTest.java；rasp-install/java/src/test/java/InstallerFactoryTest.java。这一组文件处理安装、卸载、备份、恢复、脚本标记、attach 和平台差异。阅读时应按服务器类型和操作系统拆分路径, 单独核对 Linux shell、Windows bat、Tomcat、JBoss、Resin、WebLogic、WildFly/JBoss EAP 等分支。安装器代码的核心风险是文件副作用和幂等性, 不是普通业务对象的返回值。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### 工具与模型
当前分组包含 23 个 Java 文件。代表路径包括: agent/java/engine/src/main/java/com/baidu/openrasp/tool/FileUtil.java；agent/java/engine/src/main/java/com/baidu/openrasp/tool/FilterConstructor.java；agent/java/engine/src/main/java/com/baidu/openrasp/tool/JsonStringify.java；agent/java/engine/src/main/java/com/baidu/openrasp/tool/LRUCache.java；agent/java/engine/src/main/java/com/baidu/openrasp/tool/OSUtil.java。这一组文件承担支撑、模型、封装或验证职责。阅读时先确认它服务于哪条主链路, 再看字段如何被上游填充、下游如何消费。测试和样例文件要反向阅读: 先看断言和触发入口, 再回到生产代码确认对应副作用。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### 日志系统
当前分组包含 9 个 Java 文件。代表路径包括: agent/java/engine/src/main/java/com/baidu/openrasp/messaging/BurstFilter.java；agent/java/engine/src/main/java/com/baidu/openrasp/messaging/ErrorType.java；agent/java/engine/src/main/java/com/baidu/openrasp/messaging/ExceptionModel.java；agent/java/engine/src/main/java/com/baidu/openrasp/messaging/HttpClient.java；agent/java/engine/src/main/java/com/baidu/openrasp/messaging/LogConfig.java。这一组文件把检测结果、插件输出、策略告警、运行日志和远程 syslog/http appender 分开处理。阅读时要关注日志分类、BurstFilter 限流、异步发送、失败降级和本地文件落盘。日志链路本身不能影响核心检测路径, 因此任何远程发送失败都应按可降级副作用来理解。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### 服务器探测
当前分组包含 16 个 Java 文件。代表路径包括: agent/java/engine/src/main/java/com/baidu/openrasp/detector/BESDetector.java；agent/java/engine/src/main/java/com/baidu/openrasp/detector/DubboDetector.java；agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossDetector.java；agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossEAPDetector.java；agent/java/engine/src/main/java/com/baidu/openrasp/detector/JettyDetector.java。这一组文件用于识别 Tomcat、Jetty、JBoss、WebLogic、WebSphere、Resin、Undertow、TongWeb、BES、PasWeb、Dubbo 和 Spring Boot 等运行环境。探测结果会影响应用模型、注册信息和部分兼容分支。阅读时要把标识类匹配、版本解析、ApplicationModel 写入和云控上报串起来看。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### 检测与插件
当前分组包含 34 个 Java 文件。代表路径包括: agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AbstractChecker.java；agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackCheckListener.java；agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackChecker.java；agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckParameter.java；agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/Checker.java。这一组文件连接 Java 侧事件和 JavaScript/V8 侧规则。重点不是单个算法名称, 而是参数如何序列化、上下文如何读取、结果如何映射为 action、confidence、message 和阻断响应。修改这里时要同时核对插件配置、默认算法开关、超时处理和日志输出, 否则容易出现检测结果与配置预期不一致。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### 请求/响应封装
当前分组包含 7 个 Java 文件。代表路径包括: agent/java/engine/src/main/java/com/baidu/openrasp/request/AbstractRequest.java；agent/java/engine/src/main/java/com/baidu/openrasp/request/CoyoteRequest.java；agent/java/engine/src/main/java/com/baidu/openrasp/request/DubboRequest.java；agent/java/engine/src/main/java/com/baidu/openrasp/request/EmptyRequest.java；agent/java/engine/src/main/java/com/baidu/openrasp/request/HttpServletRequest.java。这一组文件承担支撑、模型、封装或验证职责。阅读时先确认它服务于哪条主链路, 再看字段如何被上游填充、下游如何消费。测试和样例文件要反向阅读: 先看断言和触发入口, 再回到生产代码确认对应副作用。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

### 配置系统
当前分组包含 5 个 Java 文件。代表路径包括: agent/java/engine/src/main/java/com/baidu/openrasp/config/AlgorithmConfigUtil.java；agent/java/engine/src/main/java/com/baidu/openrasp/config/Config.java；agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigItem.java；agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigSetter.java；agent/java/engine/src/main/java/com/baidu/openrasp/config/CustomResponseHtml.java。这一组文件定义运行时行为的开关和默认值。阅读时以 ConfigItem、Config、ConfigSetter 和默认 openrasp.yml 为准, 再看云控覆盖和文件监控。配置问题通常不是单一 getter 错误, 而是默认值、类型转换、热更新、云控同步和本地文件变更共同作用后的最终状态。
审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。

## 项目总览
解释 OpenRASP 在应用运行时防护中的位置, 以及它与边界型 WAF 的差异。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Boot 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Agent.java`: class Agent; 关键方法: main, premain, agentmain, init, readVersion。
- `agent/java/boot/src/main/java/com/baidu/openrasp/JarFileHelper.java`: class JarFileHelper; 关键方法: addJarToBootstrap, getLocalJarPath, getLocalJarParentPath。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Module.java`: interface Module; 关键方法: start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleContainer.java`: class ModuleContainer; 关键方法: ModuleContainer, start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleLoader.java`: class ModuleLoader; 关键方法: ModuleLoader, release, load, isCustomClassloader, isModularityJdk, setStartupOptionForJboss, setSystemProperty, appendPathAfterLoadJar。
### Java Agent Engine 相关文件
该模块在本章中提供直接证据。当前抽取到 10 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/EngineBoot.java`: class EngineBoot; 关键方法: start, release, deleteTmpDir, loadConfig, initTransformer。
- `agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java`: class HookHandler; 关键方法: initialValue, initialValue, initialValue, initialValue, initialValue, initialValue, disableCurrThreadHook, enableCurrThreadHook。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/Dependency.java`: class Dependency; 关键方法: Dependency, hashCode, equals, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyFinder.java`: class DependencyFinder; 关键方法: addJarPath, getDependencySet, loadDependencyFromJarFile, loadDependencyFromJar, loadDependencyFromPOM, readPomFromJarFile, loadDependencyFromManifest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyReport.java`: class DependencyReport; 关键方法: DependencyReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AnnotationScannerException.java`: class AnnotationScannerException; 关键方法: AnnotationScannerException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AttachRaspException.java`: class AttachRaspException; 关键方法: AttachRaspException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/ConfigLoadException.java`: class ConfigLoadException; 关键方法: ConfigLoadException, ConfigLoadException, ConfigLoadException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/SecurityException.java`: class SecurityException; 关键方法: SecurityException, SecurityException, getStackTrace。
- `agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java`: class CustomClassTransformer; 关键方法: CustomClassTransformer, release, retransform, addHook, addAnnotationHook, checkNecessaryHookType, isClassMatched, addLoader。
### 云控通信 相关文件
该模块在本章中提供直接证据。当前抽取到 20 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`: class CloudHttp; 关键方法: commonRequest, logRequest, request, skipSSL, checkClientTrusted, checkServerTrusted, getAcceptedIssuers, verify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`: class CloudManager; 关键方法: init, stop。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`: class CloudTimerTask; 关键方法: CloudTimerTask, start, interrupt, stop, suspend, resume, run, getSleepTime。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`: class KeepAlive; 关键方法: KeepAlive, getSleepTime, execute, handleRaspNotFound, call, handleError, generateParameters, handleResponse。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`: class Register, interface RegisterCallback, class RegisterThread; 关键方法: Register, call, run, generateParameters。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`: interface Request; 关键方法: commonRequest, logRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`: class StatisticsReport; 关键方法: StatisticsReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`: class ThreadPool, class CustomThreadFactory; 关键方法: ThreadPool, getThreadPool, newThread。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`: class HttpAppender; 关键方法: HttpAppender, checkEntryConditions, append, createTask, run, mergeFromAppenderCache, getLogger, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`: class AppenderCache; 关键方法: setCache, clearCache, getCache。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`: enum AppenderMappedLogger; 关键方法: getLogger, getAppender, getTargetPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`: class CloudCacheModel, class ObjectHolder; 关键方法: CloudCacheModel, getPluginMD5, setPluginMD5, getRaspId, setRaspId, getPlugin, setPlugin, getPluginVersion。
### 配置系统 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/AlgorithmConfigUtil.java`: class AlgorithmConfigUtil; 关键方法: setLogRegexes, getRegexData, setSqlErrorCodes, getErrorsFromJson。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/Config.java`: class Config; 关键方法: Config, init, checkMajorConfig, loadConfigFromFile, loadConfigFromCloud, reloadConfig, addConfigFileMonitor, onFileCreate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigItem.java`: enum ConfigItem; 关键方法: setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigSetter.java`: class ConfigSetter; 关键方法: ConfigSetter, setValue, setDefaultValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/CustomResponseHtml.java`: class CustomResponseHtml; 关键方法: load, CustomResponseHtml, getInstance, getContent, setContent, updateContentFormFile, onFileCreate, onFileChange。
### 服务器探测 相关文件
该模块在本章中提供直接证据。当前抽取到 16 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/BESDetector.java`: class BESDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/DubboDetector.java`: class DubboDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossDetector.java`: class JBossDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossEAPDetector.java`: class JBossEAPDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JettyDetector.java`: class JettyDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/PasWebDetector.java`: class PasWebDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ResinDetector.java`: class ResinDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetector.java`: class ServerDetector; 关键方法: handleServer, isClassMatched, handleServerInfo, sendRegister, call, run, checkServerPolicy, logDetectError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetectorManager.java`: class ServerDetectorManager; 关键方法: ServerDetectorManager, getInstance, detectServer, isClassMatched。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/SpringbootDetector.java`: class SpringbootDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TomcatDetector.java`: class TomcatDetector; 关键方法: isClassMatched, handleServerInfo, isJboss。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TongWeb7Detector.java`: class TongWeb7Detector; 关键方法: isClassMatched, handleServerInfo。
### 本章阅读策略
围绕「项目总览」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是统一项目边界, 后续细节应回到启动、Hook、检测和安装章节验证。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 仓库模块地图
按 Java Agent、安装器、V8 绑定、插件、云控后台和前端拆开理解。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Boot 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Agent.java`: class Agent; 关键方法: main, premain, agentmain, init, readVersion。
- `agent/java/boot/src/main/java/com/baidu/openrasp/JarFileHelper.java`: class JarFileHelper; 关键方法: addJarToBootstrap, getLocalJarPath, getLocalJarParentPath。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Module.java`: interface Module; 关键方法: start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleContainer.java`: class ModuleContainer; 关键方法: ModuleContainer, start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleLoader.java`: class ModuleLoader; 关键方法: ModuleLoader, release, load, isCustomClassloader, isModularityJdk, setStartupOptionForJboss, setSystemProperty, appendPathAfterLoadJar。
### Java Agent Engine 相关文件
该模块在本章中提供直接证据。当前抽取到 10 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/EngineBoot.java`: class EngineBoot; 关键方法: start, release, deleteTmpDir, loadConfig, initTransformer。
- `agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java`: class HookHandler; 关键方法: initialValue, initialValue, initialValue, initialValue, initialValue, initialValue, disableCurrThreadHook, enableCurrThreadHook。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/Dependency.java`: class Dependency; 关键方法: Dependency, hashCode, equals, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyFinder.java`: class DependencyFinder; 关键方法: addJarPath, getDependencySet, loadDependencyFromJarFile, loadDependencyFromJar, loadDependencyFromPOM, readPomFromJarFile, loadDependencyFromManifest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyReport.java`: class DependencyReport; 关键方法: DependencyReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AnnotationScannerException.java`: class AnnotationScannerException; 关键方法: AnnotationScannerException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AttachRaspException.java`: class AttachRaspException; 关键方法: AttachRaspException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/ConfigLoadException.java`: class ConfigLoadException; 关键方法: ConfigLoadException, ConfigLoadException, ConfigLoadException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/SecurityException.java`: class SecurityException; 关键方法: SecurityException, SecurityException, getStackTrace。
- `agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java`: class CustomClassTransformer; 关键方法: CustomClassTransformer, release, retransform, addHook, addAnnotationHook, checkNecessaryHookType, isClassMatched, addLoader。
### 云控通信 相关文件
该模块在本章中提供直接证据。当前抽取到 20 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`: class CloudHttp; 关键方法: commonRequest, logRequest, request, skipSSL, checkClientTrusted, checkServerTrusted, getAcceptedIssuers, verify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`: class CloudManager; 关键方法: init, stop。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`: class CloudTimerTask; 关键方法: CloudTimerTask, start, interrupt, stop, suspend, resume, run, getSleepTime。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`: class KeepAlive; 关键方法: KeepAlive, getSleepTime, execute, handleRaspNotFound, call, handleError, generateParameters, handleResponse。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`: class Register, interface RegisterCallback, class RegisterThread; 关键方法: Register, call, run, generateParameters。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`: interface Request; 关键方法: commonRequest, logRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`: class StatisticsReport; 关键方法: StatisticsReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`: class ThreadPool, class CustomThreadFactory; 关键方法: ThreadPool, getThreadPool, newThread。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`: class HttpAppender; 关键方法: HttpAppender, checkEntryConditions, append, createTask, run, mergeFromAppenderCache, getLogger, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`: class AppenderCache; 关键方法: setCache, clearCache, getCache。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`: enum AppenderMappedLogger; 关键方法: getLogger, getAppender, getTargetPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`: class CloudCacheModel, class ObjectHolder; 关键方法: CloudCacheModel, getPluginMD5, setPluginMD5, getRaspId, setRaspId, getPlugin, setPlugin, getPluginVersion。
### 配置系统 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/AlgorithmConfigUtil.java`: class AlgorithmConfigUtil; 关键方法: setLogRegexes, getRegexData, setSqlErrorCodes, getErrorsFromJson。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/Config.java`: class Config; 关键方法: Config, init, checkMajorConfig, loadConfigFromFile, loadConfigFromCloud, reloadConfig, addConfigFileMonitor, onFileCreate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigItem.java`: enum ConfigItem; 关键方法: setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigSetter.java`: class ConfigSetter; 关键方法: ConfigSetter, setValue, setDefaultValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/CustomResponseHtml.java`: class CustomResponseHtml; 关键方法: load, CustomResponseHtml, getInstance, getContent, setContent, updateContentFormFile, onFileCreate, onFileChange。
### 服务器探测 相关文件
该模块在本章中提供直接证据。当前抽取到 16 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/BESDetector.java`: class BESDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/DubboDetector.java`: class DubboDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossDetector.java`: class JBossDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossEAPDetector.java`: class JBossEAPDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JettyDetector.java`: class JettyDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/PasWebDetector.java`: class PasWebDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ResinDetector.java`: class ResinDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetector.java`: class ServerDetector; 关键方法: handleServer, isClassMatched, handleServerInfo, sendRegister, call, run, checkServerPolicy, logDetectError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetectorManager.java`: class ServerDetectorManager; 关键方法: ServerDetectorManager, getInstance, detectServer, isClassMatched。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/SpringbootDetector.java`: class SpringbootDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TomcatDetector.java`: class TomcatDetector; 关键方法: isClassMatched, handleServerInfo, isJboss。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TongWeb7Detector.java`: class TongWeb7Detector; 关键方法: isClassMatched, handleServerInfo。
### 本章阅读策略
围绕「仓库模块地图」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是模块归属, 后续查问题时应先定位目录, 再进入具体类。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 构建与产物
说明 rasp.jar、rasp-engine.jar、RaspInstall.jar、V8 native library 的来源。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Boot 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Agent.java`: class Agent; 关键方法: main, premain, agentmain, init, readVersion。
- `agent/java/boot/src/main/java/com/baidu/openrasp/JarFileHelper.java`: class JarFileHelper; 关键方法: addJarToBootstrap, getLocalJarPath, getLocalJarParentPath。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Module.java`: interface Module; 关键方法: start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleContainer.java`: class ModuleContainer; 关键方法: ModuleContainer, start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleLoader.java`: class ModuleLoader; 关键方法: ModuleLoader, release, load, isCustomClassloader, isModularityJdk, setStartupOptionForJboss, setSystemProperty, appendPathAfterLoadJar。
### Java Agent Engine 相关文件
该模块在本章中提供直接证据。当前抽取到 10 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/EngineBoot.java`: class EngineBoot; 关键方法: start, release, deleteTmpDir, loadConfig, initTransformer。
- `agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java`: class HookHandler; 关键方法: initialValue, initialValue, initialValue, initialValue, initialValue, initialValue, disableCurrThreadHook, enableCurrThreadHook。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/Dependency.java`: class Dependency; 关键方法: Dependency, hashCode, equals, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyFinder.java`: class DependencyFinder; 关键方法: addJarPath, getDependencySet, loadDependencyFromJarFile, loadDependencyFromJar, loadDependencyFromPOM, readPomFromJarFile, loadDependencyFromManifest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyReport.java`: class DependencyReport; 关键方法: DependencyReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AnnotationScannerException.java`: class AnnotationScannerException; 关键方法: AnnotationScannerException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AttachRaspException.java`: class AttachRaspException; 关键方法: AttachRaspException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/ConfigLoadException.java`: class ConfigLoadException; 关键方法: ConfigLoadException, ConfigLoadException, ConfigLoadException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/SecurityException.java`: class SecurityException; 关键方法: SecurityException, SecurityException, getStackTrace。
- `agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java`: class CustomClassTransformer; 关键方法: CustomClassTransformer, release, retransform, addHook, addAnnotationHook, checkNecessaryHookType, isClassMatched, addLoader。
### 云控通信 相关文件
该模块在本章中提供直接证据。当前抽取到 20 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`: class CloudHttp; 关键方法: commonRequest, logRequest, request, skipSSL, checkClientTrusted, checkServerTrusted, getAcceptedIssuers, verify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`: class CloudManager; 关键方法: init, stop。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`: class CloudTimerTask; 关键方法: CloudTimerTask, start, interrupt, stop, suspend, resume, run, getSleepTime。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`: class KeepAlive; 关键方法: KeepAlive, getSleepTime, execute, handleRaspNotFound, call, handleError, generateParameters, handleResponse。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`: class Register, interface RegisterCallback, class RegisterThread; 关键方法: Register, call, run, generateParameters。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`: interface Request; 关键方法: commonRequest, logRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`: class StatisticsReport; 关键方法: StatisticsReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`: class ThreadPool, class CustomThreadFactory; 关键方法: ThreadPool, getThreadPool, newThread。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`: class HttpAppender; 关键方法: HttpAppender, checkEntryConditions, append, createTask, run, mergeFromAppenderCache, getLogger, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`: class AppenderCache; 关键方法: setCache, clearCache, getCache。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`: enum AppenderMappedLogger; 关键方法: getLogger, getAppender, getTargetPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`: class CloudCacheModel, class ObjectHolder; 关键方法: CloudCacheModel, getPluginMD5, setPluginMD5, getRaspId, setRaspId, getPlugin, setPlugin, getPluginVersion。
### 配置系统 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/AlgorithmConfigUtil.java`: class AlgorithmConfigUtil; 关键方法: setLogRegexes, getRegexData, setSqlErrorCodes, getErrorsFromJson。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/Config.java`: class Config; 关键方法: Config, init, checkMajorConfig, loadConfigFromFile, loadConfigFromCloud, reloadConfig, addConfigFileMonitor, onFileCreate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigItem.java`: enum ConfigItem; 关键方法: setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigSetter.java`: class ConfigSetter; 关键方法: ConfigSetter, setValue, setDefaultValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/CustomResponseHtml.java`: class CustomResponseHtml; 关键方法: load, CustomResponseHtml, getInstance, getContent, setContent, updateContentFormFile, onFileCreate, onFileChange。
### 服务器探测 相关文件
该模块在本章中提供直接证据。当前抽取到 16 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/BESDetector.java`: class BESDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/DubboDetector.java`: class DubboDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossDetector.java`: class JBossDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossEAPDetector.java`: class JBossEAPDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JettyDetector.java`: class JettyDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/PasWebDetector.java`: class PasWebDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ResinDetector.java`: class ResinDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetector.java`: class ServerDetector; 关键方法: handleServer, isClassMatched, handleServerInfo, sendRegister, call, run, checkServerPolicy, logDetectError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetectorManager.java`: class ServerDetectorManager; 关键方法: ServerDetectorManager, getInstance, detectServer, isClassMatched。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/SpringbootDetector.java`: class SpringbootDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TomcatDetector.java`: class TomcatDetector; 关键方法: isClassMatched, handleServerInfo, isJboss。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TongWeb7Detector.java`: class TongWeb7Detector; 关键方法: isClassMatched, handleServerInfo。
### 本章阅读策略
围绕「构建与产物」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是产物来源, 后续验证应回到 Maven、脚本和 native 构建路径。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## Java Agent 启动链路
串联 premain/agentmain、Bootstrap ClassPath、ModuleLoader 和 EngineBoot。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Boot 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Agent.java`: class Agent; 关键方法: main, premain, agentmain, init, readVersion。
- `agent/java/boot/src/main/java/com/baidu/openrasp/JarFileHelper.java`: class JarFileHelper; 关键方法: addJarToBootstrap, getLocalJarPath, getLocalJarParentPath。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Module.java`: interface Module; 关键方法: start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleContainer.java`: class ModuleContainer; 关键方法: ModuleContainer, start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleLoader.java`: class ModuleLoader; 关键方法: ModuleLoader, release, load, isCustomClassloader, isModularityJdk, setStartupOptionForJboss, setSystemProperty, appendPathAfterLoadJar。
### Java Agent Engine 相关文件
该模块在本章中提供直接证据。当前抽取到 10 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/EngineBoot.java`: class EngineBoot; 关键方法: start, release, deleteTmpDir, loadConfig, initTransformer。
- `agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java`: class HookHandler; 关键方法: initialValue, initialValue, initialValue, initialValue, initialValue, initialValue, disableCurrThreadHook, enableCurrThreadHook。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/Dependency.java`: class Dependency; 关键方法: Dependency, hashCode, equals, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyFinder.java`: class DependencyFinder; 关键方法: addJarPath, getDependencySet, loadDependencyFromJarFile, loadDependencyFromJar, loadDependencyFromPOM, readPomFromJarFile, loadDependencyFromManifest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyReport.java`: class DependencyReport; 关键方法: DependencyReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AnnotationScannerException.java`: class AnnotationScannerException; 关键方法: AnnotationScannerException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AttachRaspException.java`: class AttachRaspException; 关键方法: AttachRaspException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/ConfigLoadException.java`: class ConfigLoadException; 关键方法: ConfigLoadException, ConfigLoadException, ConfigLoadException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/SecurityException.java`: class SecurityException; 关键方法: SecurityException, SecurityException, getStackTrace。
- `agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java`: class CustomClassTransformer; 关键方法: CustomClassTransformer, release, retransform, addHook, addAnnotationHook, checkNecessaryHookType, isClassMatched, addLoader。
### 本章阅读策略
围绕「Java Agent 启动链路」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是进程入口, 后续排查启动问题应按 Agent 参数、Jar 加载、模块启动分层处理。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 引擎初始化
说明配置、日志、插件、Checker、Transformer、服务器探测的启动顺序。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
源码中的 EngineBoot.start() 顺序是: 先调用 Loader.load() 加载 V8 原生库, 失败则打印提示并停止启动; 之后执行 loadConfig(), 该步骤初始化 LogConfig, 并根据是否开启云控决定 syslog 管理或打印 RASP ID; 随后读取构建版本并写入 BuildRASPModel, 调用 JS.Initialize() 初始化 V8 worker、Logger、StackGetter、Context key 和插件来源, 再执行 CheckerManager.init(), 创建 CustomClassTransformer 并触发 retransform。云控入口打开时才安装 CrashReporter, 最后清理 jar_tmp 并输出初始化完成日志。
### 本章关键链路文件
这些文件是本章概念的直接源码落点, 建议优先阅读, 再展开到同模块其他文件。
- `agent/java/engine/src/main/java/com/baidu/openrasp/EngineBoot.java`: class EngineBoot; 关键方法: start, release, deleteTmpDir, loadConfig, initTransformer。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/js/JS.java`: class JS; 关键方法: Initialize, log, get, pluginLog, Dispose, Check, UpdatePlugin, UpdatePlugin。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckerManager.java`: class CheckerManager; 关键方法: init, release, check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java`: class CustomClassTransformer; 关键方法: CustomClassTransformer, release, retransform, addHook, addAnnotationHook, checkNecessaryHookType, isClassMatched, addLoader。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/utils/CloudUtils.java`: class CloudUtils; 关键方法: convertInputStreamToJsonString, getResponseGsonObject, deserialize, getMapGsonObject, deserialize, checkCloudControlEnter, checkResponse, getMapFromData。
### Java Agent Boot 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Agent.java`: class Agent; 关键方法: main, premain, agentmain, init, readVersion。
- `agent/java/boot/src/main/java/com/baidu/openrasp/JarFileHelper.java`: class JarFileHelper; 关键方法: addJarToBootstrap, getLocalJarPath, getLocalJarParentPath。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Module.java`: interface Module; 关键方法: start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleContainer.java`: class ModuleContainer; 关键方法: ModuleContainer, start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleLoader.java`: class ModuleLoader; 关键方法: ModuleLoader, release, load, isCustomClassloader, isModularityJdk, setStartupOptionForJboss, setSystemProperty, appendPathAfterLoadJar。
### Java Agent Engine 相关文件
该模块在本章中提供直接证据。当前抽取到 10 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java`: class HookHandler; 关键方法: initialValue, initialValue, initialValue, initialValue, initialValue, initialValue, disableCurrThreadHook, enableCurrThreadHook。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/Dependency.java`: class Dependency; 关键方法: Dependency, hashCode, equals, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyFinder.java`: class DependencyFinder; 关键方法: addJarPath, getDependencySet, loadDependencyFromJarFile, loadDependencyFromJar, loadDependencyFromPOM, readPomFromJarFile, loadDependencyFromManifest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyReport.java`: class DependencyReport; 关键方法: DependencyReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AnnotationScannerException.java`: class AnnotationScannerException; 关键方法: AnnotationScannerException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AttachRaspException.java`: class AttachRaspException; 关键方法: AttachRaspException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/ConfigLoadException.java`: class ConfigLoadException; 关键方法: ConfigLoadException, ConfigLoadException, ConfigLoadException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/SecurityException.java`: class SecurityException; 关键方法: SecurityException, SecurityException, getStackTrace。
### 云控通信 相关文件
该模块在本章中提供直接证据。当前抽取到 20 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`: class CloudHttp; 关键方法: commonRequest, logRequest, request, skipSSL, checkClientTrusted, checkServerTrusted, getAcceptedIssuers, verify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`: class CloudManager; 关键方法: init, stop。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`: class CloudTimerTask; 关键方法: CloudTimerTask, start, interrupt, stop, suspend, resume, run, getSleepTime。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`: class KeepAlive; 关键方法: KeepAlive, getSleepTime, execute, handleRaspNotFound, call, handleError, generateParameters, handleResponse。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`: class Register, interface RegisterCallback, class RegisterThread; 关键方法: Register, call, run, generateParameters。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`: interface Request; 关键方法: commonRequest, logRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`: class StatisticsReport; 关键方法: StatisticsReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`: class ThreadPool, class CustomThreadFactory; 关键方法: ThreadPool, getThreadPool, newThread。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`: class HttpAppender; 关键方法: HttpAppender, checkEntryConditions, append, createTask, run, mergeFromAppenderCache, getLogger, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`: class AppenderCache; 关键方法: setCache, clearCache, getCache。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`: enum AppenderMappedLogger; 关键方法: getLogger, getAppender, getTargetPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`: class CloudCacheModel, class ObjectHolder; 关键方法: CloudCacheModel, getPluginMD5, setPluginMD5, getRaspId, setRaspId, getPlugin, setPlugin, getPluginVersion。
### 配置系统 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/AlgorithmConfigUtil.java`: class AlgorithmConfigUtil; 关键方法: setLogRegexes, getRegexData, setSqlErrorCodes, getErrorsFromJson。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/Config.java`: class Config; 关键方法: Config, init, checkMajorConfig, loadConfigFromFile, loadConfigFromCloud, reloadConfig, addConfigFileMonitor, onFileCreate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigItem.java`: enum ConfigItem; 关键方法: setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigSetter.java`: class ConfigSetter; 关键方法: ConfigSetter, setValue, setDefaultValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/CustomResponseHtml.java`: class CustomResponseHtml; 关键方法: load, CustomResponseHtml, getInstance, getContent, setContent, updateContentFormFile, onFileCreate, onFileChange。
### 服务器探测 相关文件
该模块在本章中提供直接证据。当前抽取到 16 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/BESDetector.java`: class BESDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/DubboDetector.java`: class DubboDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossDetector.java`: class JBossDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossEAPDetector.java`: class JBossEAPDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JettyDetector.java`: class JettyDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/PasWebDetector.java`: class PasWebDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ResinDetector.java`: class ResinDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetector.java`: class ServerDetector; 关键方法: handleServer, isClassMatched, handleServerInfo, sendRegister, call, run, checkServerPolicy, logDetectError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetectorManager.java`: class ServerDetectorManager; 关键方法: ServerDetectorManager, getInstance, detectServer, isClassMatched。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/SpringbootDetector.java`: class SpringbootDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TomcatDetector.java`: class TomcatDetector; 关键方法: isClassMatched, handleServerInfo, isJboss。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TongWeb7Detector.java`: class TongWeb7Detector; 关键方法: isClassMatched, handleServerInfo。
### 本章阅读策略
围绕「引擎初始化」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是 EngineBoot 之后的初始化顺序, 后续应重点核对配置、日志、插件和 Transformer 的先后关系。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## Hook 注册机制
解释 HookAnnotation、AnnotationScanner、AbstractClassHook 和字节码增强。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
Hook 注册的关键链路是 CustomClassTransformer 构造函数注册 ClassFileTransformer, 随后 addAnnotationHook() 通过 AnnotationScanner 扫描 com.baidu.openrasp.hook 包下带 @HookAnnotation 的类, 实例化 AbstractClassHook 子类并加入 hooks 集合。类加载或 retransform 时, transform() 会按目标类匹配 Hook, 再由具体 hookMethod 用 Javassist 插入检测代码。HookHandler 负责运行时请求缓存、Hook 开关、线程重入保护和检测调用。
### 本章关键链路文件
这些文件是本章概念的直接源码落点, 建议优先阅读, 再展开到同模块其他文件。
- `agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java`: class CustomClassTransformer; 关键方法: CustomClassTransformer, release, retransform, addHook, addAnnotationHook, checkNecessaryHookType, isClassMatched, addLoader。
- `agent/java/engine/src/main/java/com/baidu/openrasp/tool/annotation/AnnotationScanner.java`: class AnnotationScanner; 关键方法: getClassWithAnnotation, findAndAddClass, accept。
- `agent/java/engine/src/main/java/com/baidu/openrasp/tool/annotation/HookAnnotation.java`: @interface HookAnnotation; 关键方法: 无公开方法签名。
- `agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java`: class HookHandler; 关键方法: initialValue, initialValue, initialValue, initialValue, initialValue, initialValue, disableCurrThreadHook, enableCurrThreadHook。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/AbstractClassHook.java`: class AbstractClassHook; 关键方法: isNecessary, isClassMatched, getType, hookMethod, transformClass, couldIgnore, isLoadedByBootstrapLoader, setLoadedByBootstrapLoader。
### Java Agent Hook 相关文件
该模块在本章中提供直接证据。当前抽取到 139 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DNSHook.java`: class DNSHook; 关键方法: getType, isClassMatched, hookMethod, checkDNSLookup。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DeserializationHook.java`: class DeserializationHook; 关键方法: getType, isClassMatched, hookMethod, checkDeserializationClass。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JNDIHook.java`: class JNDIHook; 关键方法: getType, isClassMatched, hookMethod, checkJNDILookup。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JspCompilationContextHook.java`: class JspCompilationContextHook; 关键方法: getType, isClassMatched, hookMethod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JstlImportHook.java`: class JstlImportHook; 关键方法: getType, isClassMatched, hookMethod, checkJstlImport。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/LogHook.java`: class LogHook; 关键方法: isClassMatched, getType, hookMethod, checkLogMessage, checkClassName。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/OgnlHook.java`: class OgnlHook; 关键方法: getType, isClassMatched, hookMethod, checkOgnlExpression。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/SocketHook.java`: class SocketHook; 关键方法: isClassMatched, getType, hookMethod, checkSocketHost。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/Struts2DispatcherHook.java`: class Struts2DispatcherHook; 关键方法: isClassMatched, hookMethod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/WebDAVCopyResourceHook.java`: class WebDAVCopyResourceHook; 关键方法: getType, isClassMatched, hookMethod, checkWebdavCopyResource。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/dubbo/DubboPreRequestHook.java`: class DubboPreRequestHook; 关键方法: DubboPreRequestHook, isClassMatched, getType, hookMethod。
### 请求/响应封装 相关文件
该模块在本章中提供直接证据。当前抽取到 7 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/AbstractRequest.java`: class AbstractRequest; 关键方法: AbstractRequest, AbstractRequest, AbstractRequest, AbstractRequest, isCanGetParameter, setCanGetParameter, setRequest, getRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/CoyoteRequest.java`: class CoyoteRequest; 关键方法: CoyoteRequest, mb2string, getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/DubboRequest.java`: class DubboRequest; 关键方法: DubboRequest, getParameterMap, getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/EmptyRequest.java`: class EmptyRequest; 关键方法: getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr, getRequestURI, getRequestURL。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/HttpServletRequest.java`: class HttpServletRequest; 关键方法: HttpServletRequest, HttpServletRequest, getLocalAddr, getMethod, getProtocol, getAuthType, getContentType, getContextPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/RequestFileItem.java`: class RequestFileItem; 关键方法: RequestFileItem, getName, getFilename。
- `agent/java/engine/src/main/java/com/baidu/openrasp/response/HttpServletResponse.java`: class HttpServletResponse; 关键方法: HttpServletResponse, getResponse, setHeader, setIntHeader, addHeader, getHeader, getCharacterEncoding, getContentType。
### 检测与插件 相关文件
该模块在本章中提供直接证据。当前抽取到 34 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AbstractChecker.java`: class AbstractChecker; 关键方法: AbstractChecker, AbstractChecker, check, addCheckEventListener, dispatchCheckEvent, isCanBlock, setCanBlock, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackCheckListener.java`: class AttackCheckListener; 关键方法: onCheckUpdate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackChecker.java`: class AttackChecker; 关键方法: AttackChecker, AttackChecker。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckParameter.java`: class CheckParameter, enum Type; 关键方法: getName, getChecker, getCode, toString, CheckParameter, CheckParameter, getParam, getType。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/Checker.java`: interface Checker; 关键方法: check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckerManager.java`: class CheckerManager; 关键方法: init, release, check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/ConfigurableChecker.java`: class ConfigurableChecker; 关键方法: getActionElement, getJsonObjectAsArray, getJsonObjectAsMap, getJsonObjectAsIntMap, getStringElement, getElement, getIntElement, logJsonError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/SqlResultChecker.java`: class SqlResultChecker; 关键方法: SqlResultChecker, SqlResultChecker, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/XssChecker.java`: class XssChecker; 关键方法: checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/LogChecker.java`: class LogChecker; 关键方法: LogChecker, checkParam, maskSensitiveData, stringify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/MongoConnectionChecker.java`: class MongoConnectionChecker; 关键方法: MongoConnectionChecker, checkPassword, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/PolicyCheckListener.java`: class PolicyCheckListener; 关键方法: onCheckUpdate。
### 本章阅读策略
围绕「Hook 注册机制」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是插桩注册, 后续修改 Hook 时应同步核对注解、目标类和统一处理器。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 请求生命周期
说明请求对象进入、ThreadLocal 缓存、检测、阻断响应和清理。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Boot 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Agent.java`: class Agent; 关键方法: main, premain, agentmain, init, readVersion。
- `agent/java/boot/src/main/java/com/baidu/openrasp/JarFileHelper.java`: class JarFileHelper; 关键方法: addJarToBootstrap, getLocalJarPath, getLocalJarParentPath。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Module.java`: interface Module; 关键方法: start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleContainer.java`: class ModuleContainer; 关键方法: ModuleContainer, start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleLoader.java`: class ModuleLoader; 关键方法: ModuleLoader, release, load, isCustomClassloader, isModularityJdk, setStartupOptionForJboss, setSystemProperty, appendPathAfterLoadJar。
### Java Agent Engine 相关文件
该模块在本章中提供直接证据。当前抽取到 10 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/EngineBoot.java`: class EngineBoot; 关键方法: start, release, deleteTmpDir, loadConfig, initTransformer。
- `agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java`: class HookHandler; 关键方法: initialValue, initialValue, initialValue, initialValue, initialValue, initialValue, disableCurrThreadHook, enableCurrThreadHook。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/Dependency.java`: class Dependency; 关键方法: Dependency, hashCode, equals, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyFinder.java`: class DependencyFinder; 关键方法: addJarPath, getDependencySet, loadDependencyFromJarFile, loadDependencyFromJar, loadDependencyFromPOM, readPomFromJarFile, loadDependencyFromManifest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyReport.java`: class DependencyReport; 关键方法: DependencyReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AnnotationScannerException.java`: class AnnotationScannerException; 关键方法: AnnotationScannerException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AttachRaspException.java`: class AttachRaspException; 关键方法: AttachRaspException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/ConfigLoadException.java`: class ConfigLoadException; 关键方法: ConfigLoadException, ConfigLoadException, ConfigLoadException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/SecurityException.java`: class SecurityException; 关键方法: SecurityException, SecurityException, getStackTrace。
- `agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java`: class CustomClassTransformer; 关键方法: CustomClassTransformer, release, retransform, addHook, addAnnotationHook, checkNecessaryHookType, isClassMatched, addLoader。
### 云控通信 相关文件
该模块在本章中提供直接证据。当前抽取到 20 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`: class CloudHttp; 关键方法: commonRequest, logRequest, request, skipSSL, checkClientTrusted, checkServerTrusted, getAcceptedIssuers, verify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`: class CloudManager; 关键方法: init, stop。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`: class CloudTimerTask; 关键方法: CloudTimerTask, start, interrupt, stop, suspend, resume, run, getSleepTime。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`: class KeepAlive; 关键方法: KeepAlive, getSleepTime, execute, handleRaspNotFound, call, handleError, generateParameters, handleResponse。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`: class Register, interface RegisterCallback, class RegisterThread; 关键方法: Register, call, run, generateParameters。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`: interface Request; 关键方法: commonRequest, logRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`: class StatisticsReport; 关键方法: StatisticsReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`: class ThreadPool, class CustomThreadFactory; 关键方法: ThreadPool, getThreadPool, newThread。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`: class HttpAppender; 关键方法: HttpAppender, checkEntryConditions, append, createTask, run, mergeFromAppenderCache, getLogger, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`: class AppenderCache; 关键方法: setCache, clearCache, getCache。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`: enum AppenderMappedLogger; 关键方法: getLogger, getAppender, getTargetPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`: class CloudCacheModel, class ObjectHolder; 关键方法: CloudCacheModel, getPluginMD5, setPluginMD5, getRaspId, setRaspId, getPlugin, setPlugin, getPluginVersion。
### 配置系统 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/AlgorithmConfigUtil.java`: class AlgorithmConfigUtil; 关键方法: setLogRegexes, getRegexData, setSqlErrorCodes, getErrorsFromJson。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/Config.java`: class Config; 关键方法: Config, init, checkMajorConfig, loadConfigFromFile, loadConfigFromCloud, reloadConfig, addConfigFileMonitor, onFileCreate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigItem.java`: enum ConfigItem; 关键方法: setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigSetter.java`: class ConfigSetter; 关键方法: ConfigSetter, setValue, setDefaultValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/CustomResponseHtml.java`: class CustomResponseHtml; 关键方法: load, CustomResponseHtml, getInstance, getContent, setContent, updateContentFormFile, onFileCreate, onFileChange。
### 服务器探测 相关文件
该模块在本章中提供直接证据。当前抽取到 16 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/BESDetector.java`: class BESDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/DubboDetector.java`: class DubboDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossDetector.java`: class JBossDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossEAPDetector.java`: class JBossEAPDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JettyDetector.java`: class JettyDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/PasWebDetector.java`: class PasWebDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ResinDetector.java`: class ResinDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetector.java`: class ServerDetector; 关键方法: handleServer, isClassMatched, handleServerInfo, sendRegister, call, run, checkServerPolicy, logDetectError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetectorManager.java`: class ServerDetectorManager; 关键方法: ServerDetectorManager, getInstance, detectServer, isClassMatched。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/SpringbootDetector.java`: class SpringbootDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TomcatDetector.java`: class TomcatDetector; 关键方法: isClassMatched, handleServerInfo, isJboss。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TongWeb7Detector.java`: class TongWeb7Detector; 关键方法: isClassMatched, handleServerInfo。
### 本章阅读策略
围绕「请求生命周期」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是请求上下文, 后续应重点跟踪 ThreadLocal、请求对象和响应清理。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## SQL 与数据库 Hook
说明 SQL、SQL 异常、MongoDB 等数据库相关检查点。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Hook 相关文件
该模块在本章中提供直接证据。当前抽取到 139 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/AbstractClassHook.java`: class AbstractClassHook; 关键方法: isNecessary, isClassMatched, getType, hookMethod, transformClass, couldIgnore, isLoadedByBootstrapLoader, setLoadedByBootstrapLoader。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DNSHook.java`: class DNSHook; 关键方法: getType, isClassMatched, hookMethod, checkDNSLookup。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DeserializationHook.java`: class DeserializationHook; 关键方法: getType, isClassMatched, hookMethod, checkDeserializationClass。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JNDIHook.java`: class JNDIHook; 关键方法: getType, isClassMatched, hookMethod, checkJNDILookup。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JspCompilationContextHook.java`: class JspCompilationContextHook; 关键方法: getType, isClassMatched, hookMethod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JstlImportHook.java`: class JstlImportHook; 关键方法: getType, isClassMatched, hookMethod, checkJstlImport。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/LogHook.java`: class LogHook; 关键方法: isClassMatched, getType, hookMethod, checkLogMessage, checkClassName。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/OgnlHook.java`: class OgnlHook; 关键方法: getType, isClassMatched, hookMethod, checkOgnlExpression。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/SocketHook.java`: class SocketHook; 关键方法: isClassMatched, getType, hookMethod, checkSocketHost。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/Struts2DispatcherHook.java`: class Struts2DispatcherHook; 关键方法: isClassMatched, hookMethod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/WebDAVCopyResourceHook.java`: class WebDAVCopyResourceHook; 关键方法: getType, isClassMatched, hookMethod, checkWebdavCopyResource。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/dubbo/DubboPreRequestHook.java`: class DubboPreRequestHook; 关键方法: DubboPreRequestHook, isClassMatched, getType, hookMethod。
### 请求/响应封装 相关文件
该模块在本章中提供直接证据。当前抽取到 7 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/AbstractRequest.java`: class AbstractRequest; 关键方法: AbstractRequest, AbstractRequest, AbstractRequest, AbstractRequest, isCanGetParameter, setCanGetParameter, setRequest, getRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/CoyoteRequest.java`: class CoyoteRequest; 关键方法: CoyoteRequest, mb2string, getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/DubboRequest.java`: class DubboRequest; 关键方法: DubboRequest, getParameterMap, getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/EmptyRequest.java`: class EmptyRequest; 关键方法: getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr, getRequestURI, getRequestURL。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/HttpServletRequest.java`: class HttpServletRequest; 关键方法: HttpServletRequest, HttpServletRequest, getLocalAddr, getMethod, getProtocol, getAuthType, getContentType, getContextPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/RequestFileItem.java`: class RequestFileItem; 关键方法: RequestFileItem, getName, getFilename。
- `agent/java/engine/src/main/java/com/baidu/openrasp/response/HttpServletResponse.java`: class HttpServletResponse; 关键方法: HttpServletResponse, getResponse, setHeader, setIntHeader, addHeader, getHeader, getCharacterEncoding, getContentType。
### 检测与插件 相关文件
该模块在本章中提供直接证据。当前抽取到 34 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AbstractChecker.java`: class AbstractChecker; 关键方法: AbstractChecker, AbstractChecker, check, addCheckEventListener, dispatchCheckEvent, isCanBlock, setCanBlock, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackCheckListener.java`: class AttackCheckListener; 关键方法: onCheckUpdate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackChecker.java`: class AttackChecker; 关键方法: AttackChecker, AttackChecker。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckParameter.java`: class CheckParameter, enum Type; 关键方法: getName, getChecker, getCode, toString, CheckParameter, CheckParameter, getParam, getType。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/Checker.java`: interface Checker; 关键方法: check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckerManager.java`: class CheckerManager; 关键方法: init, release, check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/ConfigurableChecker.java`: class ConfigurableChecker; 关键方法: getActionElement, getJsonObjectAsArray, getJsonObjectAsMap, getJsonObjectAsIntMap, getStringElement, getElement, getIntElement, logJsonError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/SqlResultChecker.java`: class SqlResultChecker; 关键方法: SqlResultChecker, SqlResultChecker, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/XssChecker.java`: class XssChecker; 关键方法: checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/LogChecker.java`: class LogChecker; 关键方法: LogChecker, checkParam, maskSensitiveData, stringify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/MongoConnectionChecker.java`: class MongoConnectionChecker; 关键方法: MongoConnectionChecker, checkPassword, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/PolicyCheckListener.java`: class PolicyCheckListener; 关键方法: onCheckUpdate。
### 本章阅读策略
围绕「SQL 与数据库 Hook」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是数据库事件, 后续应同时核对 SQL 文本、异常、驱动版本和插件算法。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 文件与目录 Hook
说明读写文件、上传、重命名、删除、目录列表等检查点。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Hook 相关文件
该模块在本章中提供直接证据。当前抽取到 139 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/AbstractClassHook.java`: class AbstractClassHook; 关键方法: isNecessary, isClassMatched, getType, hookMethod, transformClass, couldIgnore, isLoadedByBootstrapLoader, setLoadedByBootstrapLoader。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DNSHook.java`: class DNSHook; 关键方法: getType, isClassMatched, hookMethod, checkDNSLookup。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DeserializationHook.java`: class DeserializationHook; 关键方法: getType, isClassMatched, hookMethod, checkDeserializationClass。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JNDIHook.java`: class JNDIHook; 关键方法: getType, isClassMatched, hookMethod, checkJNDILookup。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JspCompilationContextHook.java`: class JspCompilationContextHook; 关键方法: getType, isClassMatched, hookMethod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JstlImportHook.java`: class JstlImportHook; 关键方法: getType, isClassMatched, hookMethod, checkJstlImport。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/LogHook.java`: class LogHook; 关键方法: isClassMatched, getType, hookMethod, checkLogMessage, checkClassName。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/OgnlHook.java`: class OgnlHook; 关键方法: getType, isClassMatched, hookMethod, checkOgnlExpression。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/SocketHook.java`: class SocketHook; 关键方法: isClassMatched, getType, hookMethod, checkSocketHost。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/Struts2DispatcherHook.java`: class Struts2DispatcherHook; 关键方法: isClassMatched, hookMethod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/WebDAVCopyResourceHook.java`: class WebDAVCopyResourceHook; 关键方法: getType, isClassMatched, hookMethod, checkWebdavCopyResource。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/dubbo/DubboPreRequestHook.java`: class DubboPreRequestHook; 关键方法: DubboPreRequestHook, isClassMatched, getType, hookMethod。
### 请求/响应封装 相关文件
该模块在本章中提供直接证据。当前抽取到 7 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/AbstractRequest.java`: class AbstractRequest; 关键方法: AbstractRequest, AbstractRequest, AbstractRequest, AbstractRequest, isCanGetParameter, setCanGetParameter, setRequest, getRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/CoyoteRequest.java`: class CoyoteRequest; 关键方法: CoyoteRequest, mb2string, getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/DubboRequest.java`: class DubboRequest; 关键方法: DubboRequest, getParameterMap, getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/EmptyRequest.java`: class EmptyRequest; 关键方法: getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr, getRequestURI, getRequestURL。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/HttpServletRequest.java`: class HttpServletRequest; 关键方法: HttpServletRequest, HttpServletRequest, getLocalAddr, getMethod, getProtocol, getAuthType, getContentType, getContextPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/RequestFileItem.java`: class RequestFileItem; 关键方法: RequestFileItem, getName, getFilename。
- `agent/java/engine/src/main/java/com/baidu/openrasp/response/HttpServletResponse.java`: class HttpServletResponse; 关键方法: HttpServletResponse, getResponse, setHeader, setIntHeader, addHeader, getHeader, getCharacterEncoding, getContentType。
### 检测与插件 相关文件
该模块在本章中提供直接证据。当前抽取到 34 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AbstractChecker.java`: class AbstractChecker; 关键方法: AbstractChecker, AbstractChecker, check, addCheckEventListener, dispatchCheckEvent, isCanBlock, setCanBlock, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackCheckListener.java`: class AttackCheckListener; 关键方法: onCheckUpdate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackChecker.java`: class AttackChecker; 关键方法: AttackChecker, AttackChecker。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckParameter.java`: class CheckParameter, enum Type; 关键方法: getName, getChecker, getCode, toString, CheckParameter, CheckParameter, getParam, getType。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/Checker.java`: interface Checker; 关键方法: check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckerManager.java`: class CheckerManager; 关键方法: init, release, check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/ConfigurableChecker.java`: class ConfigurableChecker; 关键方法: getActionElement, getJsonObjectAsArray, getJsonObjectAsMap, getJsonObjectAsIntMap, getStringElement, getElement, getIntElement, logJsonError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/SqlResultChecker.java`: class SqlResultChecker; 关键方法: SqlResultChecker, SqlResultChecker, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/XssChecker.java`: class XssChecker; 关键方法: checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/LogChecker.java`: class LogChecker; 关键方法: LogChecker, checkParam, maskSensitiveData, stringify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/MongoConnectionChecker.java`: class MongoConnectionChecker; 关键方法: MongoConnectionChecker, checkPassword, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/PolicyCheckListener.java`: class PolicyCheckListener; 关键方法: onCheckUpdate。
### 本章阅读策略
围绕「文件与目录 Hook」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是文件副作用, 后续应区分上传、读写、删除、重命名和目录枚举。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## SSRF 与网络 Hook
说明 URLConnection、HTTP Client、OkHttp、重定向和 WebLogic UDDI。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Hook 相关文件
该模块在本章中提供直接证据。当前抽取到 139 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/AbstractClassHook.java`: class AbstractClassHook; 关键方法: isNecessary, isClassMatched, getType, hookMethod, transformClass, couldIgnore, isLoadedByBootstrapLoader, setLoadedByBootstrapLoader。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DNSHook.java`: class DNSHook; 关键方法: getType, isClassMatched, hookMethod, checkDNSLookup。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DeserializationHook.java`: class DeserializationHook; 关键方法: getType, isClassMatched, hookMethod, checkDeserializationClass。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JNDIHook.java`: class JNDIHook; 关键方法: getType, isClassMatched, hookMethod, checkJNDILookup。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JspCompilationContextHook.java`: class JspCompilationContextHook; 关键方法: getType, isClassMatched, hookMethod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JstlImportHook.java`: class JstlImportHook; 关键方法: getType, isClassMatched, hookMethod, checkJstlImport。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/LogHook.java`: class LogHook; 关键方法: isClassMatched, getType, hookMethod, checkLogMessage, checkClassName。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/OgnlHook.java`: class OgnlHook; 关键方法: getType, isClassMatched, hookMethod, checkOgnlExpression。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/SocketHook.java`: class SocketHook; 关键方法: isClassMatched, getType, hookMethod, checkSocketHost。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/Struts2DispatcherHook.java`: class Struts2DispatcherHook; 关键方法: isClassMatched, hookMethod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/WebDAVCopyResourceHook.java`: class WebDAVCopyResourceHook; 关键方法: getType, isClassMatched, hookMethod, checkWebdavCopyResource。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/dubbo/DubboPreRequestHook.java`: class DubboPreRequestHook; 关键方法: DubboPreRequestHook, isClassMatched, getType, hookMethod。
### 请求/响应封装 相关文件
该模块在本章中提供直接证据。当前抽取到 7 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/AbstractRequest.java`: class AbstractRequest; 关键方法: AbstractRequest, AbstractRequest, AbstractRequest, AbstractRequest, isCanGetParameter, setCanGetParameter, setRequest, getRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/CoyoteRequest.java`: class CoyoteRequest; 关键方法: CoyoteRequest, mb2string, getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/DubboRequest.java`: class DubboRequest; 关键方法: DubboRequest, getParameterMap, getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/EmptyRequest.java`: class EmptyRequest; 关键方法: getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr, getRequestURI, getRequestURL。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/HttpServletRequest.java`: class HttpServletRequest; 关键方法: HttpServletRequest, HttpServletRequest, getLocalAddr, getMethod, getProtocol, getAuthType, getContentType, getContextPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/RequestFileItem.java`: class RequestFileItem; 关键方法: RequestFileItem, getName, getFilename。
- `agent/java/engine/src/main/java/com/baidu/openrasp/response/HttpServletResponse.java`: class HttpServletResponse; 关键方法: HttpServletResponse, getResponse, setHeader, setIntHeader, addHeader, getHeader, getCharacterEncoding, getContentType。
### 检测与插件 相关文件
该模块在本章中提供直接证据。当前抽取到 34 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AbstractChecker.java`: class AbstractChecker; 关键方法: AbstractChecker, AbstractChecker, check, addCheckEventListener, dispatchCheckEvent, isCanBlock, setCanBlock, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackCheckListener.java`: class AttackCheckListener; 关键方法: onCheckUpdate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackChecker.java`: class AttackChecker; 关键方法: AttackChecker, AttackChecker。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckParameter.java`: class CheckParameter, enum Type; 关键方法: getName, getChecker, getCode, toString, CheckParameter, CheckParameter, getParam, getType。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/Checker.java`: interface Checker; 关键方法: check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckerManager.java`: class CheckerManager; 关键方法: init, release, check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/ConfigurableChecker.java`: class ConfigurableChecker; 关键方法: getActionElement, getJsonObjectAsArray, getJsonObjectAsMap, getJsonObjectAsIntMap, getStringElement, getElement, getIntElement, logJsonError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/SqlResultChecker.java`: class SqlResultChecker; 关键方法: SqlResultChecker, SqlResultChecker, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/XssChecker.java`: class XssChecker; 关键方法: checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/LogChecker.java`: class LogChecker; 关键方法: LogChecker, checkParam, maskSensitiveData, stringify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/MongoConnectionChecker.java`: class MongoConnectionChecker; 关键方法: MongoConnectionChecker, checkPassword, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/PolicyCheckListener.java`: class PolicyCheckListener; 关键方法: onCheckUpdate。
### 本章阅读策略
围绕「SSRF 与网络 Hook」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是外联请求, 后续应把 URL、重定向、客户端库和检测参数放在一起看。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## XXE、JNDI、DNS 与反序列化
说明非 HTTP 参数类高危入口如何映射到检测事件。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Boot 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Agent.java`: class Agent; 关键方法: main, premain, agentmain, init, readVersion。
- `agent/java/boot/src/main/java/com/baidu/openrasp/JarFileHelper.java`: class JarFileHelper; 关键方法: addJarToBootstrap, getLocalJarPath, getLocalJarParentPath。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Module.java`: interface Module; 关键方法: start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleContainer.java`: class ModuleContainer; 关键方法: ModuleContainer, start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleLoader.java`: class ModuleLoader; 关键方法: ModuleLoader, release, load, isCustomClassloader, isModularityJdk, setStartupOptionForJboss, setSystemProperty, appendPathAfterLoadJar。
### Java Agent Engine 相关文件
该模块在本章中提供直接证据。当前抽取到 10 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/EngineBoot.java`: class EngineBoot; 关键方法: start, release, deleteTmpDir, loadConfig, initTransformer。
- `agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java`: class HookHandler; 关键方法: initialValue, initialValue, initialValue, initialValue, initialValue, initialValue, disableCurrThreadHook, enableCurrThreadHook。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/Dependency.java`: class Dependency; 关键方法: Dependency, hashCode, equals, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyFinder.java`: class DependencyFinder; 关键方法: addJarPath, getDependencySet, loadDependencyFromJarFile, loadDependencyFromJar, loadDependencyFromPOM, readPomFromJarFile, loadDependencyFromManifest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyReport.java`: class DependencyReport; 关键方法: DependencyReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AnnotationScannerException.java`: class AnnotationScannerException; 关键方法: AnnotationScannerException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AttachRaspException.java`: class AttachRaspException; 关键方法: AttachRaspException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/ConfigLoadException.java`: class ConfigLoadException; 关键方法: ConfigLoadException, ConfigLoadException, ConfigLoadException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/SecurityException.java`: class SecurityException; 关键方法: SecurityException, SecurityException, getStackTrace。
- `agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java`: class CustomClassTransformer; 关键方法: CustomClassTransformer, release, retransform, addHook, addAnnotationHook, checkNecessaryHookType, isClassMatched, addLoader。
### 云控通信 相关文件
该模块在本章中提供直接证据。当前抽取到 20 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`: class CloudHttp; 关键方法: commonRequest, logRequest, request, skipSSL, checkClientTrusted, checkServerTrusted, getAcceptedIssuers, verify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`: class CloudManager; 关键方法: init, stop。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`: class CloudTimerTask; 关键方法: CloudTimerTask, start, interrupt, stop, suspend, resume, run, getSleepTime。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`: class KeepAlive; 关键方法: KeepAlive, getSleepTime, execute, handleRaspNotFound, call, handleError, generateParameters, handleResponse。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`: class Register, interface RegisterCallback, class RegisterThread; 关键方法: Register, call, run, generateParameters。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`: interface Request; 关键方法: commonRequest, logRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`: class StatisticsReport; 关键方法: StatisticsReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`: class ThreadPool, class CustomThreadFactory; 关键方法: ThreadPool, getThreadPool, newThread。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`: class HttpAppender; 关键方法: HttpAppender, checkEntryConditions, append, createTask, run, mergeFromAppenderCache, getLogger, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`: class AppenderCache; 关键方法: setCache, clearCache, getCache。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`: enum AppenderMappedLogger; 关键方法: getLogger, getAppender, getTargetPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`: class CloudCacheModel, class ObjectHolder; 关键方法: CloudCacheModel, getPluginMD5, setPluginMD5, getRaspId, setRaspId, getPlugin, setPlugin, getPluginVersion。
### 配置系统 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/AlgorithmConfigUtil.java`: class AlgorithmConfigUtil; 关键方法: setLogRegexes, getRegexData, setSqlErrorCodes, getErrorsFromJson。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/Config.java`: class Config; 关键方法: Config, init, checkMajorConfig, loadConfigFromFile, loadConfigFromCloud, reloadConfig, addConfigFileMonitor, onFileCreate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigItem.java`: enum ConfigItem; 关键方法: setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigSetter.java`: class ConfigSetter; 关键方法: ConfigSetter, setValue, setDefaultValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/CustomResponseHtml.java`: class CustomResponseHtml; 关键方法: load, CustomResponseHtml, getInstance, getContent, setContent, updateContentFormFile, onFileCreate, onFileChange。
### 服务器探测 相关文件
该模块在本章中提供直接证据。当前抽取到 16 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/BESDetector.java`: class BESDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/DubboDetector.java`: class DubboDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossDetector.java`: class JBossDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossEAPDetector.java`: class JBossEAPDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JettyDetector.java`: class JettyDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/PasWebDetector.java`: class PasWebDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ResinDetector.java`: class ResinDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetector.java`: class ServerDetector; 关键方法: handleServer, isClassMatched, handleServerInfo, sendRegister, call, run, checkServerPolicy, logDetectError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetectorManager.java`: class ServerDetectorManager; 关键方法: ServerDetectorManager, getInstance, detectServer, isClassMatched。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/SpringbootDetector.java`: class SpringbootDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TomcatDetector.java`: class TomcatDetector; 关键方法: isClassMatched, handleServerInfo, isJboss。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TongWeb7Detector.java`: class TongWeb7Detector; 关键方法: isClassMatched, handleServerInfo。
### 本章阅读策略
围绕「XXE、JNDI、DNS 与反序列化」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是非 HTTP 参数入口, 后续应关注调用栈和危险对象如何进入检测事件。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 服务器容器 Hook
说明 Tomcat、Jetty、JBoss、WebLogic、WebSphere、Resin、Undertow、TongWeb、BES、PasWeb。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Hook 相关文件
该模块在本章中提供直接证据。当前抽取到 139 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/AbstractClassHook.java`: class AbstractClassHook; 关键方法: isNecessary, isClassMatched, getType, hookMethod, transformClass, couldIgnore, isLoadedByBootstrapLoader, setLoadedByBootstrapLoader。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DNSHook.java`: class DNSHook; 关键方法: getType, isClassMatched, hookMethod, checkDNSLookup。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DeserializationHook.java`: class DeserializationHook; 关键方法: getType, isClassMatched, hookMethod, checkDeserializationClass。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JNDIHook.java`: class JNDIHook; 关键方法: getType, isClassMatched, hookMethod, checkJNDILookup。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JspCompilationContextHook.java`: class JspCompilationContextHook; 关键方法: getType, isClassMatched, hookMethod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JstlImportHook.java`: class JstlImportHook; 关键方法: getType, isClassMatched, hookMethod, checkJstlImport。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/LogHook.java`: class LogHook; 关键方法: isClassMatched, getType, hookMethod, checkLogMessage, checkClassName。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/OgnlHook.java`: class OgnlHook; 关键方法: getType, isClassMatched, hookMethod, checkOgnlExpression。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/SocketHook.java`: class SocketHook; 关键方法: isClassMatched, getType, hookMethod, checkSocketHost。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/Struts2DispatcherHook.java`: class Struts2DispatcherHook; 关键方法: isClassMatched, hookMethod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/WebDAVCopyResourceHook.java`: class WebDAVCopyResourceHook; 关键方法: getType, isClassMatched, hookMethod, checkWebdavCopyResource。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/dubbo/DubboPreRequestHook.java`: class DubboPreRequestHook; 关键方法: DubboPreRequestHook, isClassMatched, getType, hookMethod。
### 请求/响应封装 相关文件
该模块在本章中提供直接证据。当前抽取到 7 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/AbstractRequest.java`: class AbstractRequest; 关键方法: AbstractRequest, AbstractRequest, AbstractRequest, AbstractRequest, isCanGetParameter, setCanGetParameter, setRequest, getRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/CoyoteRequest.java`: class CoyoteRequest; 关键方法: CoyoteRequest, mb2string, getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/DubboRequest.java`: class DubboRequest; 关键方法: DubboRequest, getParameterMap, getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/EmptyRequest.java`: class EmptyRequest; 关键方法: getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr, getRequestURI, getRequestURL。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/HttpServletRequest.java`: class HttpServletRequest; 关键方法: HttpServletRequest, HttpServletRequest, getLocalAddr, getMethod, getProtocol, getAuthType, getContentType, getContextPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/RequestFileItem.java`: class RequestFileItem; 关键方法: RequestFileItem, getName, getFilename。
- `agent/java/engine/src/main/java/com/baidu/openrasp/response/HttpServletResponse.java`: class HttpServletResponse; 关键方法: HttpServletResponse, getResponse, setHeader, setIntHeader, addHeader, getHeader, getCharacterEncoding, getContentType。
### 检测与插件 相关文件
该模块在本章中提供直接证据。当前抽取到 34 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AbstractChecker.java`: class AbstractChecker; 关键方法: AbstractChecker, AbstractChecker, check, addCheckEventListener, dispatchCheckEvent, isCanBlock, setCanBlock, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackCheckListener.java`: class AttackCheckListener; 关键方法: onCheckUpdate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackChecker.java`: class AttackChecker; 关键方法: AttackChecker, AttackChecker。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckParameter.java`: class CheckParameter, enum Type; 关键方法: getName, getChecker, getCode, toString, CheckParameter, CheckParameter, getParam, getType。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/Checker.java`: interface Checker; 关键方法: check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckerManager.java`: class CheckerManager; 关键方法: init, release, check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/ConfigurableChecker.java`: class ConfigurableChecker; 关键方法: getActionElement, getJsonObjectAsArray, getJsonObjectAsMap, getJsonObjectAsIntMap, getStringElement, getElement, getIntElement, logJsonError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/SqlResultChecker.java`: class SqlResultChecker; 关键方法: SqlResultChecker, SqlResultChecker, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/XssChecker.java`: class XssChecker; 关键方法: checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/LogChecker.java`: class LogChecker; 关键方法: LogChecker, checkParam, maskSensitiveData, stringify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/MongoConnectionChecker.java`: class MongoConnectionChecker; 关键方法: MongoConnectionChecker, checkPassword, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/PolicyCheckListener.java`: class PolicyCheckListener; 关键方法: onCheckUpdate。
### 本章阅读策略
围绕「服务器容器 Hook」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是容器兼容, 后续应按服务器版本和目标类差异逐个核对。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## Dubbo 与框架入口
说明 RPC 请求入口、Spring Boot/JSP 集成测试和请求上下文差异。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Hook 相关文件
该模块在本章中提供直接证据。当前抽取到 139 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/AbstractClassHook.java`: class AbstractClassHook; 关键方法: isNecessary, isClassMatched, getType, hookMethod, transformClass, couldIgnore, isLoadedByBootstrapLoader, setLoadedByBootstrapLoader。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DNSHook.java`: class DNSHook; 关键方法: getType, isClassMatched, hookMethod, checkDNSLookup。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DeserializationHook.java`: class DeserializationHook; 关键方法: getType, isClassMatched, hookMethod, checkDeserializationClass。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JNDIHook.java`: class JNDIHook; 关键方法: getType, isClassMatched, hookMethod, checkJNDILookup。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JspCompilationContextHook.java`: class JspCompilationContextHook; 关键方法: getType, isClassMatched, hookMethod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JstlImportHook.java`: class JstlImportHook; 关键方法: getType, isClassMatched, hookMethod, checkJstlImport。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/LogHook.java`: class LogHook; 关键方法: isClassMatched, getType, hookMethod, checkLogMessage, checkClassName。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/OgnlHook.java`: class OgnlHook; 关键方法: getType, isClassMatched, hookMethod, checkOgnlExpression。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/SocketHook.java`: class SocketHook; 关键方法: isClassMatched, getType, hookMethod, checkSocketHost。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/Struts2DispatcherHook.java`: class Struts2DispatcherHook; 关键方法: isClassMatched, hookMethod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/WebDAVCopyResourceHook.java`: class WebDAVCopyResourceHook; 关键方法: getType, isClassMatched, hookMethod, checkWebdavCopyResource。
- `agent/java/engine/src/main/java/com/baidu/openrasp/hook/dubbo/DubboPreRequestHook.java`: class DubboPreRequestHook; 关键方法: DubboPreRequestHook, isClassMatched, getType, hookMethod。
### 请求/响应封装 相关文件
该模块在本章中提供直接证据。当前抽取到 7 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/AbstractRequest.java`: class AbstractRequest; 关键方法: AbstractRequest, AbstractRequest, AbstractRequest, AbstractRequest, isCanGetParameter, setCanGetParameter, setRequest, getRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/CoyoteRequest.java`: class CoyoteRequest; 关键方法: CoyoteRequest, mb2string, getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/DubboRequest.java`: class DubboRequest; 关键方法: DubboRequest, getParameterMap, getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/EmptyRequest.java`: class EmptyRequest; 关键方法: getLocalAddr, getMethod, getProtocol, getAuthType, getContextPath, getRemoteAddr, getRequestURI, getRequestURL。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/HttpServletRequest.java`: class HttpServletRequest; 关键方法: HttpServletRequest, HttpServletRequest, getLocalAddr, getMethod, getProtocol, getAuthType, getContentType, getContextPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/request/RequestFileItem.java`: class RequestFileItem; 关键方法: RequestFileItem, getName, getFilename。
- `agent/java/engine/src/main/java/com/baidu/openrasp/response/HttpServletResponse.java`: class HttpServletResponse; 关键方法: HttpServletResponse, getResponse, setHeader, setIntHeader, addHeader, getHeader, getCharacterEncoding, getContentType。
### 检测与插件 相关文件
该模块在本章中提供直接证据。当前抽取到 34 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AbstractChecker.java`: class AbstractChecker; 关键方法: AbstractChecker, AbstractChecker, check, addCheckEventListener, dispatchCheckEvent, isCanBlock, setCanBlock, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackCheckListener.java`: class AttackCheckListener; 关键方法: onCheckUpdate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackChecker.java`: class AttackChecker; 关键方法: AttackChecker, AttackChecker。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckParameter.java`: class CheckParameter, enum Type; 关键方法: getName, getChecker, getCode, toString, CheckParameter, CheckParameter, getParam, getType。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/Checker.java`: interface Checker; 关键方法: check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckerManager.java`: class CheckerManager; 关键方法: init, release, check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/ConfigurableChecker.java`: class ConfigurableChecker; 关键方法: getActionElement, getJsonObjectAsArray, getJsonObjectAsMap, getJsonObjectAsIntMap, getStringElement, getElement, getIntElement, logJsonError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/SqlResultChecker.java`: class SqlResultChecker; 关键方法: SqlResultChecker, SqlResultChecker, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/XssChecker.java`: class XssChecker; 关键方法: checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/LogChecker.java`: class LogChecker; 关键方法: LogChecker, checkParam, maskSensitiveData, stringify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/MongoConnectionChecker.java`: class MongoConnectionChecker; 关键方法: MongoConnectionChecker, checkPassword, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/PolicyCheckListener.java`: class PolicyCheckListener; 关键方法: onCheckUpdate。
### 本章阅读策略
围绕「Dubbo 与框架入口」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是 RPC 与框架入口, 后续应区分 HTTP 请求上下文和 Dubbo 调用上下文。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 检测体系
说明 CheckParameter、CheckerManager、本地 Checker、策略 Checker 和 V8 Checker。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
运行时检测主链路可以按 HookHandler -> CheckerManager -> Checker -> EventInfo 理解。V8 路径中, V8AttackChecker.checkParam() 调用 JS.Check(), JS.Check() 将 CheckParameter 参数序列化, 构造插件 Context, 再调用 V8.Check(type, params, size, context, timeout)。返回结果会解析成 AttackInfo 或 EventInfo, 再进入告警、日志和阻断逻辑。本地 Checker 与策略 Checker 是补充路径, 不应替代 V8 插件主链路阅读。
### 本章关键链路文件
这些文件是本章概念的直接源码落点, 建议优先阅读, 再展开到同模块其他文件。
- `agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java`: class HookHandler; 关键方法: initialValue, initialValue, initialValue, initialValue, initialValue, initialValue, disableCurrThreadHook, enableCurrThreadHook。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckerManager.java`: class CheckerManager; 关键方法: init, release, check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/v8/V8AttackChecker.java`: class V8AttackChecker; 关键方法: V8AttackChecker, V8AttackChecker, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/js/JS.java`: class JS; 关键方法: Initialize, log, get, pluginLog, Dispose, Check, UpdatePlugin, UpdatePlugin。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/V8.java`: class V8; 关键方法: Dispose, CreateSnapshot, Check, ExecuteScript, Load, Initialize, Log, SetLogger。
### 检测与插件 相关文件
该模块在本章中提供直接证据。当前抽取到 34 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AbstractChecker.java`: class AbstractChecker; 关键方法: AbstractChecker, AbstractChecker, check, addCheckEventListener, dispatchCheckEvent, isCanBlock, setCanBlock, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackCheckListener.java`: class AttackCheckListener; 关键方法: onCheckUpdate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackChecker.java`: class AttackChecker; 关键方法: AttackChecker, AttackChecker。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckParameter.java`: class CheckParameter, enum Type; 关键方法: getName, getChecker, getCode, toString, CheckParameter, CheckParameter, getParam, getType。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/Checker.java`: interface Checker; 关键方法: check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/ConfigurableChecker.java`: class ConfigurableChecker; 关键方法: getActionElement, getJsonObjectAsArray, getJsonObjectAsMap, getJsonObjectAsIntMap, getStringElement, getElement, getIntElement, logJsonError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/SqlResultChecker.java`: class SqlResultChecker; 关键方法: SqlResultChecker, SqlResultChecker, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/XssChecker.java`: class XssChecker; 关键方法: checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/LogChecker.java`: class LogChecker; 关键方法: LogChecker, checkParam, maskSensitiveData, stringify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/MongoConnectionChecker.java`: class MongoConnectionChecker; 关键方法: MongoConnectionChecker, checkPassword, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/PolicyCheckListener.java`: class PolicyCheckListener; 关键方法: onCheckUpdate。
### V8 Java API 相关文件
该模块在本章中提供直接证据。当前抽取到 7 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/ByteArrayOutputStream.java`: class ByteArrayOutputStream; 关键方法: getByteArray。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Context.java`: class Context; 关键方法: setStringKeys, setObjectKeys, setBufferKeys, getString, getObject, getBuffer。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/CrashReporter.java`: class CrashReporter; 关键方法: install。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Loader.java`: class Loader; 关键方法: load。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Logger.java`: interface Logger; 关键方法: log。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/StackGetter.java`: interface StackGetter; 关键方法: get。
### 本章阅读策略
围绕「检测体系」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是 Checker 责任边界, 后续应从 CheckParameter 追到本地 Checker、策略 Checker 和 V8 Checker。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## JavaScript 插件体系
说明官方插件、插件注册、action/confidence/algorithm 和上下文读取。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
JavaScript 插件体系由 Agent 侧 JS.java 管理, openrasp-v8 侧 V8.java 只提供 JNI native API 门面。JS.Initialize() 负责初始化 worker、注入 Logger/StackGetter、注册 Context key, 并在非云控模式下加载本地 plugin.js 和目录监听。plugin/js/Context.java 从 AbstractRequest 中读取 path、method、header、parameter、body、server 等字段, openrasp-v8 的抽象 Context 只定义 native 回调需要的 string/object/buffer key 访问契约。
### 本章关键链路文件
这些文件是本章概念的直接源码落点, 建议优先阅读, 再展开到同模块其他文件。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/js/JS.java`: class JS; 关键方法: Initialize, log, get, pluginLog, Dispose, Check, UpdatePlugin, UpdatePlugin。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/js/Context.java`: class Context; 关键方法: setKeys, Context, getString, getObject, getBuffer, getPath, getMethod, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/v8/V8AttackChecker.java`: class V8AttackChecker; 关键方法: V8AttackChecker, V8AttackChecker, checkParam。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/V8.java`: class V8; 关键方法: Dispose, CreateSnapshot, Check, ExecuteScript, Load, Initialize, Log, SetLogger。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Context.java`: class Context; 关键方法: setStringKeys, setObjectKeys, setBufferKeys, getString, getObject, getBuffer。
### 检测与插件 相关文件
该模块在本章中提供直接证据。当前抽取到 34 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AbstractChecker.java`: class AbstractChecker; 关键方法: AbstractChecker, AbstractChecker, check, addCheckEventListener, dispatchCheckEvent, isCanBlock, setCanBlock, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackCheckListener.java`: class AttackCheckListener; 关键方法: onCheckUpdate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackChecker.java`: class AttackChecker; 关键方法: AttackChecker, AttackChecker。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckParameter.java`: class CheckParameter, enum Type; 关键方法: getName, getChecker, getCode, toString, CheckParameter, CheckParameter, getParam, getType。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/Checker.java`: interface Checker; 关键方法: check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckerManager.java`: class CheckerManager; 关键方法: init, release, check。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/ConfigurableChecker.java`: class ConfigurableChecker; 关键方法: getActionElement, getJsonObjectAsArray, getJsonObjectAsMap, getJsonObjectAsIntMap, getStringElement, getElement, getIntElement, logJsonError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/SqlResultChecker.java`: class SqlResultChecker; 关键方法: SqlResultChecker, SqlResultChecker, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/XssChecker.java`: class XssChecker; 关键方法: checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/LogChecker.java`: class LogChecker; 关键方法: LogChecker, checkParam, maskSensitiveData, stringify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/MongoConnectionChecker.java`: class MongoConnectionChecker; 关键方法: MongoConnectionChecker, checkPassword, checkParam。
- `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/PolicyCheckListener.java`: class PolicyCheckListener; 关键方法: onCheckUpdate。
### V8 Java API 相关文件
该模块在本章中提供直接证据。当前抽取到 7 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/ByteArrayOutputStream.java`: class ByteArrayOutputStream; 关键方法: getByteArray。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/CrashReporter.java`: class CrashReporter; 关键方法: install。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Loader.java`: class Loader; 关键方法: load。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Logger.java`: interface Logger; 关键方法: log。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/StackGetter.java`: interface StackGetter; 关键方法: get。
### 本章阅读策略
围绕「JavaScript 插件体系」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是插件运行时, 后续应核对参数序列化、返回动作和超时兜底。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 配置系统
说明 openrasp.yml、ConfigItem、Config、ConfigSetter 和算法配置。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### 配置系统 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/AlgorithmConfigUtil.java`: class AlgorithmConfigUtil; 关键方法: setLogRegexes, getRegexData, setSqlErrorCodes, getErrorsFromJson。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/Config.java`: class Config; 关键方法: Config, init, checkMajorConfig, loadConfigFromFile, loadConfigFromCloud, reloadConfig, addConfigFileMonitor, onFileCreate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigItem.java`: enum ConfigItem; 关键方法: setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigSetter.java`: class ConfigSetter; 关键方法: ConfigSetter, setValue, setDefaultValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/CustomResponseHtml.java`: class CustomResponseHtml; 关键方法: load, CustomResponseHtml, getInstance, getContent, setContent, updateContentFormFile, onFileCreate, onFileChange。
### 云控通信 相关文件
该模块在本章中提供直接证据。当前抽取到 20 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`: class CloudHttp; 关键方法: commonRequest, logRequest, request, skipSSL, checkClientTrusted, checkServerTrusted, getAcceptedIssuers, verify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`: class CloudManager; 关键方法: init, stop。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`: class CloudTimerTask; 关键方法: CloudTimerTask, start, interrupt, stop, suspend, resume, run, getSleepTime。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`: class KeepAlive; 关键方法: KeepAlive, getSleepTime, execute, handleRaspNotFound, call, handleError, generateParameters, handleResponse。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`: class Register, interface RegisterCallback, class RegisterThread; 关键方法: Register, call, run, generateParameters。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`: interface Request; 关键方法: commonRequest, logRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`: class StatisticsReport; 关键方法: StatisticsReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`: class ThreadPool, class CustomThreadFactory; 关键方法: ThreadPool, getThreadPool, newThread。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`: class HttpAppender; 关键方法: HttpAppender, checkEntryConditions, append, createTask, run, mergeFromAppenderCache, getLogger, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`: class AppenderCache; 关键方法: setCache, clearCache, getCache。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`: enum AppenderMappedLogger; 关键方法: getLogger, getAppender, getTargetPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`: class CloudCacheModel, class ObjectHolder; 关键方法: CloudCacheModel, getPluginMD5, setPluginMD5, getRaspId, setRaspId, getPlugin, setPlugin, getPluginVersion。
### 本章阅读策略
围绕「配置系统」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是配置最终态, 后续应同时看默认值、本地文件、云控覆盖和热更新。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 云控通信
说明注册、心跳、配置/插件同步、统计上报、依赖上报和日志 Appender。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### 云控通信 相关文件
该模块在本章中提供直接证据。当前抽取到 20 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`: class CloudHttp; 关键方法: commonRequest, logRequest, request, skipSSL, checkClientTrusted, checkServerTrusted, getAcceptedIssuers, verify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`: class CloudManager; 关键方法: init, stop。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`: class CloudTimerTask; 关键方法: CloudTimerTask, start, interrupt, stop, suspend, resume, run, getSleepTime。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`: class KeepAlive; 关键方法: KeepAlive, getSleepTime, execute, handleRaspNotFound, call, handleError, generateParameters, handleResponse。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`: class Register, interface RegisterCallback, class RegisterThread; 关键方法: Register, call, run, generateParameters。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`: interface Request; 关键方法: commonRequest, logRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`: class StatisticsReport; 关键方法: StatisticsReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`: class ThreadPool, class CustomThreadFactory; 关键方法: ThreadPool, getThreadPool, newThread。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`: class HttpAppender; 关键方法: HttpAppender, checkEntryConditions, append, createTask, run, mergeFromAppenderCache, getLogger, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`: class AppenderCache; 关键方法: setCache, clearCache, getCache。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`: enum AppenderMappedLogger; 关键方法: getLogger, getAppender, getTargetPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`: class CloudCacheModel, class ObjectHolder; 关键方法: CloudCacheModel, getPluginMD5, setPluginMD5, getRaspId, setRaspId, getPlugin, setPlugin, getPluginVersion。
### 日志系统 相关文件
该模块在本章中提供直接证据。当前抽取到 9 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/BurstFilter.java`: class BurstFilter, class TokenBucket; 关键方法: getRefillAmount, setRefillAmount, getRefillInterval, setRefillInterval, getMaxBurst, setMaxBurst, TokenBucket, consume。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/ErrorType.java`: enum ErrorType; 关键方法: getCode, getMessage, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/ExceptionModel.java`: class ExceptionModel; 关键方法: ExceptionModel, getMessage, getErrorType, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/HttpClient.java`: class HttpClient; 关键方法: HttpClient, request。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/LogConfig.java`: class LogConfig; 关键方法: ConfigFileAppender, syslogManager。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/LogTool.java`: class LogTool; 关键方法: traceWarn, traceError, traceInfo, traceWarn, traceError, traceHookWarn, warn, error。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/OpenraspDailyRollingFileAppender.java`: class OpenraspDailyRollingFileAppender, class OpenraspRollingCalendar; 关键方法: OpenraspDailyRollingFileAppender, getMaxBackupIndex, setMaxBackupIndex, setDatePattern, getDatePattern, activateOptions, printPeriodicity, computeCheckPeriod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/SyslogTcpAppender.java`: class SyslogTcpAppender, class Connector; 关键方法: SyslogTcpAppender, SyslogTcpAppender, SyslogTcpAppender, activateOptions, close, initSyslogFacilityStr, getFacilityString, getFacility。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/SyslogTcpWriter.java`: class SyslogTcpWriter; 关键方法: SyslogTcpWriter, SyslogTcpWriter, SyslogTcpWriter, SyslogTcpWriter, setLevel, setSyslogFacility, writeString。
### 本章阅读策略
围绕「云控通信」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是远程协同, 后续应区分注册、心跳、同步、上报和日志上传。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 日志与消息系统
说明 rasp.log、alarm.log、policy_alarm.log、plugin.log、BurstFilter、Syslog。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### 日志系统 相关文件
该模块在本章中提供直接证据。当前抽取到 9 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/BurstFilter.java`: class BurstFilter, class TokenBucket; 关键方法: getRefillAmount, setRefillAmount, getRefillInterval, setRefillInterval, getMaxBurst, setMaxBurst, TokenBucket, consume。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/ErrorType.java`: enum ErrorType; 关键方法: getCode, getMessage, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/ExceptionModel.java`: class ExceptionModel; 关键方法: ExceptionModel, getMessage, getErrorType, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/HttpClient.java`: class HttpClient; 关键方法: HttpClient, request。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/LogConfig.java`: class LogConfig; 关键方法: ConfigFileAppender, syslogManager。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/LogTool.java`: class LogTool; 关键方法: traceWarn, traceError, traceInfo, traceWarn, traceError, traceHookWarn, warn, error。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/OpenraspDailyRollingFileAppender.java`: class OpenraspDailyRollingFileAppender, class OpenraspRollingCalendar; 关键方法: OpenraspDailyRollingFileAppender, getMaxBackupIndex, setMaxBackupIndex, setDatePattern, getDatePattern, activateOptions, printPeriodicity, computeCheckPeriod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/SyslogTcpAppender.java`: class SyslogTcpAppender, class Connector; 关键方法: SyslogTcpAppender, SyslogTcpAppender, SyslogTcpAppender, activateOptions, close, initSyslogFacilityStr, getFacilityString, getFacility。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/SyslogTcpWriter.java`: class SyslogTcpWriter; 关键方法: SyslogTcpWriter, SyslogTcpWriter, SyslogTcpWriter, SyslogTcpWriter, setLevel, setSyslogFacility, writeString。
### 云控通信 相关文件
该模块在本章中提供直接证据。当前抽取到 20 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`: class CloudHttp; 关键方法: commonRequest, logRequest, request, skipSSL, checkClientTrusted, checkServerTrusted, getAcceptedIssuers, verify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`: class CloudManager; 关键方法: init, stop。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`: class CloudTimerTask; 关键方法: CloudTimerTask, start, interrupt, stop, suspend, resume, run, getSleepTime。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`: class KeepAlive; 关键方法: KeepAlive, getSleepTime, execute, handleRaspNotFound, call, handleError, generateParameters, handleResponse。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`: class Register, interface RegisterCallback, class RegisterThread; 关键方法: Register, call, run, generateParameters。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`: interface Request; 关键方法: commonRequest, logRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`: class StatisticsReport; 关键方法: StatisticsReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`: class ThreadPool, class CustomThreadFactory; 关键方法: ThreadPool, getThreadPool, newThread。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`: class HttpAppender; 关键方法: HttpAppender, checkEntryConditions, append, createTask, run, mergeFromAppenderCache, getLogger, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`: class AppenderCache; 关键方法: setCache, clearCache, getCache。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`: enum AppenderMappedLogger; 关键方法: getLogger, getAppender, getTargetPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`: class CloudCacheModel, class ObjectHolder; 关键方法: CloudCacheModel, getPluginMD5, setPluginMD5, getRaspId, setRaspId, getPlugin, setPlugin, getPluginVersion。
### 本章阅读策略
围绕「日志与消息系统」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是观测与降级, 后续应核对日志分类、限流、远程发送和本地落盘。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 服务器探测与基线
说明 Detector 与安装器探测口径的区别, 以及应用模型填充。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### 服务器探测 相关文件
该模块在本章中提供直接证据。当前抽取到 16 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/BESDetector.java`: class BESDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/DubboDetector.java`: class DubboDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossDetector.java`: class JBossDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossEAPDetector.java`: class JBossEAPDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JettyDetector.java`: class JettyDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/PasWebDetector.java`: class PasWebDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ResinDetector.java`: class ResinDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetector.java`: class ServerDetector; 关键方法: handleServer, isClassMatched, handleServerInfo, sendRegister, call, run, checkServerPolicy, logDetectError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetectorManager.java`: class ServerDetectorManager; 关键方法: ServerDetectorManager, getInstance, detectServer, isClassMatched。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/SpringbootDetector.java`: class SpringbootDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TomcatDetector.java`: class TomcatDetector; 关键方法: isClassMatched, handleServerInfo, isJboss。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TongWeb7Detector.java`: class TongWeb7Detector; 关键方法: isClassMatched, handleServerInfo。
### Java 安装器 相关文件
该模块在本章中提供直接证据。当前抽取到 15 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/BaseStandardInstaller.java`: class BaseStandardInstaller; 关键方法: BaseStandardInstaller, install, generateStartScript, generateConfig, setRaspConfItem, read, write, runCommand。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/GenericInstaller.java`: class GenericInstaller; 关键方法: GenericInstaller, getInstallPath, getScript, modifyStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/Installer.java`: interface Installer; 关键方法: install。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/InstallerFactory.java`: class InstallerFactory; 关键方法: getInstaller, getInstaller, detectServerName, isWildfly, accept, detectWildfly。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/Jboss4Installer.java`: class Jboss4Installer; 关键方法: getInstallPath, getScript, modifyStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/JbossEAPInstaller.java`: class JbossEAPInstaller; 关键方法: JbossEAPInstaller, getInstallPath, getScript, modifyStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/LinuxInstallerFactory.java`: class LinuxInstallerFactory; 关键方法: getInstaller。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/TomcatInstaller.java`: class TomcatInstaller; 关键方法: TomcatInstaller, getInstallPath, getScript, foundScriptPath, modifyStartScript, buildStartupScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/WeblogicInstaller.java`: class WeblogicInstaller; 关键方法: WeblogicInstaller, getInstallPath, getScript, modifyStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/Jboss4Installer.java`: class Jboss4Installer; 关键方法: Jboss4Installer, getInstallPath, getScript, modifyStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/JbossEAPInstaller.java`: class JbossEAPInstaller; 关键方法: JbossEAPInstaller, getInstallPath, getScript, modifyStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/ResinInstaller.java`: class ResinInstaller; 关键方法: ResinInstaller, getOpenRASPConfig, getVersion, getInstallPath, modifyStartScript, getScript。
### 本章阅读策略
围绕「服务器探测与基线」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是运行环境识别, 后续应把标识类、版本解析和应用模型一起看。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 安装器与卸载器
说明命令行参数、平台工厂、脚本注入、备份、恢复和 attach。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### 安装器入口 相关文件
该模块在本章中提供直接证据。当前抽取到 4 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `rasp-install/java/src/main/java/com/baidu/rasp/App.java`: class App; 关键方法: newInstallerFactory, newUninstallerFactory, argsParser, getIntegerParam, checkRaspId, checkArgs, showBanner, showNotice。
- `rasp-install/java/src/main/java/com/baidu/rasp/Attacher.java`: class Attacher; 关键方法: Attacher, doAttach。
- `rasp-install/java/src/main/java/com/baidu/rasp/RaspError.java`: class RaspError; 关键方法: RaspError, RaspError, RaspError。
- `rasp-install/java/src/main/java/com/baidu/rasp/Util.java`: class Util; 关键方法: getJavaPath。
### Java 安装器 相关文件
该模块在本章中提供直接证据。当前抽取到 15 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/BaseStandardInstaller.java`: class BaseStandardInstaller; 关键方法: BaseStandardInstaller, install, generateStartScript, generateConfig, setRaspConfItem, read, write, runCommand。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/GenericInstaller.java`: class GenericInstaller; 关键方法: GenericInstaller, getInstallPath, getScript, modifyStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/Installer.java`: interface Installer; 关键方法: install。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/InstallerFactory.java`: class InstallerFactory; 关键方法: getInstaller, getInstaller, detectServerName, isWildfly, accept, detectWildfly。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/Jboss4Installer.java`: class Jboss4Installer; 关键方法: getInstallPath, getScript, modifyStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/JbossEAPInstaller.java`: class JbossEAPInstaller; 关键方法: JbossEAPInstaller, getInstallPath, getScript, modifyStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/LinuxInstallerFactory.java`: class LinuxInstallerFactory; 关键方法: getInstaller。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/TomcatInstaller.java`: class TomcatInstaller; 关键方法: TomcatInstaller, getInstallPath, getScript, foundScriptPath, modifyStartScript, buildStartupScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/WeblogicInstaller.java`: class WeblogicInstaller; 关键方法: WeblogicInstaller, getInstallPath, getScript, modifyStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/Jboss4Installer.java`: class Jboss4Installer; 关键方法: Jboss4Installer, getInstallPath, getScript, modifyStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/JbossEAPInstaller.java`: class JbossEAPInstaller; 关键方法: JbossEAPInstaller, getInstallPath, getScript, modifyStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/ResinInstaller.java`: class ResinInstaller; 关键方法: ResinInstaller, getOpenRASPConfig, getVersion, getInstallPath, modifyStartScript, getScript。
### Java 卸载器 相关文件
该模块在本章中提供直接证据。当前抽取到 16 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/BaseStandardUninstaller.java`: class BaseStandardUninstaller; 关键方法: BaseStandardUninstaller, uninstall, delAllFile, delRaspFolder, checkTomcatVersion, getUninstallContent, getInstallPath, getScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/Uninstaller.java`: interface Uninstaller; 关键方法: uninstall。
- `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/UninstallerFactory.java`: class UninstallerFactory; 关键方法: getUninstaller, getUninstaller。
- `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/Jboss4Uninstaller.java`: class Jboss4Uninstaller; 关键方法: Jboss4Uninstaller, getInstallPath, getScript, recoverStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/JbossEAPUninstaller.java`: class JbossEAPUninstaller; 关键方法: JbossEAPUninstaller, getInstallPath, getScript, recoverStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/LinuxUninstallerFactory.java`: class LinuxUninstallerFactory; 关键方法: getUninstaller。
- `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/TomcatUninstaller.java`: class TomcatUninstaller; 关键方法: TomcatUninstaller, getInstallPath, getScript, recoverStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/WeblogicUninstaller.java`: class WeblogicUninstaller; 关键方法: WeblogicUninstaller, getInstallPath, getScript, recoverStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/WildflyUninstaller.java`: class WildflyUninstaller; 关键方法: WildflyUninstaller, getInstallPath, getScript, recoverStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/windows/Jboss4Uninstaller.java`: class Jboss4Uninstaller; 关键方法: Jboss4Uninstaller, getInstallPath, getScript, recoverStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/windows/JbossEAPUnistaller.java`: class JbossEAPUnistaller; 关键方法: JbossEAPUnistaller, getInstallPath, getScript, recoverStartScript。
- `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/windows/ResinUninstaller.java`: class ResinUninstaller; 关键方法: ResinUninstaller, getInstallPath, getScript, recoverStartScript。
### 安装器测试 相关文件
该模块在本章中提供直接证据。当前抽取到 24 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `rasp-install/java/src/test/java/AppTest.java`: class AppTest; 关键方法: testMain, testArgsParser, testNewInstallerFactory, testNewUninstallerFactory, testCheckArgs, testShowNotice。
- `rasp-install/java/src/test/java/AttacherTest.java`: class AttacherTest; 关键方法: testDoAttach。
- `rasp-install/java/src/test/java/BaseStandardInstallerTest.java`: class BaseStandardInstallerTest; 关键方法: testModifyFolerPermission, testRunCommand, testFindFile。
- `rasp-install/java/src/test/java/BaseStandardUninstallerTest.java`: class BaseStandardUninstallerTest; 关键方法: testCheckTomcatVersion, testDelRaspFolder, testUninstall。
- `rasp-install/java/src/test/java/InstallerFactoryTest.java`: class InstallerFactoryTest; 关键方法: testGetInstaller。
- `rasp-install/java/src/test/java/LinuxInstallerFactoryTest.java`: class LinuxInstallerFactoryTest; 关键方法: testGetInstaller。
- `rasp-install/java/src/test/java/LinuxJboss4InstallerTest.java`: class LinuxJboss4InstallerTest; 关键方法: testModifyStartScript。
- `rasp-install/java/src/test/java/LinuxJbossEAPInstallerTest.java`: class LinuxJbossEAPInstallerTest; 关键方法: testModifyStartScript。
- `rasp-install/java/src/test/java/LinuxTomcatInstallerTest.java`: class LinuxTomcatInstallerTest; 关键方法: testModifyStartScript。
- `rasp-install/java/src/test/java/LinuxUninstallerFactoryTest.java`: class LinuxUninstallerFactoryTest; 关键方法: testGetUninstaller。
- `rasp-install/java/src/test/java/LinuxWeblogicInstallerTest.java`: class LinuxWeblogicInstallerTest; 关键方法: testGetInstallPath, testGetScript, testModifyStartScript。
- `rasp-install/java/src/test/java/LinuxWeblogicUninstallerTest.java`: class LinuxWeblogicUninstallerTest; 关键方法: testGetInstallPath, testGetScript, testRecoverStartScript。
### 本章阅读策略
围绕「安装器与卸载器」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是部署副作用, 后续应按平台、服务器、备份和恢复路径验证。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## V8 Java 封装
说明 JNI 加载、Context、Logger、StackGetter、native 库抽取和生命周期。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### V8 Java API 相关文件
该模块在本章中提供直接证据。当前抽取到 7 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/ByteArrayOutputStream.java`: class ByteArrayOutputStream; 关键方法: getByteArray。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Context.java`: class Context; 关键方法: setStringKeys, setObjectKeys, setBufferKeys, getString, getObject, getBuffer。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/CrashReporter.java`: class CrashReporter; 关键方法: install。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Loader.java`: class Loader; 关键方法: load。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Logger.java`: interface Logger; 关键方法: log。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/StackGetter.java`: interface StackGetter; 关键方法: get。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/V8.java`: class V8; 关键方法: Dispose, CreateSnapshot, Check, ExecuteScript, Load, Initialize, Log, SetLogger。
### V8 native loader 相关文件
该模块在本章中提供直接证据。当前抽取到 7 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/BaseJniExtractor.java`: class BaseJniExtractor; 关键方法: BaseJniExtractor, BaseJniExtractor, init, deleteRecursively, getTempDir, getNativeDir, getJniDir, extractJni。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/DefaultJniExtractor.java`: class DefaultJniExtractor; 关键方法: DefaultJniExtractor, getJniDir, getNativeDir。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/JniExtractor.java`: interface JniExtractor; 关键方法: extractJni, extractRegistered。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/MxSysInfo.java`: class MxSysInfo; 关键方法: getMxSysInfo, guessMxSysInfo。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/NativeLibraryUtil.java`: class NativeLibraryUtil, enum Architecture, enum Processor; 关键方法: getArchitecture, getProcessor, getPlatformLibraryPath, getPlatformLibraryName, getVersionedLibraryName, loadVersionedNativeLibrary, loadNativeLibrary。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/NativeLoader.java`: class NativeLoader; 关键方法: loadLibrary, extractRegistered, getJniExtractor, setJniExtractor。
- `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/WebappJniExtractor.java`: class WebappJniExtractor; 关键方法: WebappJniExtractor, finalize, getJniDir, getNativeDir。
### V8 benchmark 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `openrasp-v8/java/bench/src/main/java/org/sample/Context.java`: class Context; 关键方法: getString, getObject, getBuffer。
- `openrasp-v8/java/bench/src/main/java/org/sample/Logger.java`: class Logger; 关键方法: log。
- `openrasp-v8/java/bench/src/main/java/org/sample/MyBenchmark.java`: class MyBenchmark; 关键方法: setupTrial, tearDownTrial, setupIteration, tearDownIteration, testCheck。
- `openrasp-v8/java/bench/src/main/java/org/sample/Params.java`: class Params; 关键方法: GetType, GetParams。
- `openrasp-v8/java/bench/src/main/java/org/sample/StackGetter.java`: class StackGetter; 关键方法: get。
### V8 测试 相关文件
该模块在本章中提供直接证据。当前抽取到 2 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `openrasp-v8/java/src/test/java/com/baidu/openrasp/v8/ContextImpl.java`: class ContextImpl; 关键方法: getString, getObject, getBuffer, getPath, getMethod, getUrl, getQuerystring, getAppBasePath。
- `openrasp-v8/java/src/test/java/com/baidu/openrasp/v8/V8Test.java`: class V8Test, class Task; 关键方法: Initialize, log, get, Dispose, InitializeAgain, ExecuteScript, GetStack, CreateSnapshot。
### 本章阅读策略
围绕「V8 Java 封装」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是 native 边界, 后续应同步关注 JNI 加载、Context 生命周期和回调。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 云控后台与前端关系
说明本仓库中 cloud 与 rasp-vue 对 Java Agent 的支撑边界。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### 云控通信 相关文件
该模块在本章中提供直接证据。当前抽取到 20 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`: class CloudHttp; 关键方法: commonRequest, logRequest, request, skipSSL, checkClientTrusted, checkServerTrusted, getAcceptedIssuers, verify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`: class CloudManager; 关键方法: init, stop。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`: class CloudTimerTask; 关键方法: CloudTimerTask, start, interrupt, stop, suspend, resume, run, getSleepTime。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`: class KeepAlive; 关键方法: KeepAlive, getSleepTime, execute, handleRaspNotFound, call, handleError, generateParameters, handleResponse。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`: class Register, interface RegisterCallback, class RegisterThread; 关键方法: Register, call, run, generateParameters。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`: interface Request; 关键方法: commonRequest, logRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`: class StatisticsReport; 关键方法: StatisticsReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`: class ThreadPool, class CustomThreadFactory; 关键方法: ThreadPool, getThreadPool, newThread。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`: class HttpAppender; 关键方法: HttpAppender, checkEntryConditions, append, createTask, run, mergeFromAppenderCache, getLogger, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`: class AppenderCache; 关键方法: setCache, clearCache, getCache。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`: enum AppenderMappedLogger; 关键方法: getLogger, getAppender, getTargetPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`: class CloudCacheModel, class ObjectHolder; 关键方法: CloudCacheModel, getPluginMD5, setPluginMD5, getRaspId, setRaspId, getPlugin, setPlugin, getPluginVersion。
### 日志系统 相关文件
该模块在本章中提供直接证据。当前抽取到 9 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/BurstFilter.java`: class BurstFilter, class TokenBucket; 关键方法: getRefillAmount, setRefillAmount, getRefillInterval, setRefillInterval, getMaxBurst, setMaxBurst, TokenBucket, consume。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/ErrorType.java`: enum ErrorType; 关键方法: getCode, getMessage, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/ExceptionModel.java`: class ExceptionModel; 关键方法: ExceptionModel, getMessage, getErrorType, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/HttpClient.java`: class HttpClient; 关键方法: HttpClient, request。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/LogConfig.java`: class LogConfig; 关键方法: ConfigFileAppender, syslogManager。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/LogTool.java`: class LogTool; 关键方法: traceWarn, traceError, traceInfo, traceWarn, traceError, traceHookWarn, warn, error。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/OpenraspDailyRollingFileAppender.java`: class OpenraspDailyRollingFileAppender, class OpenraspRollingCalendar; 关键方法: OpenraspDailyRollingFileAppender, getMaxBackupIndex, setMaxBackupIndex, setDatePattern, getDatePattern, activateOptions, printPeriodicity, computeCheckPeriod。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/SyslogTcpAppender.java`: class SyslogTcpAppender, class Connector; 关键方法: SyslogTcpAppender, SyslogTcpAppender, SyslogTcpAppender, activateOptions, close, initSyslogFacilityStr, getFacilityString, getFacility。
- `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/SyslogTcpWriter.java`: class SyslogTcpWriter; 关键方法: SyslogTcpWriter, SyslogTcpWriter, SyslogTcpWriter, SyslogTcpWriter, setLevel, setSyslogFacility, writeString。
### 本章阅读策略
围绕「云控后台与前端关系」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是管理侧边界, 后续应避免把后台/前端逻辑误读为 Agent 本地检测逻辑。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 测试、样例与验证
说明 Java 集成测试、安装器测试、V8 测试和插件 addons。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Boot 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Agent.java`: class Agent; 关键方法: main, premain, agentmain, init, readVersion。
- `agent/java/boot/src/main/java/com/baidu/openrasp/JarFileHelper.java`: class JarFileHelper; 关键方法: addJarToBootstrap, getLocalJarPath, getLocalJarParentPath。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Module.java`: interface Module; 关键方法: start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleContainer.java`: class ModuleContainer; 关键方法: ModuleContainer, start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleLoader.java`: class ModuleLoader; 关键方法: ModuleLoader, release, load, isCustomClassloader, isModularityJdk, setStartupOptionForJboss, setSystemProperty, appendPathAfterLoadJar。
### Java Agent Engine 相关文件
该模块在本章中提供直接证据。当前抽取到 10 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/EngineBoot.java`: class EngineBoot; 关键方法: start, release, deleteTmpDir, loadConfig, initTransformer。
- `agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java`: class HookHandler; 关键方法: initialValue, initialValue, initialValue, initialValue, initialValue, initialValue, disableCurrThreadHook, enableCurrThreadHook。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/Dependency.java`: class Dependency; 关键方法: Dependency, hashCode, equals, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyFinder.java`: class DependencyFinder; 关键方法: addJarPath, getDependencySet, loadDependencyFromJarFile, loadDependencyFromJar, loadDependencyFromPOM, readPomFromJarFile, loadDependencyFromManifest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyReport.java`: class DependencyReport; 关键方法: DependencyReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AnnotationScannerException.java`: class AnnotationScannerException; 关键方法: AnnotationScannerException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AttachRaspException.java`: class AttachRaspException; 关键方法: AttachRaspException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/ConfigLoadException.java`: class ConfigLoadException; 关键方法: ConfigLoadException, ConfigLoadException, ConfigLoadException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/SecurityException.java`: class SecurityException; 关键方法: SecurityException, SecurityException, getStackTrace。
- `agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java`: class CustomClassTransformer; 关键方法: CustomClassTransformer, release, retransform, addHook, addAnnotationHook, checkNecessaryHookType, isClassMatched, addLoader。
### 云控通信 相关文件
该模块在本章中提供直接证据。当前抽取到 20 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`: class CloudHttp; 关键方法: commonRequest, logRequest, request, skipSSL, checkClientTrusted, checkServerTrusted, getAcceptedIssuers, verify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`: class CloudManager; 关键方法: init, stop。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`: class CloudTimerTask; 关键方法: CloudTimerTask, start, interrupt, stop, suspend, resume, run, getSleepTime。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`: class KeepAlive; 关键方法: KeepAlive, getSleepTime, execute, handleRaspNotFound, call, handleError, generateParameters, handleResponse。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`: class Register, interface RegisterCallback, class RegisterThread; 关键方法: Register, call, run, generateParameters。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`: interface Request; 关键方法: commonRequest, logRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`: class StatisticsReport; 关键方法: StatisticsReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`: class ThreadPool, class CustomThreadFactory; 关键方法: ThreadPool, getThreadPool, newThread。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`: class HttpAppender; 关键方法: HttpAppender, checkEntryConditions, append, createTask, run, mergeFromAppenderCache, getLogger, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`: class AppenderCache; 关键方法: setCache, clearCache, getCache。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`: enum AppenderMappedLogger; 关键方法: getLogger, getAppender, getTargetPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`: class CloudCacheModel, class ObjectHolder; 关键方法: CloudCacheModel, getPluginMD5, setPluginMD5, getRaspId, setRaspId, getPlugin, setPlugin, getPluginVersion。
### 配置系统 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/AlgorithmConfigUtil.java`: class AlgorithmConfigUtil; 关键方法: setLogRegexes, getRegexData, setSqlErrorCodes, getErrorsFromJson。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/Config.java`: class Config; 关键方法: Config, init, checkMajorConfig, loadConfigFromFile, loadConfigFromCloud, reloadConfig, addConfigFileMonitor, onFileCreate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigItem.java`: enum ConfigItem; 关键方法: setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigSetter.java`: class ConfigSetter; 关键方法: ConfigSetter, setValue, setDefaultValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/CustomResponseHtml.java`: class CustomResponseHtml; 关键方法: load, CustomResponseHtml, getInstance, getContent, setContent, updateContentFormFile, onFileCreate, onFileChange。
### 服务器探测 相关文件
该模块在本章中提供直接证据。当前抽取到 16 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/BESDetector.java`: class BESDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/DubboDetector.java`: class DubboDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossDetector.java`: class JBossDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossEAPDetector.java`: class JBossEAPDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JettyDetector.java`: class JettyDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/PasWebDetector.java`: class PasWebDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ResinDetector.java`: class ResinDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetector.java`: class ServerDetector; 关键方法: handleServer, isClassMatched, handleServerInfo, sendRegister, call, run, checkServerPolicy, logDetectError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetectorManager.java`: class ServerDetectorManager; 关键方法: ServerDetectorManager, getInstance, detectServer, isClassMatched。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/SpringbootDetector.java`: class SpringbootDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TomcatDetector.java`: class TomcatDetector; 关键方法: isClassMatched, handleServerInfo, isJboss。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TongWeb7Detector.java`: class TongWeb7Detector; 关键方法: isClassMatched, handleServerInfo。
### 本章阅读策略
围绕「测试、样例与验证」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是验证入口, 后续应从测试触发条件反推生产代码副作用。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 附录与审查索引
列出配置键、Hook 文件、云控端点、Java 文件导读和维护检查表。 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。
具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。
### Java Agent Boot 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Agent.java`: class Agent; 关键方法: main, premain, agentmain, init, readVersion。
- `agent/java/boot/src/main/java/com/baidu/openrasp/JarFileHelper.java`: class JarFileHelper; 关键方法: addJarToBootstrap, getLocalJarPath, getLocalJarParentPath。
- `agent/java/boot/src/main/java/com/baidu/openrasp/Module.java`: interface Module; 关键方法: start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleContainer.java`: class ModuleContainer; 关键方法: ModuleContainer, start, release。
- `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleLoader.java`: class ModuleLoader; 关键方法: ModuleLoader, release, load, isCustomClassloader, isModularityJdk, setStartupOptionForJboss, setSystemProperty, appendPathAfterLoadJar。
### Java Agent Engine 相关文件
该模块在本章中提供直接证据。当前抽取到 10 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/EngineBoot.java`: class EngineBoot; 关键方法: start, release, deleteTmpDir, loadConfig, initTransformer。
- `agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java`: class HookHandler; 关键方法: initialValue, initialValue, initialValue, initialValue, initialValue, initialValue, disableCurrThreadHook, enableCurrThreadHook。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/Dependency.java`: class Dependency; 关键方法: Dependency, hashCode, equals, toString。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyFinder.java`: class DependencyFinder; 关键方法: addJarPath, getDependencySet, loadDependencyFromJarFile, loadDependencyFromJar, loadDependencyFromPOM, readPomFromJarFile, loadDependencyFromManifest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyReport.java`: class DependencyReport; 关键方法: DependencyReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AnnotationScannerException.java`: class AnnotationScannerException; 关键方法: AnnotationScannerException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AttachRaspException.java`: class AttachRaspException; 关键方法: AttachRaspException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/ConfigLoadException.java`: class ConfigLoadException; 关键方法: ConfigLoadException, ConfigLoadException, ConfigLoadException。
- `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/SecurityException.java`: class SecurityException; 关键方法: SecurityException, SecurityException, getStackTrace。
- `agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java`: class CustomClassTransformer; 关键方法: CustomClassTransformer, release, retransform, addHook, addAnnotationHook, checkNecessaryHookType, isClassMatched, addLoader。
### 云控通信 相关文件
该模块在本章中提供直接证据。当前抽取到 20 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`: class CloudHttp; 关键方法: commonRequest, logRequest, request, skipSSL, checkClientTrusted, checkServerTrusted, getAcceptedIssuers, verify。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`: class CloudManager; 关键方法: init, stop。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`: class CloudTimerTask; 关键方法: CloudTimerTask, start, interrupt, stop, suspend, resume, run, getSleepTime。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`: class KeepAlive; 关键方法: KeepAlive, getSleepTime, execute, handleRaspNotFound, call, handleError, generateParameters, handleResponse。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`: class Register, interface RegisterCallback, class RegisterThread; 关键方法: Register, call, run, generateParameters。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`: interface Request; 关键方法: commonRequest, logRequest。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`: class StatisticsReport; 关键方法: StatisticsReport, getSleepTime, execute, handleError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`: class ThreadPool, class CustomThreadFactory; 关键方法: ThreadPool, getThreadPool, newThread。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`: class HttpAppender; 关键方法: HttpAppender, checkEntryConditions, append, createTask, run, mergeFromAppenderCache, getLogger, getUrl。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`: class AppenderCache; 关键方法: setCache, clearCache, getCache。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`: enum AppenderMappedLogger; 关键方法: getLogger, getAppender, getTargetPath。
- `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`: class CloudCacheModel, class ObjectHolder; 关键方法: CloudCacheModel, getPluginMD5, setPluginMD5, getRaspId, setRaspId, getPlugin, setPlugin, getPluginVersion。
### 配置系统 相关文件
该模块在本章中提供直接证据。当前抽取到 5 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/AlgorithmConfigUtil.java`: class AlgorithmConfigUtil; 关键方法: setLogRegexes, getRegexData, setSqlErrorCodes, getErrorsFromJson。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/Config.java`: class Config; 关键方法: Config, init, checkMajorConfig, loadConfigFromFile, loadConfigFromCloud, reloadConfig, addConfigFileMonitor, onFileCreate。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigItem.java`: enum ConfigItem; 关键方法: setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue, setValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigSetter.java`: class ConfigSetter; 关键方法: ConfigSetter, setValue, setDefaultValue, getDefaultValue。
- `agent/java/engine/src/main/java/com/baidu/openrasp/config/CustomResponseHtml.java`: class CustomResponseHtml; 关键方法: load, CustomResponseHtml, getInstance, getContent, setContent, updateContentFormFile, onFileCreate, onFileChange。
### 服务器探测 相关文件
该模块在本章中提供直接证据。当前抽取到 16 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/BESDetector.java`: class BESDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/DubboDetector.java`: class DubboDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossDetector.java`: class JBossDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossEAPDetector.java`: class JBossEAPDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JettyDetector.java`: class JettyDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/PasWebDetector.java`: class PasWebDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ResinDetector.java`: class ResinDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetector.java`: class ServerDetector; 关键方法: handleServer, isClassMatched, handleServerInfo, sendRegister, call, run, checkServerPolicy, logDetectError。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetectorManager.java`: class ServerDetectorManager; 关键方法: ServerDetectorManager, getInstance, detectServer, isClassMatched。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/SpringbootDetector.java`: class SpringbootDetector; 关键方法: isClassMatched, handleServerInfo。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TomcatDetector.java`: class TomcatDetector; 关键方法: isClassMatched, handleServerInfo, isJboss。
- `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TongWeb7Detector.java`: class TongWeb7Detector; 关键方法: isClassMatched, handleServerInfo。
### 本章阅读策略
围绕「附录与审查索引」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。
本章的落点是定位索引, 后续维护时应把配置键、Hook 注解和文件导读作为跳转入口。 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。

## 全量 Java 文件导读索引

这一部分覆盖当前扫描到的全部 Java 文件。每个条目都包含路径、包名、类型、行数、注释摘要、方法线索和阅读建议。它的作用是让维护者能从一个入口快速判断文件职责, 再回到源码做精读。

### 0001. `agent/java/boot/src/main/java/com/baidu/openrasp/Agent.java`
- 模块: Java Agent Boot
- 包名: `com.baidu.openrasp`
- 类型: class Agent
- 行数: 153
- 类级说明: RASP Agent 入口类 职责: 作为 Java Agent 的入口, 在应用启动时先于主函数加载, 负责初始化 RASP 安全防护系统 两种加载模式: 1. premain: JVM 启动时通过 -javaagent 参数加载 (标准模式) 命令: java -javaagent:rasp.jar -jar app.jar 2. agentmain: 运行时通过 Attach API 动态加载 用于已运行的 JVM 进程 启动流程...

理解这个文件时, 先把它放回 `Java Agent Boot` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static void main(String[] args) {；public static void premain(String agentArg, Instrumentation inst) {；public static void agentmain(String agentArg, Instrumentation inst) {；public static synchronized void init(String mode, String action, Instrumentation inst) {；public static void readVersion() throws IOException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0002. `agent/java/boot/src/main/java/com/baidu/openrasp/JarFileHelper.java`
- 模块: Java Agent Boot
- 包名: `com.baidu.openrasp`
- 类型: class JarFileHelper
- 行数: 86
- 类级说明: JAR 文件操作工具类 职责: 1. 将 RASP Agent JAR 添加到 Bootstrap ClassPath, 确保优先加载 2. 获取 Agent JAR 文件的路径和所在目录路径 为什么需要添加到 Bootstrap ClassPath: - RASP 需要 Hook Java 核心类 (如 java.lang.Runtime, java.io.File 等) - 这些核心类由 Bootstrap ClassLoader ...

理解这个文件时, 先把它放回 `Java Agent Boot` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static void addJarToBootstrap(Instrumentation inst) throws IOException {；public static String getLocalJarPath() {；public static String getLocalJarParentPath() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0003. `agent/java/boot/src/main/java/com/baidu/openrasp/Module.java`
- 模块: Java Agent Boot
- 包名: `com.baidu.openrasp`
- 类型: interface Module
- 行数: 73
- 类级说明: RASP 模块接口 职责: 定义 RASP 子模块的统一生命周期接口 每个子模块 (如 engine) 的入口类都需要实现此接口 模块入口类配置方式: 在子模块 JAR 包的 MANIFEST.MF 中配置: Rasp-Module-Name: engine Rasp-Module-Class: com.baidu.openrasp.engine.Engine 启动模式: - normal: JVM 启动时通过 -javaagent 加...

理解这个文件时, 先把它放回 `Java Agent Boot` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: void start(String mode, Instrumentation inst) throws Throwable;；void release(String mode) throws Throwable;。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0004. `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleContainer.java`
- 模块: Java Agent Boot
- 包名: `com.baidu.openrasp`
- 类型: class ModuleContainer
- 行数: 112
- 类级说明: 模块容器 职责: 1. 加载子模块 JAR 包并实例化模块入口类 2. 委托调用模块的 start/release 生命周期方法 3. 处理不同 JDK 版本的 ClassLoader 兼容性: - JDK 8: 使用 URLClassLoader.addURL() 动态加载 JAR - JDK 9+: 使用 appendToClassPathForInstrumentation() 方法 - WebLogic: 使用自定义 Class...

理解这个文件时, 先把它放回 `Java Agent Boot` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public ModuleContainer(String jarName) throws Throwable {；public void start(String mode, Instrumentation inst) throws Throwable {；public void release(String mode) throws Throwable {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0005. `agent/java/boot/src/main/java/com/baidu/openrasp/ModuleLoader.java`
- 模块: Java Agent Boot
- 包名: `com.baidu.openrasp`
- 类型: class ModuleLoader
- 行数: 360
- 类级说明: 模块加载器 职责: 1. 确定 RASP 的安装目录 (baseDirectory) 2. 加载和初始化引擎模块 (rasp-engine.jar) 3. 处理 JBoss/Wildfly 的特殊启动配置 4. 判断 JDK 版本 (JDK 8 vs JDK 9+ 模块化) 5. 支持 Agent 的安装和卸载操作 静态初始化: - 通过类路径解析 RASP 安装目录 - 获取 ExtClassLoader 作为模块类加载器的父加载器 ...

理解这个文件时, 先把它放回 `Java Agent Boot` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: private ModuleLoader(String mode, Instrumentation inst) throws Throwable {；public static synchronized void release(String mode) {；public static synchronized void load(String mode, String action, Instrumentation inst) throws Throwable {；public static boolean isCustomClassloader() {；public static boolean isModularityJdk() {；public static void setStartupOptionForJboss() {；public static void setSystemProperty(String moduleBaseDir) {；public static String appendPathAfterLoadJar(String oldPath, String libPath, String jarName) {；另有 3 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0006. `agent/java/engine/src/main/java/com/baidu/openrasp/EngineBoot.java`
- 模块: Java Agent Engine
- 包名: `com.baidu.openrasp`
- 类型: class EngineBoot
- 行数: 187
- 类级说明: OpenRASP 引擎启动类 <p>职责说明：</p> <ul> <li>实现 {@link Module} 接口，作为 Java Agent 的启动入口</li> <li>按顺序初始化各个子系统：V8引擎、配置管理、插件系统、字节码转换器</li> <li>管理引擎的生命周期（启动/释放）</li> </ul> <p>启动流程：</p> <ol> <li>加载 V8 原生库（JavaScript 执行引擎）</li> <li>加载配置...

理解这个文件时, 先把它放回 `Java Agent Engine` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void start(String mode, Instrumentation inst) throws Exception {；public void release(String mode) {；private void deleteTmpDir() {；private boolean loadConfig() throws Exception {；private void initTransformer(Instrumentation inst) throws UnmodifiableClassException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0007. `agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java`
- 模块: Java Agent Engine
- 包名: `com.baidu.openrasp`
- 类型: class HookHandler
- 行数: 495
- 类级说明: Hook处理器 - OpenRASP 核心调度中枢 <p>职责说明：</p> <ul> <li>作为所有 Hook 点的统一入口，负责接收来自字节码插桩后的方法调用</li> <li>管理请求生命周期（请求进入、请求退出）</li> <li>通过 ThreadLocal 维护线程级别的开关状态，避免递归检测和性能开销</li> <li>调度插件检测器（CheckerManager）执行安全检测逻辑</li> <li>根据检测结果决定是否...

理解这个文件时, 先把它放回 `Java Agent Engine` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: protected Boolean initialValue() {；protected Boolean initialValue() {；protected AbstractRequest initialValue() {；protected HttpServletResponse initialValue() {；protected Boolean initialValue() {；protected Boolean initialValue() {；public static void disableCurrThreadHook() {；public static void enableCurrThreadHook() {；另有 20 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0008. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudHttp.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud`
- 类型: class CloudHttp
- 行数: 217
- 类级说明: 云控 HTTP 请求客户端 职责: 1. 向云控中心发送 HTTP POST 请求 (JSON 格式) 2. 处理请求认证 (AppID + AppSecret 请求头) 3. 支持 HTTPS 连接 (可配置跳过证书验证) 4. 支持 GZIP 响应解压缩 两种请求模式: - commonRequest: 通用请求, 用于注册、心跳、统计上报等 - logRequest: 日志上传请求, 异常日志上传失败时不重复记录错误 @autho...

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public GenericResponse commonRequest(String url, String content) {；public GenericResponse logRequest(String url, String content) {；public GenericResponse request(String url, String content) throws Exception {；public static void skipSSL(HttpsURLConnection conn) throws NoSuchProviderException, NoSuchAlgorithmException,；public void checkClientTrusted(X509Certificate certificates[], String authType) throws CertificateException {；public void checkServerTrusted(X509Certificate[] ax509certificate, String s) throws CertificateException {；public X509Certificate[] getAcceptedIssuers() {；public boolean verify(String s, SSLSession sslsession) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0009. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudManager.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud`
- 类型: class CloudManager
- 行数: 93
- 类级说明: 云控管理器 职责: 1. 在 Agent 注册成功后, 初始化云控相关的 HTTP 日志上传通道 (HttpAppender) 2. 启动后台定时任务: 心跳上报 (KeepAlive) 和统计数据上报 (StatisticsReport) 3. 提供停止所有云控任务的能力 (stop) 初始化流程: ServerDetector.sendRegister() -> Register (异步注册) -> 注册成功回调 -> CloudM...

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public static void init() {；public static void stop() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0010. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/CloudTimerTask.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud`
- 类型: class CloudTimerTask
- 行数: 157
- 类级说明: 云控定时任务抽象基类 设计模式: 模板方法模式 (Template Method Pattern) 职责: 1. 提供通用的定时任务执行框架 (独立守护线程) 2. 支持任务的生命周期管理: start/stop/suspend/resume 3. 保证任务执行间隔的稳定性 (execute 失败不影响 sleep) 4. 子类只需实现三个抽象方法: getSleepTime/execute/handleError 子类: - Keep...

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public CloudTimerTask(String name) {；public void start() {；public void interrupt() {；public void stop() {；public void suspend() {；public void resume() {；public void run() {；abstract public long getSleepTime();；另有 3 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0011. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/KeepAlive.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud`
- 类型: class KeepAlive
- 行数: 217
- 类级说明: 云控心跳任务 职责: 1. 定期向云控中心发送心跳请求, 保持 Agent 在线状态 2. 接收云控中心下发的配置更新 (config) 和插件更新 (plugin) 3. 动态应用配置变更: 日志路径、限速参数、Syslog 开关等 4. 当云控中心返回 RASP_NOT_FOUND 时, 自动触发重新注册 5. 依赖检查功能: 在心跳任务中启动 DependencyReport 线程 心跳间隔: 由配置项 cloud.heartbe...

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public KeepAlive() {；public long getSleepTime() {；public void execute() {；private void handleRaspNotFound() {；public void call() {；public void handleError(Throwable t) {；public Map<String, Object> generateParameters() {；private void handleResponse(GenericResponse response) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0012. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Register.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud`
- 类型: class Register, interface RegisterCallback, class RegisterThread
- 行数: 149
- 类级说明: 云控注册接口 职责: 1. 在独立线程中向云控中心发送注册请求 2. 注册失败时自动重试 (间隔 300 秒) 3. 注册成功后触发回调, 初始化云控管理器 注册信息包含: - Agent 唯一标识 (rasp_id) - RASP 版本号、主机名、操作系统信息 - 服务器类型和版本 - 安装目录、本地 IP、心跳间隔 - 系统环境变量 调用时机: ServerDetector.sendRegister() 在探测到服务器后触发 @au...

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public Register(RegisterCallback callback) {；void call();；public void run() {；private static Map<String, Object> generateParameters() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0013. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/Request.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud`
- 类型: interface Request
- 行数: 49
- 类级说明: HTTP 请求接口 定义云控 HTTP 请求的两种模式: 1. commonRequest: 通用请求 (注册、心跳、统计上报等), 失败时记录错误日志 2. logRequest: 日志上传请求, 失败时避免重复记录错误 (防止循环) 当前唯一实现: CloudHttp

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: GenericResponse commonRequest(String url, String content);；GenericResponse logRequest(String url, String content);。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0014. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/StatisticsReport.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud`
- 类型: class StatisticsReport
- 行数: 103
- 类级说明: 统计数据上报任务 职责: 1. 每小时向云控中心上报 Agent 处理的请求总量 2. 使用 LRU 缓存存储历史未成功上报的数据, 确保数据不丢失 3. 上报成功后清除缓存, 失败则保留等待下次重试 上报间隔: 3600 秒 (1 小时) 上报数据格式: { "rasp_id": "xxx", "time": 1234567890000, // 时间戳 "request_sum": 12345 // 请求数量 } @author an...

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public StatisticsReport() {；public long getSleepTime() {；public void execute() {；public void handleError(Throwable t) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0015. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/ThreadPool.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud`
- 类型: class ThreadPool, class CustomThreadFactory
- 行数: 62
- 类级说明: 异步 HTTP 请求线程池 职责: 为 HttpAppender 提供异步发送日志到云控中心的线程池 使用 CachedThreadPool, 根据请求量自动伸缩线程数 所有线程设置为守护线程, JVM 退出时自动终止 @author anyang @create 2018/09/19

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public ThreadPool() {；public ExecutorService getThreadPool() {；public Thread newThread(Runnable r) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0016. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/httpappender/HttpAppender.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud.httpappender`
- 类型: class HttpAppender
- 行数: 188
- 类级说明: 说明: 日志上传appender 作者: anyang @create: 2018/09/20 09:53

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public HttpAppender() {；private boolean checkEntryConditions() {；protected void append(LoggingEvent loggingEvent) {；private Runnable createTask(final String url, final String content, final String loggerName, final JsonElement currentLog) {；public void run() {；private JsonArray mergeFromAppenderCache(String loggerName, JsonElement currentLog) {；private String getLogger(String loggerName) {；private String getUrl(String logger) {；另有 4 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0017. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderCache.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud.model`
- 类型: class AppenderCache
- 行数: 63
- 类级说明: 说明: 缓存需要重传的日志 作者: anyang @create: 2018/09/20 13:59

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public static void setCache(String key, JsonElement value) {；public static void clearCache(String key) {；public static ConcurrentLinkedQueue<JsonElement> getCache(String key) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0018. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/AppenderMappedLogger.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud.model`
- 类型: enum AppenderMappedLogger
- 行数: 41
- 类级说明: AppenderMappedLogger 云控注册、心跳、配置同步、统计上报和远程日志通道。

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public String getLogger() {；public String getAppender() {；public String getTargetPath() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0019. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudCacheModel.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud.model`
- 类型: class CloudCacheModel, class ObjectHolder
- 行数: 139
- 类级说明: 云控数据缓存模型 (单例) 职责: 缓存从云控中心获取的配置和插件数据, 作为 Agent 与云控之间的数据中转站 缓存内容: - plugin: 插件脚本内容 (JavaScript) - pluginVersion: 插件版本号 - pluginMD5: 插件内容的 MD5 校验值 - pluginName: 插件名称 - configTime: 配置更新时间戳 (用于判断是否需要更新) - algorithmConfig: 算法配...

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: private CloudCacheModel() {；public String getPluginMD5() {；public void setPluginMD5(String pluginMD5) {；public String getRaspId() {；public void setRaspId(String raspId) {；public String getPlugin() {；public void setPlugin(String plugin) {；public String getPluginVersion() {；另有 9 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0020. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudRequestUrl.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud.model`
- 类型: interface CloudRequestUrl
- 行数: 47
- 类级说明: 云控 API 地址常量接口 定义所有与云控中心通信的 REST API 端点: - /v1/agent/rasp: Agent 注册接口 - /v1/agent/heartbeat: 心跳接口 (配置同步 + 插件更新) - /v1/agent/log/attack: 攻击告警日志上传 - /v1/agent/log/policy: 策略违规日志上传 - /v1/agent/log/plugin: 插件日志上传 (当前未启用) - /v...

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: 该类型以接口、枚举或注解声明为主, 文档不展开实现方法; 阅读时重点看抽象契约、枚举值、注解字段和调用方。。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0021. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/GenericResponse.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud.model`
- 类型: class GenericResponse
- 行数: 75
- 类级说明: 说明: 通用的响应model 作者: anyang @create: 2018/09/17 17:56

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public Integer getResponseCode() {；public void setResponseCode(Integer responseCode) {；public Integer getStatus() {；public void setStatus(Integer status) {；public String getDescription() {；public void setDescription(String description) {；public Map<String, Object> getData() {；public void setData(Map<String, Object> data) {；另有 1 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0022. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/HookWhiteModel.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud.model`
- 类型: class HookWhiteModel
- 行数: 119
- 类级说明: 说明: 缓存hook点的白名单信息 作者: anyang @create: 2018/09/13 20:55

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public static void init(TreeMap<String, Integer> urls) {；public static boolean isContainURL(Integer code, String url) {；public static TreeMap<String, Integer> parseHookWhite(Map<Object, Object> hooks) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0023. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/syslog/DynamicConfigAppender.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud.syslog`
- 类型: class DynamicConfigAppender
- 行数: 333
- 类级说明: 说明: 根据配置动态开启syslog 作者: anyang @create: 2018/10/12 11:35

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public static void createSyslogAppender(String address, int port) {；public static void removeSyslogAppender() {；public static void updateSyslogTag() {；public static void createHttpAppender(String loggerName, String appenderName) {；public static void createRootHttpAppender() {；public static void initLog4jLogger() {；public static OpenraspDailyRollingFileAppender createFileAppender(String appender, String targetPath) {；public static NullAppender createNullAppender(String appenderName) {；另有 8 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0024. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/syslog/ExtPatternParser.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud.syslog`
- 类型: class ExtPatternParser, class ExtPatternConverter
- 行数: 42
- 类级说明: 说明: 自定义log4j的pattern解析器 作者: anyang @create: 2018/10/23 17:02

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public ExtPatternParser(String pattern) {；protected void finalizeConverter(char c) {；public String convert(LoggingEvent event) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0025. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/syslog/RaspCustomLayout.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud.syslog`
- 类型: class RaspCustomLayout
- 行数: 25
- 类级说明: @program openrasp 说明: 自定义patternLayout 作者: anyang @create: 2018/10/23 11:49

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public RaspCustomLayout() {；public RaspCustomLayout(String pattern) {；protected PatternParser createPatternParser(String pattern) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0026. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/utils/CloudUtils.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud.utils`
- 类型: class CloudUtils
- 行数: 218
- 类级说明: CloudUtils 集中处理云控响应解析、云控入口开关校验、响应状态判定、 data 字段取值和错误信息格式化。它位于 Register、KeepAlive、 StatisticsReport 等云控请求类的公共路径上, 因此只做轻量转换和校验, 不保存任务状态。

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: public static String convertInputStreamToJsonString(InputStream inputStream) {；public static Gson getResponseGsonObject() {；public GenericResponse deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {；public static Gson getMapGsonObject() {；public Map<String, Object> deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {；public static boolean checkCloudControlEnter() {；public static boolean checkResponse(GenericResponse response) {；public static Map<String, Object> getMapFromData(GenericResponse response, String key) {；另有 3 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0027. `agent/java/engine/src/main/java/com/baidu/openrasp/cloud/utils/DoubleArrayTrie.java`
- 模块: 云控通信
- 包名: `com.baidu.openrasp.cloud.utils`
- 类型: class DoubleArrayTrie, class Node
- 行数: 272
- 类级说明: @author anyang 说明: 字典树 @date 2018/9/13 15:13

理解这个文件时, 先把它放回 `云控通信` 模块。它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。 阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。 当前可抽取的方法线索包括: private int reSize(int newSize) {；private int fetch(Node parent, List<Node> siblings) {；private int insert(List<Node> siblings) {；public DoubleArrayTrie() {；public int getSize() {；public int build(List<String> key, int[] value) {；private int build(List<String> _key, int _length[], int _value[], int _keySize) {；public List<Integer> commonPrefixSearch(String key) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0028. `agent/java/engine/src/main/java/com/baidu/openrasp/config/AlgorithmConfigUtil.java`
- 模块: 配置系统
- 包名: `com.baidu.openrasp.config`
- 类型: class AlgorithmConfigUtil
- 行数: 188
- 类级说明: 算法配置工具类 <p>职责说明：</p> <ul> <li>解析 algorithm.config 配置中的 SQL 异常错误码配置</li> <li>解析 algorithm.config 配置中的日志敏感信息正则表达式</li> <li>将解析结果设置到 Config 全局配置中</li> </ul> <p>配置格式示例：</p> <pre> algorithm.config: sql_exception: mysql: error...

理解这个文件时, 先把它放回 `配置系统` 模块。它属于配置链路, 需要关注默认值、配置键、热更新、云控覆盖和类型转换。 阅读时要以 ConfigItem 的键名为准, README 或旧注释里的旧名称只能作为背景。 当前可抽取的方法线索包括: static void setLogRegexes() {；private static HashMap<String, String> getRegexData(JsonArray regexArray) {；static void setSqlErrorCodes() {；private static HashSet<String> getErrorsFromJson(JsonElement sqlElement, String property, String sqlType) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0029. `agent/java/engine/src/main/java/com/baidu/openrasp/config/Config.java`
- 模块: 配置系统
- 包名: `com.baidu.openrasp.config`
- 类型: class Config
- 行数: 1045
- 类级说明: OpenRASP 全局配置管理类 <p>职责说明：</p> <ul> <li>解析 conf/openrasp.yml 配置文件</li> <li>提供所有配置项的访问接口</li> <li>支持配置文件的热更新（通过文件监控）</li> <li>支持云控配置的动态下发</li> <li>维护全局 LRU 缓存实例</li> </ul> <p>设计模式：单例模式 + 观察者模式</p> <ul> <li>单例模式：通过 static f...

理解这个文件时, 先把它放回 `配置系统` 模块。它属于配置链路, 需要关注默认值、配置键、热更新、云控覆盖和类型转换。 阅读时要以 ConfigItem 的键名为准, README 或旧注释里的旧名称只能作为背景。 当前可抽取的方法线索包括: private Config() {；private void init() {；private String checkMajorConfig() {；private synchronized void loadConfigFromFile(File file, boolean isInit) throws Exception {；public synchronized void loadConfigFromCloud(Map<String, Object> configMap, boolean isInit) throws Exception {；private void reloadConfig(File file) {；private void addConfigFileMonitor() throws Exception {；public void onFileCreate(File file) {；另有 73 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0030. `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigItem.java`
- 模块: 配置系统
- 包名: `com.baidu.openrasp.config`
- 类型: enum ConfigItem
- 行数: 918
- 类级说明: 配置项枚举类 <p>职责说明：</p> <ul> <li>定义所有可配置项的枚举常量</li> <li>每个枚举值关联一个 {@link ConfigSetter} 实例，负责值的校验和设置</li> <li>通过 isProperties 标记区分本地配置项和云控配置项</li> </ul> <p>设计模式：策略模式（Strategy Pattern）</p> <p>每个 ConfigItem 枚举值通过 ConfigSetter 实...

理解这个文件时, 先把它放回 `配置系统` 模块。它属于配置链路, 需要关注默认值、配置键、热更新、云控覆盖和类型转换。 阅读时要以 ConfigItem 的键名为准, README 或旧注释里的旧名称只能作为背景。 当前可抽取的方法线索包括: public synchronized void setValue(String timeout) {；public String getDefaultValue() {；public synchronized void setValue(String ignoreHooks) {；public String getDefaultValue() {；public synchronized void setValue(String injectUrlPrefix) {；public String getDefaultValue() {；public synchronized void setValue(String requestParamEncoding) {；public String getDefaultValue() {；另有 91 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0031. `agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigSetter.java`
- 模块: 配置系统
- 包名: `com.baidu.openrasp.config`
- 类型: class ConfigSetter
- 行数: 84
- 类级说明: 配置设置器抽象基类 <p>职责说明：</p> <ul> <li>定义配置项的设置接口（setValue）</li> <li>提供默认值设置逻辑（setDefaultValue）</li> <li>每个配置项通过匿名内部类实现具体的校验和设置逻辑</li> </ul> <p>设计模式：模板方法模式（Template Method Pattern）</p> <p>setDefaultValue() 是模板方法，调用子类实现的 setValu...

理解这个文件时, 先把它放回 `配置系统` 模块。它属于配置链路, 需要关注默认值、配置键、热更新、云控覆盖和类型转换。 阅读时要以 ConfigItem 的键名为准, README 或旧注释里的旧名称只能作为背景。 当前可抽取的方法线索包括: public ConfigSetter(String itemName) {；abstract void setValue(T value);；boolean setDefaultValue() {；abstract T getDefaultValue();。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0032. `agent/java/engine/src/main/java/com/baidu/openrasp/config/CustomResponseHtml.java`
- 模块: 配置系统
- 包名: `com.baidu.openrasp.config`
- 类型: class CustomResponseHtml
- 行数: 167
- 类级说明: 自定义响应 HTML 注入管理类 <p>职责说明：</p> <ul> <li>管理需要注入到 HTML 页面中的 JavaScript 脚本内容</li> <li>监控 assets/inject.html 文件变化，支持热更新</li> <li>提供单例访问接口</li> </ul> <p>使用场景：</p> <p>当配置了 inject.urlprefix 后，匹配的 HTML 响应会自动注入 assets/inject.html ...

理解这个文件时, 先把它放回 `配置系统` 模块。它属于配置链路, 需要关注默认值、配置键、热更新、云控覆盖和类型转换。 阅读时要以 ConfigItem 的键名为准, README 或旧注释里的旧名称只能作为背景。 当前可抽取的方法线索包括: public static synchronized void load(String basePath) {；private CustomResponseHtml(String content) {；public static CustomResponseHtml getInstance() {；public synchronized String getContent() {；public synchronized void setContent(String content) {；public void updateContentFormFile(File file) {；public void onFileCreate(File file) {；public void onFileChange(File file) {；另有 1 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0033. `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/Dependency.java`
- 模块: Java Agent Engine
- 包名: `com.baidu.openrasp.dependency`
- 类型: class Dependency
- 行数: 92
- 类级说明: 依赖信息模型 职责: 保存从 JAR 文件中提取的项目依赖信息, 包含: - product: 依赖名称 (如 spring-core, log4j) - version: 依赖版本号 (如 5.3.0) - vendor: 依赖厂商/组织 (如 org.springframework) - path: JAR 文件路径 - source: 信息来源 (pom/manifest_implementation/manifest_speci...

理解这个文件时, 先把它放回 `Java Agent Engine` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public Dependency(String product, String version, String vendor, String path, String source) {；public int hashCode() {；public boolean equals(Object obj) {；public String toString() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0034. `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyFinder.java`
- 模块: Java Agent Engine
- 包名: `com.baidu.openrasp.dependency`
- 类型: class DependencyFinder
- 行数: 285
- 类级说明: 依赖信息收集器 职责: 1. 在 JVM 加载 JAR 文件时, 记录 JAR 路径 (通过 addJarPath) 2. 扫描所有已加载的 JAR 文件, 提取依赖信息 (通过 getDependencySet) 3. 支持从三种来源提取依赖信息: - pom.properties: Maven 项目标准元数据 (优先级最高) - MANIFEST.MF: Java 标准 JAR 清单文件 - 嵌套 JAR: WAR/EAR 中嵌套的...

理解这个文件时, 先把它放回 `Java Agent Engine` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static void addJarPath(ProtectionDomain domain) {；public static HashSet<Dependency> getDependencySet() {；private static Dependency loadDependencyFromJarFile(JarFile jarFile, String path) throws Exception {；private static Dependency loadDependencyFromJar(JarFile jarFile, String path, String subPath) throws Exception {；private static Dependency loadDependencyFromPOM(JarFile jarFile, String path) throws Exception {；private static InputStream readPomFromJarFile(JarFile file) throws Exception {；private static Dependency loadDependencyFromManifest(JarFile jarFile, String path) throws IOException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0035. `agent/java/engine/src/main/java/com/baidu/openrasp/dependency/DependencyReport.java`
- 模块: Java Agent Engine
- 包名: `com.baidu.openrasp.dependency`
- 类型: class DependencyReport
- 行数: 102
- 类级说明: 依赖信息上报任务 职责: 1. 定期收集项目中所有已加载的 JAR 依赖信息 2. 将依赖信息上报到云控中心的 /v1/agent/dependency 接口 3. 云控中心根据漏洞库检查项目中是否存在有漏洞的依赖 上报策略 (渐进式间隔): - 前 3 次: 每 15 秒上报一次 (快速收集初始依赖信息) - 第 4-6 次: 每 120 秒上报一次 (中期观察) - 之后: 使用配置项 cloud.dependency_check_...

理解这个文件时, 先把它放回 `Java Agent Engine` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public DependencyReport() {；public long getSleepTime() {；public void execute() {；public void handleError(Throwable t) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0036. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/BESDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class BESDetector
- 行数: 59
- 类级说明: 宝兰德 BES (BES Application Server) 探测器 标识类: com/bes/enterprise/webtier/Server 版本获取: 通过反射调用 com.bes.enterprise.webtier.util.ServerInfo.getServerNumber() BES 是北京宝兰德软件推出的国产 Java EE 应用服务器, 兼容 Java EE 规范, 主要应用于国内电信、金融等行业 @autho...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0037. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/DubboDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class DubboDetector
- 行数: 74
- 类级说明: Alibaba Dubbo RPC 框架探测器 标识类: com/alibaba/dubbo/rpc/filter/GenericFilter 版本获取: 通过 ClassLoader.getPackage("com.alibaba.dubbo.rpc").getImplementationVersion() Dubbo 是阿里巴巴开源的高性能 RPC 框架, 此探测器用于检测 Dubbo 框架的存在和版本, 作为扩展信息记录 注意: ...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0038. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class JBossDetector
- 行数: 80
- 类级说明: JBoss AS 服务器探测器 标识类: org/jboss/Main 版本获取: 通过 ClassLoader.getPackage("org.jboss").getSpecificationVersion() JBoss AS (Application Server) 是 Red Hat 推出的 Java EE 应用服务器, 此探测器用于检测 JBoss AS 4.x/5.x/6.x 版本 特殊处理: - 自动从 JAR 路径推算 ...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0039. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JBossEAPDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class JBossEAPDetector
- 行数: 76
- 类级说明: JBoss EAP (Enterprise Application Platform) 探测器 标识类: org/jboss/modules/Main 版本获取: 通过 ClassLoader.getPackage("org.jboss.modules").getSpecificationVersion() JBoss EAP 是 JBoss AS 的商业版本, 基于 JBoss Modules 模块化系统启动 特殊处理: - JBos...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0040. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/JettyDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class JettyDetector
- 行数: 71
- 类级说明: Eclipse Jetty 服务器探测器 标识类: org/eclipse/jetty/server/Server 版本获取: 通过 ClassLoader.getPackage() 获取 org.eclipse.jetty.server 包的实现版本 Jetty 是一个轻量级的 Java Web 服务器和 Servlet 容器, 广泛用于嵌入式场景和微服务架构 (如 Eclipse IDE、Hadoop 等)

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0041. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/PasWebDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class PasWebDetector
- 行数: 57
- 类级说明: 普元 PasWeb 应用服务器探测器 标识类: com/primeton/pas/container/Server 版本获取: 通过反射调用 com.primeton.pas.container.util.ServerInfo.getServerNumber() PasWeb 是普元信息技术推出的国产 Java EE Web 应用服务器, 主要应用于国内企业级 SOA 和微服务架构场景 @Author LiuJM @Date 2023-...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0042. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ResinDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class ResinDetector
- 行数: 65
- 类级说明: Caucho Resin 服务器探测器 标识类: com/caucho/server/resin/Resin 版本获取: 读取 com.caucho.Version 类的静态字段 VERSION Resin 是 Caucho Technology 开发的高性能 Java 应用服务器, 以其高并发处理能力著称

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0043. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class ServerDetector
- 行数: 245
- 类级说明: 服务器探测器抽象基类 设计模式: 模板方法模式 (Template Method Pattern) 职责: 1. 定义服务器探测的统一接口规范 (isClassMatched + handleServerInfo) 2. 在探测到目标服务器后, 自动完成以下初始化流程: - 启用 Hook 钩子拦截 (HookHandler.enableHook) - 向云控中心注册当前 Agent (sendRegister) - 启动 CPU 监控...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public synchronized boolean handleServer(String className, ClassLoader classLoader, ProtectionDomain domain) {；public abstract boolean isClassMatched(String className);；public abstract boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain);；protected void sendRegister() {；public void call() {；public void run() {；public synchronized static void checkServerPolicy() {；public void logDetectError(String message, Throwable t) {；另有 3 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0044. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/ServerDetectorManager.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class ServerDetectorManager
- 行数: 122
- 类级说明: 服务器探测器管理器 (单例模式) 职责: 1. 统一管理和持有所有服务器探测器实例 2. 在 JVM 加载新类时, 遍历所有探测器检查是否匹配目标服务器的标识类 3. 一旦匹配成功, 触发对应探测器的初始化流程 支持的服务器类型 (共 14 种): - 主流服务器: Tomcat, Jetty, JBoss, JBoss EAP, WebLogic, WebSphere, Resin - 轻量级/嵌入式: Undertow, Sprin...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: private ServerDetectorManager() {；public static ServerDetectorManager getInstance() {；public void detectServer(String className, ClassLoader classLoader, ProtectionDomain domain) {；public boolean isClassMatched(String className) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0045. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/SpringbootDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class SpringbootDetector
- 行数: 47
- 类级说明: Spring Boot 启动方式标识探测器 标识类: org/apache/catalina/startup/Bootstrap 作用说明: - 此探测器不负责识别具体的服务器类型, 而是用于区分 Tomcat 的启动方式 - 当检测到 Bootstrap 类时, 说明是 Tomcat 标准启动方式 (通过 catalina.sh) - 如果此探测器未被触发 (即未加载 Bootstrap 类), 则说明是 Spring Boot 内嵌...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0046. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TomcatDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class TomcatDetector
- 行数: 102
- 类级说明: Tomcat 服务器探测器 标识类: org/apache/catalina/Server 版本获取: 通过反射调用 org.apache.catalina.util.ServerInfo.getServerNumber() 特殊处理: - JBoss/Wildfly 底层也使用 Tomcat 的 Catalina 容器, 因此需要额外判断 是否运行在 JBoss 环境中 (通过检查 ClassLoader 中是否存在 org.jbos...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {；private boolean isJboss(ClassLoader classLoader) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0047. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TongWeb7Detector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class TongWeb7Detector
- 行数: 57
- 类级说明: 东方通 TongWeb 7.x 应用服务器探测器 标识类: com/tongweb/catalina/Server 版本获取: 通过反射调用 com.tongweb.catalina.util.ServerInfo.getServerNumber() TongWeb 7.x 采用了与 Tomcat 类似的 Catalina 架构, 因此标识类路径与 TongWeb 6.x (Thor 内核) 不同 与 TongWebDetector 的...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0048. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/TongWebDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class TongWebDetector
- 行数: 61
- 类级说明: 东方通 TongWeb 应用服务器探测器 (旧版, 6.x 及以下) 标识类: com/tongweb/web/thor/Server 版本获取: 通过反射调用 com.tongweb.web.thor.util.ServerInfo.getServerNumber() TongWeb 是北京东方通科技推出的国产 Java EE 应用服务器, 通过了 Java EE 兼容性认证, 广泛应用于国内政府和金融行业 此探测器适用于 TongW...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0049. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/UndertowDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class UndertowDetector
- 行数: 71
- 类级说明: Undertow / Wildfly 服务器探测器 标识类: io/undertow/server/HttpHandler 版本获取: 通过反射调用 io.undertow.Version.getVersionString() Undertow 是 JBoss 开发的轻量级高性能 Web 服务器, 作为 Wildfly 应用服务器的默认 HTTP 处理引擎 与 JBoss EAP 的关系: - Wildfly 使用 Undertow 作...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0050. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/WeblogicDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class WeblogicDetector
- 行数: 66
- 类级说明: Oracle WebLogic 服务器探测器 标识类: weblogic/servlet/internal/WebAppServletContext 版本获取: 通过 ClassLoader.getPackage("weblogic").getImplementationVersion() WebLogic 是 Oracle 推出的商业 Java EE 应用服务器, 广泛用于企业级大型应用部署

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0051. `agent/java/engine/src/main/java/com/baidu/openrasp/detector/WebsphereDetector.java`
- 模块: 服务器探测
- 包名: `com.baidu.openrasp.detector`
- 类型: class WebsphereDetector, class IgnoreDTDEntityResolver
- 行数: 126
- 类级说明: IBM WebSphere Application Server 探测器 标识类: org/eclipse/core/launcher/Main (WebSphere 使用 Eclipse OSGi 框架启动) 版本获取: 解析 {WAS_INSTALL_ROOT}/properties/version/WAS.product XML 文件中的版本号 WebSphere 是 IBM 推出的企业级 Java EE 应用服务器 版本信息来源...

理解这个文件时, 先把它放回 `服务器探测` 模块。它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public boolean handleServerInfo(ClassLoader classLoader, ProtectionDomain domain) {；private Document getXMLDocument(String path) {；public InputSource resolveEntity(String publicId, String systemId) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0052. `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AnnotationScannerException.java`
- 模块: Java Agent Engine
- 包名: `com.baidu.openrasp.exceptions`
- 类型: class AnnotationScannerException
- 行数: 41
- 类级说明: 注解扫描异常类 职责: 在扫描 Java 类中的特定注解时, 如果发生异常则抛出此异常 使用场景: 当 RASP 需要扫描应用中的注解 (如 Servlet 注解) 时, 如果类加载或注解解析失败, 抛出此异常 @author anyang @create 2018/08/30

理解这个文件时, 先把它放回 `Java Agent Engine` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public AnnotationScannerException(Throwable cause) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0053. `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/AttachRaspException.java`
- 模块: Java Agent Engine
- 包名: `com.baidu.openrasp.exceptions`
- 类型: class AttachRaspException
- 行数: 48
- 类级说明: Attach 模式启动异常类 职责: 处理 RASP Agent 通过 Attach 机制动态加载到运行中的 JVM 时发生的异常 Attach 模式 vs Premain 模式: - Premain: JVM 启动时通过 -javaagent 参数加载, 是标准方式 - Attach: JVM 运行时通过 Attach API 动态加载, 用于已运行的应用 常见异常场景: - 目标 JVM 不支持 Attach API - Agent...

理解这个文件时, 先把它放回 `Java Agent Engine` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public AttachRaspException(String message) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0054. `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/ConfigLoadException.java`
- 模块: Java Agent Engine
- 包名: `com.baidu.openrasp.exceptions`
- 类型: class ConfigLoadException
- 行数: 64
- 类级说明: 配置加载异常类 职责: 在加载 RASP 配置文件 (openrasp.yml) 或云控下发配置时发生的错误 常见异常场景: - 配置文件格式错误 (YAML 语法不合法) - 配置项值类型不匹配 - 必要配置项缺失 - 配置文件读取权限不足 @author tyy @create 2017-09-21

理解这个文件时, 先把它放回 `Java Agent Engine` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public ConfigLoadException(String message, Throwable cause) {；public ConfigLoadException(Throwable cause) {；public ConfigLoadException(String message) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0055. `agent/java/engine/src/main/java/com/baidu/openrasp/exceptions/SecurityException.java`
- 模块: Java Agent Engine
- 包名: `com.baidu.openrasp.exceptions`
- 类型: class SecurityException
- 行数: 64
- 类级说明: 安全异常类 - 用于 Hook 点拦截 职责: 当 RASP 检测到恶意请求时, 通过抛出此异常来阻断攻击操作 设计特点: 1. 继承 RuntimeException, 无需显式捕获 2. 重写 getStackTrace() 返回空数组, 避免生成堆栈信息的性能开销 (安全拦截是高频操作, 堆栈生成代价较大) 3. 被 HookHandler 在检测到攻击时抛出, 由应用服务器的错误处理机制捕获 使用场景: HookHandler....

理解这个文件时, 先把它放回 `Java Agent Engine` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public SecurityException() {；public SecurityException(String message) {；public StackTraceElement[] getStackTrace() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0056. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/AbstractClassHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook`
- 类型: class AbstractClassHook
- 行数: 361
- 类级说明: Created by zhuming01 on 5/19/17. All rights reserved 用于向固定类的固定方法加钩子的类 不同的hook点根据自己的需求实现该抽象类

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isNecessary() {；public abstract boolean isClassMatched(String className);；public abstract String getType();；protected abstract void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException;；public byte[] transformClass(CtClass ctClass) {；public boolean couldIgnore() {；public boolean isLoadedByBootstrapLoader() {；public void setLoadedByBootstrapLoader(boolean loadedByBootstrapLoader) {；另有 11 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0057. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DNSHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook`
- 类型: class DNSHook
- 行数: 78
- 类级说明: Created by tyy on 6/21/17.

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkDNSLookup(String host) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0058. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/DeserializationHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook`
- 类型: class DeserializationHook
- 行数: 86
- 类级说明: Created by tyy on 6/21/17. 反序列化漏洞检测hook

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkDeserializationClass(ObjectStreamClass objectStreamClass) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0059. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JNDIHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook`
- 类型: class JNDIHook
- 行数: 78
- 类级说明: Created by tyy on 6/21/17.

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkJNDILookup(String name) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0060. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JspCompilationContextHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook`
- 类型: class JspCompilationContextHook
- 行数: 72
- 类级说明: JspCompilationContextHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0061. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/JstlImportHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook`
- 类型: class JstlImportHook
- 行数: 101
- 类级说明: Created by lanyuhang on 10/19/17. All rights reserved

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkJstlImport(String url) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0062. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/LogHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook`
- 类型: class LogHook
- 行数: 103
- 类级说明: 说明: 敏感日志检测hook点 作者: anyang @create: 2019/06/12 14:11

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkLogMessage(String type, Object message) {；private boolean checkClassName(String className) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0063. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/OgnlHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook`
- 类型: class OgnlHook
- 行数: 85
- 类级说明: Created by tyy on 6/21/17.

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkOgnlExpression(Object object) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0064. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/SocketHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook`
- 类型: class SocketHook
- 行数: 85
- 类级说明: Created by tyy on 17-11-17. 检测socket连接的hook点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkSocketHost(SocketAddress address) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0065. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/Struts2DispatcherHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook`
- 类型: class Struts2DispatcherHook
- 行数: 63
- 类级说明: Struts2DispatcherHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0066. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/WebDAVCopyResourceHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook`
- 类型: class WebDAVCopyResourceHook
- 行数: 95
- 类级说明: Created by lxk on 10/12/17. All rights reserved

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkWebdavCopyResource(Object webdavServlet, String source, String dest) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0067. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/dubbo/DubboPreRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.dubbo`
- 类型: class DubboPreRequestHook
- 行数: 58
- 类级说明: @author anyang 说明: dubbo请求预处理hook点 @date 2018/8/1315:13

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public DubboPreRequestHook() {；public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0068. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/dubbo/DubboRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.dubbo`
- 类型: class DubboRequestHook
- 行数: 93
- 类级说明: @author anyang 说明: dubbo的请求hook点 @date 2018/8/1315:13

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public DubboRequestHook() {；public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void getDubboRpcRequestParameters(Object object) {；public static void checkRequestEnd() {；public static boolean isWrapClass(Class clazz) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0069. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/FileDeleteHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class FileDeleteHook
- 行数: 67
- 类级说明: 说明: 任意文件删除hook点 作者: anyang @create: 2019/04/19 18:01

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkDeleteFile(File file) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0070. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/FileHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class FileHook
- 行数: 100
- 类级说明: Created by zhuming01 on 5/16/17. All rights reserved

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkListFiles(File file) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0071. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/FileInputStreamHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class FileInputStreamHook
- 行数: 97
- 类级说明: Created by zhuming01 on 5/31/17. All rights reserved

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkReadFile(File file) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0072. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/FileOutputStreamHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class FileOutputStreamHook
- 行数: 88
- 类级说明: Created by lxk on 6/8/17. <p> 文件输出流 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkWriteFile(File file) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0073. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/FileRandomAccessReadHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class FileRandomAccessReadHook
- 行数: 56
- 类级说明: 说明: RandomAccessFile 读文件 hook点 作者: anyang @create: 2019/05/28 17:08

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkReadFile(File file) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0074. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/FileRandomAccessWriteHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class FileRandomAccessWriteHook
- 行数: 58
- 类级说明: 说明: RandomAccessFile 写文件 hook点 作者: anyang @create: 2019/05/28 17:23

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkWriteFile(File file, String mode) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0075. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/FileRenameHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class FileRenameHook
- 行数: 77
- 类级说明: * 说明: 文件改名hook点 * @author anyang * @date 2018/7/23 10:54

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkFileRename(File source, File dest) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0076. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/FileUploadHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class FileUploadHook
- 行数: 95
- 类级说明: @author anyang 说明: 获取文件上传参数hook点 @date 2018/7/5 15:13

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void cacheFileUploadParam(Object object) {；private static String getCharSet(Object fileItem) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0077. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/FileUploadItemHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class FileUploadItemHook
- 行数: 111
- 类级说明: @author tyy 说明: 文件上传中的文件参数检测 @date 2019/9/18 15:13

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: protected Boolean initialValue() {；public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkFileItemWithBytes(Object item, byte[] content) {；public static void checkFileItemWithStream(Object item) {；public static void enableFileUploadHook() {；private static String getCharSet(Object fileItem) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0078. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/FileUploadSpringframeworkHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class FileUploadSpringframeworkHook
- 行数: 54
- 类级说明: springboot框架文件上传hook点 <p> 参考FileUploadItemHook @author jinlong-ghq

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkFileItemWithBytes(File dest) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0079. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/JerseyMultipart.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class JerseyMultipart
- 行数: 87
- 类级说明: 说明: Jersey 文件上传 作者: anyang @create: 2019/01/28 12:43

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkFileUpload(Object result) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0080. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/NioFilesDeleteHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class NioFilesDeleteHook
- 行数: 93
- 类级说明: nio files delete hook liergou 2020.8.4

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkDeleteFile(Object path) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0081. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/NioFilesListHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class NioFilesListHook
- 行数: 113
- 类级说明: NioFilesListHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkFileList(Object path) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0082. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/NioFilesReadHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class NioFilesReadHook
- 行数: 106
- 类级说明: nio files read and list hook liergou 2020.7.9

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkNioReadFile(Object path) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0083. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/NioFilesRenameHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class NioFilesRenameHook
- 行数: 146
- 类级说明: nio file move and copy and link hook liergou 2020.07.10

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkFileRename(Object pathSource, Object pathDest) {；public static void checkFileLink(Object pathDest, Object pathSource, String type) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0084. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/file/NioFilesWriteHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.file`
- 类型: class NioFilesWriteHook
- 行数: 95
- 类级说明: nio files write hook liergou 2020.7.9

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkNioWriteFile(Object path) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0085. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/ServerInputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server`
- 类型: class ServerInputHook
- 行数: 124
- 类级说明: Created by tyy on 18-2-11. 用于从服务器请求中获取 body 的 hook 点基类

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public static void onCharRead(int character, Object reader) {；public static void onCharRead(int ret, Object reader, char[] cbuf) {；public static void onCharRead(int ret, Object reader, char[] cbuf, int off) {；public static void onCharReadLine(String line, Object reader) {；public static void onInputStreamRead(int ret, Object inputStream) {；public static void onInputStreamRead(int ret, Object inputStream, byte[] bytes) {；public static void onInputStreamRead(int ret, Object inputStream, byte[] bytes, int offset) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0086. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/ServerOutputCloseHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server`
- 类型: class ServerOutputCloseHook
- 行数: 121
- 类级说明: Created by tyy on 17-12-13. 服务器 http 输出关闭 hook 点基类 用于向输出流中插入自定义内容

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；protected abstract void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException;；public static void appendResponseData(Object output) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0087. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/ServerParamHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server`
- 类型: class ServerParamHook
- 行数: 66
- 类级说明: Created by tyy on 18-2-11. 用于记录用户获取参数的 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public ServerParamHook() {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；protected abstract void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException;。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0088. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/ServerPreRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server`
- 类型: class ServerPreRequestHook
- 行数: 67
- 类级说明: Created by tyy on 18-2-8. 服务器请求预处理 hook 点基类

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public ServerPreRequestHook() {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；protected abstract void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException;。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0089. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/ServerRequestEndHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server`
- 类型: class ServerRequestEndHook
- 行数: 48
- 类级说明: 说明: 服务器的request end hook点 作者: anyang @create: 2019/05/31 17:22

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public ServerRequestEndHook() {；public String getType() {；public static void checkRequestEnd() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0090. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/ServerRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server`
- 类型: class ServerRequestHook
- 行数: 75
- 类级说明: Created by tyy on 18-2-8. 服务器请求 hook 点基类

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public ServerRequestHook() {；public String getType() {；public static void checkRequest(Object filter, Object request, Object response) {；public static void checkRequest(Object undertow, Object http) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0091. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/ServerResponseBodyHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server`
- 类型: class ServerResponseBodyHook
- 行数: 77
- 类级说明: @author anyang 说明: xss检测基类 @date 2018/8/15 15:37

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；protected static boolean isCheckXss() {；protected static boolean isCheckSensitive() {；protected static void checkBody(HashMap<String, Object> params, boolean isCheckXss, boolean isCheckSensitive) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0092. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/bes/BESHttpResponseHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.bes`
- 类型: class BESHttpResponseHook
- 行数: 39
- 类级说明: BESHttpResponseHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0093. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/bes/BESInputBufferHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.bes`
- 类型: class BESInputBufferHook
- 行数: 49
- 类级说明: BESInputBufferHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0094. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/bes/BESPreRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.bes`
- 类型: class BESPreRequestHook
- 行数: 43
- 类级说明: BESPreRequestHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0095. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/bes/BESRequestEndHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.bes`
- 类型: class BESRequestEndHook
- 行数: 41
- 类级说明: BESRequestEndHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0096. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/bes/BESRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.bes`
- 类型: class BESRequestHook
- 行数: 38
- 类级说明: BESRequestHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0097. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/bes/BESResponseBodyHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.bes`
- 类型: class BESResponseBodyHook
- 行数: 142
- 类级说明: BESResponseBodyHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void getBuffer(Object response, Object trunk) {；private static String getContentFromByteBuffer(ByteBuffer trunk, String enc) throws UnsupportedEncodingException {；private static String getContentFromByteTrunk(Object trunk, String enc) throws UnsupportedEncodingException {；public static void handleXssBlockBuffer(CheckParameter parameter, String script) throws UnsupportedEncodingException {；private static void writeContentToBuffer(Object buffer, byte[] content) throws UnsupportedEncodingException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0098. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/bes/BESwebFilterHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.bes`
- 类型: class BESwebFilterHook
- 行数: 47
- 类级说明: BESwebFilterHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0099. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/catalina/ApplicationFilterHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.catalina`
- 类型: class ApplicationFilterHook
- 行数: 56
- 类级说明: Created by tyy on 9/12/17. servlet过滤器hook类

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0100. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/catalina/CatalinaHttpInputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.catalina`
- 类型: class CatalinaHttpInputHook
- 行数: 80
- 类级说明: Created by zhuming01 on 7/5/17. All rights reserved

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0101. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/catalina/CatalinaOutputBufferHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.catalina`
- 类型: class CatalinaOutputBufferHook
- 行数: 48
- 类级说明: Created by tyy on 17-12-11. catalina 输出流关闭 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0102. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/catalina/CatalinaRequestEndHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.catalina`
- 类型: class CatalinaRequestEndHook
- 行数: 43
- 类级说明: 说明: tomcat requestEnd hook点 作者: anyang @create: 2019/05/31 17:24

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0103. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/catalina/CatalinaRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.catalina`
- 类型: class CatalinaRequestHook
- 行数: 48
- 类级说明: Created by tyy on 17-12-25. catalina 框架下的 request hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0104. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/catalina/CatalinaResponseBodyHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.catalina`
- 类型: class CatalinaResponseBodyHook
- 行数: 151
- 类级说明: @author anyang 说明: tomcat body_xss hook点 @date 2018/8/13 17:45

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void getBuffer(Object response, Object trunk) {；private static String getContentFromByteBuffer(ByteBuffer trunk, String enc) throws UnsupportedEncodingException {；private static String getContentFromByteTrunk(Object trunk, String enc) throws UnsupportedEncodingException {；public static void handleXssBlockBuffer(CheckParameter parameter, String script) throws UnsupportedEncodingException {；private static void writeContentToBuffer(Object buffer, byte[] content) throws UnsupportedEncodingException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0105. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/catalina/CoyoteAdapterHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.catalina`
- 类型: class CoyoteAdapterHook
- 行数: 62
- 类级说明: CoyoteAdapterHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public CoyoteAdapterHook() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0106. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/jetty/JettyBodyResponseHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.jetty`
- 类型: class JettyBodyResponseHook
- 行数: 110
- 类级说明: @author anyang 说明: jetty xss检测的hook点 @date 2018/8/1315:13

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void getJettyOutputBuffer(Object object) {；public static void getJetty9OutputBuffer(char[] buffer, int offset, int length) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0107. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/jetty/JettyHttpInputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.jetty`
- 类型: class JettyHttpInputHook
- 行数: 62
- 类级说明: Created by tyy on 9/25/17. 获取 jetty 请求 body 的 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0108. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/jetty/JettyHttpOutputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.jetty`
- 类型: class JettyHttpOutputHook
- 行数: 49
- 类级说明: Created by tyy on 17-12-13. jetty 输出流关闭 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0109. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/jetty/JettyRequestEndHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.jetty`
- 类型: class JettyRequestEndHook
- 行数: 44
- 类级说明: 说明: jetty request end hook点 作者: anyang @create: 2019/05/31 17:29

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0110. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/jetty/JettyRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.jetty`
- 类型: class JettyRequestHook
- 行数: 50
- 类级说明: Created by tyy on 17-12-25. jetty 下的 request hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0111. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/jetty/JettyServerHandleHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.jetty`
- 类型: class JettyServerHandleHook
- 行数: 69
- 类级说明: Created by tyy on 9/22/17. jetty请求的hook点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public JettyServerHandleHook() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0112. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/jetty/JettyServerHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.jetty`
- 类型: class JettyServerHook
- 行数: 61
- 类级说明: JettyServerHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public JettyServerHook() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0113. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/pasweb/PasWebApplicationFilterHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.pasweb`
- 类型: class PasWebApplicationFilterHook
- 行数: 41
- 类级说明: @Author LiuJM @Description PAS WEB servlet过滤器hook类 @Date 2023-10-12 @Version 1.0

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0114. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/pasweb/PasWebCoyoteAdapterHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.pasweb`
- 类型: class PasWebCoyoteAdapterHook
- 行数: 47
- 类级说明: PasWebCoyoteAdapterHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public PasWebCoyoteAdapterHook() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0115. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/pasweb/PasWebHttpInputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.pasweb`
- 类型: class PasWebHttpInputHook
- 行数: 66
- 类级说明: @Author LiuJM @Description //PAS WEB @Date 2023-10-12 @Version 1.0

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0116. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/pasweb/PasWebOutputBufferHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.pasweb`
- 类型: class PasWebOutputBufferHook
- 行数: 33
- 类级说明: @Author LiuJM @Description //PAS WEB 输出流关闭 hook 点 @Date 2023-10-12 @Version 1.0

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0117. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/pasweb/PasWebRequestEndHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.pasweb`
- 类型: class PasWebRequestEndHook
- 行数: 28
- 类级说明: @Author LiuJM @Description //PAS WEB requestEnd hook点 @Date 2023-10-12 @Version 1.0

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0118. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/pasweb/PasWebRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.pasweb`
- 类型: class PasWebRequestHook
- 行数: 33
- 类级说明: @Author LiuJM @Description PAS WEB request hook 点 @Date 2023-10-12 @Version 1.0

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0119. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/pasweb/PasWebResponseBodyHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.pasweb`
- 类型: class PasWebResponseBodyHook
- 行数: 136
- 类级说明: @Author LiuJM @Description PAS WEB body_xss hook点 @Date 2023-10-12 @Version 1.0

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void getBuffer(Object response, Object trunk) {；private static String getContentFromByteBuffer(ByteBuffer trunk, String enc) throws UnsupportedEncodingException {；private static String getContentFromByteTrunk(Object trunk, String enc) throws UnsupportedEncodingException {；public static void handleXssBlockBuffer(CheckParameter parameter, String script) throws UnsupportedEncodingException {；private static void writeContentToBuffer(Object buffer, byte[] content) throws UnsupportedEncodingException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0120. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/resin/ResinHttpInputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.resin`
- 类型: class ResinHttpInputHook
- 行数: 70
- 类级说明: Created by tyy on 18-2-11. 获取 resin 请求 body 的 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0121. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/resin/ResinOutputCloseHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.resin`
- 类型: class ResinOutputCloseHook
- 行数: 53
- 类级说明: Created by tyy on 18-2-11. resin 响应关闭 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0122. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/resin/ResinParseParamHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.resin`
- 类型: class ResinParseParamHook
- 行数: 53
- 类级说明: Created by tyy on 18-2-11. resin 解析参数的 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0123. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/resin/ResinPreRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.resin`
- 类型: class ResinPreRequestHook
- 行数: 49
- 类级说明: Created by tyy on 18-2-11. resin 服务器请求预处理 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0124. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/resin/ResinRequestEndHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.resin`
- 类型: class ResinRequestEndHook
- 行数: 50
- 类级说明: 说明: resin request end hook点 作者: anyang @create: 2019/05/31 17:31

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0125. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/resin/ResinRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.resin`
- 类型: class ResinRequestHook
- 行数: 63
- 类级说明: Created by tyy on 18-2-11. resin 请求处理 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0126. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/resin/ResinResponseBodyHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.resin`
- 类型: class ResinResponseBodyHook
- 行数: 78
- 类级说明: @author anyang 说明: resin body_xss hook点 @date 2018/8/7 19:27

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void getResinOutputBuffer(char[] buffer, int len, boolean isOutputStreamOnly) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0127. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/spring/SpringFormContentHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.spring`
- 类型: class SpringFormContentHook
- 行数: 49
- 类级说明: Created by tyy on 19-11-12. 针对 Spring 对 PUT/PATCH/DELETE 等请求方法的 x-www-form-urlencoded 参数解析的 hook

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void rebuildRequest(Object requestWrapper) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0128. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb/TongwebFilterHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb`
- 类型: class TongwebFilterHook
- 行数: 42
- 类级说明: 说明: Tongweb ApplicationFilterChain 处理hook 作者: Baimo @create: 2019/06/10

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0129. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb/TongwebHttpResponseHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb`
- 类型: class TongwebHttpResponseHook
- 行数: 34
- 类级说明: 说明: 插入Tongweb服务器应答处理hook 作者: Baimo @create: 2019/06/10

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0130. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb/TongwebInputBufferHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb`
- 类型: class TongwebInputBufferHook
- 行数: 45
- 类级说明: 说明: 插入Tongweb获取请求body处理hook 作者: Baimo @create: 2019/06/11

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0131. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb/TongwebPreRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb`
- 类型: class TongwebPreRequestHook
- 行数: 38
- 类级说明: 说明: Tongweb ServerPreRequestHook 处理hook，会执行onParseParameters 进行预处理 作者: Baimo @create: 2019/06/18

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0132. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb/TongwebRequestEndHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb`
- 类型: class TongwebRequestEndHook
- 行数: 39
- 类级说明: TongwebRequestEndHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0133. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb/TongwebRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb`
- 类型: class TongwebRequestHook
- 行数: 33
- 类级说明: 说明: 插入Tongweb获取request请求处理hook 作者: Baimo @create: 2019/06/11

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0134. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb/TongwebResponseBodyHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb`
- 类型: class TongwebResponseBodyHook
- 行数: 65
- 类级说明: 说明: Tongweb body_xss hook点 作者: Baimo @create: 2019/06/19

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void getBufferFromByteArray(byte[] buf, int off, int cnt) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0135. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb7/Tongweb7ApplicationFilterHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb7`
- 类型: class Tongweb7ApplicationFilterHook
- 行数: 41
- 类级说明: 说明: Tongweb ApplicationFilterChain 处理hook 作者: zxl @create: 2022-01-01

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0136. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb7/Tongweb7CoyoteAdapterHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb7`
- 类型: class Tongweb7CoyoteAdapterHook
- 行数: 41
- 类级说明: 说明: Tongweb ServerPreRequestHook 处理hook，会执行onParseParameters 进行预处理 作者: zxl @create: 2022-01-01

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public Tongweb7CoyoteAdapterHook() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0137. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb7/Tongweb7HttpInputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb7`
- 类型: class Tongweb7HttpInputHook
- 行数: 63
- 类级说明: 说明: 插入Tongweb获取请求body处理hook 作者: zxl @create: 2022-01-01

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0138. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb7/Tongweb7OutputBufferHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb7`
- 类型: class Tongweb7OutputBufferHook
- 行数: 27
- 类级说明: 说明: 输出流关闭 hook 点 作者: zxl @create: 2022-01-01

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0139. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb7/Tongweb7RequestEndHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb7`
- 类型: class Tongweb7RequestEndHook
- 行数: 41
- 类级说明: Tongweb7RequestEndHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0140. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb7/Tongweb7RequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb7`
- 类型: class Tongweb7RequestHook
- 行数: 32
- 类级说明: 说明: 插入Tongweb7获取request请求处理hook 作者: zxl @create: 2022-01-01

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0141. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/tongweb7/Tongweb7ResponseBodyHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.tongweb7`
- 类型: class Tongweb7ResponseBodyHook
- 行数: 138
- 类级说明: 说明: Tongweb body_xss hook点 作者: zxl @create: 2022-01-01

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void getBuffer(Object response, Object trunk) {；private static String getContentFromByteBuffer(ByteBuffer trunk, String enc) throws UnsupportedEncodingException {；private static String getContentFromByteTrunk(Object trunk, String enc) throws UnsupportedEncodingException {；public static void handleXssBlockBuffer(CheckParameter parameter, String script) throws UnsupportedEncodingException {；private static void writeContentToBuffer(Object buffer, byte[] content) throws UnsupportedEncodingException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0142. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/weblogic/WeblogicHttpInputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.weblogic`
- 类型: class WeblogicHttpInputHook
- 行数: 53
- 类级说明: @author anyang 说明: 获取weblogic的请求body @date 2018/8/27 20:29

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0143. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/weblogic/WeblogicHttpOutputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.weblogic`
- 类型: class WeblogicHttpOutputHook
- 行数: 47
- 类级说明: 说明: 插入用户自定义脚本 作者: anyang @create: 2018/09/05 13:54

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0144. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/weblogic/WeblogicParseParamHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.weblogic`
- 类型: class WeblogicParseParamHook
- 行数: 50
- 类级说明: WeblogicParseParamHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0145. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/weblogic/WeblogicPreRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.weblogic`
- 类型: class WeblogicPreRequestHook
- 行数: 48
- 类级说明: WeblogicPreRequestHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0146. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/weblogic/WeblogicRequestEndHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.weblogic`
- 类型: class WeblogicRequestEndHook
- 行数: 44
- 类级说明: 说明: weblogic request end hook 点 作者: anyang @create: 2019/05/31 17:33

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0147. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/weblogic/WeblogicRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.weblogic`
- 类型: class WeblogicRequestHook
- 行数: 63
- 类级说明: WeblogicRequestHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0148. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/weblogic/WeblogicResponseBodyHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.weblogic`
- 类型: class WeblogicResponseBodyHook
- 行数: 75
- 类级说明: 说明: weblogic的xss检测hook点 作者: anyang @create: 2018/09/05 15:06

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void getWeblogicOutputBuffer(CharBuffer buffer) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0149. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/websphere/WebsphereHttpInputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.websphere`
- 类型: class WebsphereHttpInputHook
- 行数: 49
- 类级说明: @author anyang 说明: 获取websphere的body @date 2018/8/13 17:18

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0150. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/websphere/WebsphereHttpOutputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.websphere`
- 类型: class WebsphereHttpOutputHook
- 行数: 48
- 类级说明: @author anyang 说明: websphere 响应关闭 hook 点 @date 2018/8/13 17:45

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0151. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/websphere/WebsphereParseParamHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.websphere`
- 类型: class WebsphereParseParamHook
- 行数: 42
- 类级说明: @author anyang 说明: websphere参数解析hook点 @date 2018/8/13 15:32

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0152. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/websphere/WebspherePreRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.websphere`
- 类型: class WebspherePreRequestHook
- 行数: 47
- 类级说明: @author anyang 说明: websphere请求预处理hook点 @date 2018/8/13 15:13

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public WebspherePreRequestHook() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0153. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/websphere/WebsphereRequestEndHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.websphere`
- 类型: class WebsphereRequestEndHook
- 行数: 51
- 类级说明: 说明: websphere request end hook点 作者: anyang @create: 2019/05/31 17:35

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0154. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/websphere/WebsphereRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.websphere`
- 类型: class WebsphereRequestHook
- 行数: 54
- 类级说明: @author anyang 说明: websphere请求hook点 @date 2018/8/13 15:13

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0155. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/websphere/WebsphereResponseBodyHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.websphere`
- 类型: class WebsphereResponseBodyHook
- 行数: 79
- 类级说明: @author anyang 说明: websphere的xss检测hook点 @date 2018/8/15 14:18

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void getWebsphereOutputBuffer(Object object) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0156. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/wildfly/UndertowInputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.wildfly`
- 类型: class UndertowInputHook
- 行数: 56
- 类级说明: Created by izpz on 18-10-26. <p> 获取undertow body

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0157. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/wildfly/UndertowOutputHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.wildfly`
- 类型: class UndertowOutputHook
- 行数: 53
- 类级说明: Created by izpz on 18-10-26. <p> undertow 输出流关闭 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0158. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/wildfly/UndertowParamHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.wildfly`
- 类型: class UndertowParamHook
- 行数: 47
- 类级说明: Created by izpz on 18-10-26. <p> wildfly 解析参数的 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0159. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/wildfly/UndertowPreRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.wildfly`
- 类型: class UndertowPreRequestHook
- 行数: 55
- 类级说明: Created by izpz on 18-10-26. <p> wildfly 请求预处理hook点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0160. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/wildfly/UndertowRequestEndHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.wildfly`
- 类型: class UndertowRequestEndHook
- 行数: 43
- 类级说明: 说明: undertow request end hook 点 作者: anyang @create: 2019/05/31 17:36

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0161. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/wildfly/UndertowRequestHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.wildfly`
- 类型: class UndertowRequestHook
- 行数: 56
- 类级说明: Created by izpz on 18-10-26. <p> wildfly 请求解析的 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0162. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/wildfly/UndertowResponseBodyHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.server.wildfly`
- 类型: class UndertowResponseBodyHook
- 行数: 97
- 类级说明: 说明: undertow body-xss hook点 作者: anyang @create: 2019/02/22 11:27

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void getUndertowOutputBuffer(CharBuffer buffer) {；public static void getUndertowOutputBuffer(String buffer, int off, int len) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0163. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/sql/AbstractSqlHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.sql`
- 类型: class AbstractSqlHook, enum SqlType
- 行数: 162
- 类级说明: Created by tyy on 17-11-6. <p> sql相关hook点的基类

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public void setType(SqlType type) {；public String[] getExceptions() {；public void setExceptions(String[] exceptions) {；public void addCatch(CtClass ctClass, String methodName, String[] descs) throws NotFoundException, CannotCompileException {；public void addCatch(CtClass ctClass, String methodName, String desc, String query) throws NotFoundException, CannotCompileException {；public static boolean checkSqlException(SQLException e) {；public static void checkSQLErrorCode(String server, SQLException e, String query) {；static String filterErrorCode(SQLException e, String server) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0164. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/sql/HQLHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.sql`
- 类型: class HQLHook
- 行数: 63
- 类级说明: 说明: hibernate hql 检测hook点 作者: anyang @create: 2019/05/30 12:02

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkHQL(String query) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0165. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/sql/MongoConnectionHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.sql`
- 类型: class MongoConnectionHook
- 行数: 173
- 类级说明: 说明: mongo 连接检测 作者: anyang @create: 2019/05/14 15:05

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkSqlConnection(Object server, List<Object> mongoCredentials) {；public static void checkSqlConnection(List<Object> servers, List<Object> mongoCredentials) {；public static void checkSqlConnection(Object mongoURI) {；public static void check(String username, String password, List<String> hosts, List<Integer> ports, String connectionString, String url) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0166. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/sql/MongoSQLHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.sql`
- 类型: class MongoSQLHook
- 行数: 149
- 类级说明: 说明: MongoDB的增删改查hook点 作者: anyang @create: 2019/05/13 11:45

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkOperation(String server, String className, String methodName, Object operation) {；public static void checkUpdate(String server, String className, String methodName, Object object, Object operation) {；public static void checkAggregate(String server, String className, String methodName, Object operation) {；public static void checkSQL(String server, String className, String methodName, String query) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0167. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/sql/SQLConnectionHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.sql`
- 类型: class SQLConnectionHook
- 行数: 154
- 类级说明: 说明: 检测mysql的access deny异常的hook点 作者: anyang @create: 2019/02/14 11:43

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkSQLErrorCode(String server, SQLException e, Object[] object) {；public void addCatch(CtClass ctClass, String methodName, String desc) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0168. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/sql/SQLDriverManagerHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.sql`
- 类型: class SQLDriverManagerHook
- 行数: 148
- 类级说明: Created by lxk on 7/6/17. All rights reserved

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: protected Boolean initialValue() {；public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkSqlConnectionOnEnter(String url, Properties properties) {；public static void checkSqlConnectionOnExit(Connection connection, String url, Properties properties) {；public static void onConnectionExit() {；public static void checkSqlConnection(String url, Properties properties) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0169. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/sql/SQLPreparedStatementHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.sql`
- 类型: class SQLPreparedStatementHook
- 行数: 165
- 类级说明: Created by tyy on 18-4-28. <p> sql Prepare 查询 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；private void hookSqlPreparedStatementMethod(CtClass ctClass) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0170. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/sql/SQLResultSetHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.sql`
- 类型: class SQLResultSetHook
- 行数: 154
- 类级说明: Created by tyy on 17-11-6. 为检测慢查询添加便利 sql 查询结果的 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；private void hookSqlResultMethod(CtClass ctClass) throws NotFoundException, CannotCompileException {；public static void checkSqlQueryResult(String server, Object sqlResultSet) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0171. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/sql/SQLStatementHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.sql`
- 类型: class SQLStatementHook
- 行数: 167
- 类级说明: Created by zhuming01 on 7/18/17. All rights reserved

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；private void hookSqlStatementMethod(CtClass ctClass) throws NotFoundException, CannotCompileException {；public static void checkSQL(String server, Object statement, String stmt) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0172. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/sql/SqlConnectionPreparedHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.sql`
- 类型: class SqlConnectionPreparedHook
- 行数: 138
- 类级说明: SqlConnectionPreparedHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；private void insertBeforeAndAddCatch(CtClass ctClass, String methodName, String desc, String insertSrc) throws NotFoundException, CannotCompileException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0173. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/ssrf/AbstractSSRFHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.ssrf`
- 类型: class AbstractSSRFHook
- 行数: 96
- 类级说明: Created by tyy on 17-12-9. <p> SSRF hook点基类

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；static void checkHttpUrl(String url, String hostname, String port, String function) {；static void checkHttpUrl(HashMap<String, Object> params) {；static HashMap<String, Object> getSsrfParam(String url, String hostname, String port, String function) {；public static LinkedList<String> getIpList(String hostname) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0174. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/ssrf/CommonHttpClientHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.ssrf`
- 类型: class CommonHttpClientHook
- 行数: 76
- 类级说明: Created by tyy on 17-12-7. <p> commons-httpclinet 框架的 http 请求 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkHttpConnection(Object object, String url) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0175. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/ssrf/HttpClientHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.ssrf`
- 类型: class HttpClientHook
- 行数: 183
- 类级说明: Created by tyy on 17-12-8. <p> httpclient 框架的请求 http 的 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: protected Boolean initialValue() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void exitCheck(Object uriValue, Object response) {；private static HashMap<String, Object> getSsrfParam(Object value) {；private static HashMap<String, Object> getSsrfParamFromURI(URI uri) {；private static HashMap<String, Object> getSsrfParamFromHostValue(Object host) {；public static void checkHttpHost(Object host) {；另有 1 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0176. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/ssrf/OkHttpHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.ssrf`
- 类型: class OkHttpHook
- 行数: 95
- 类级说明: 说明: okhttp的ssrf检测hook点 作者: anyang @create: 2018/10/09 19:40

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkOkHttpUrl(Object request) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0177. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/ssrf/URLConnectionHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.ssrf`
- 类型: class URLConnectionHook
- 行数: 139
- 类级说明: Created by tyy on 17-12-7. <p> jdk 中进行 http 请求的 hook 点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: protected Boolean initialValue() {；protected Boolean initialValue() {；protected HashMap<String, Object> initialValue() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void onExit(Object urlConnection) {；private static HashMap<String, Object> getSsrfParamWithURL(URL url) {；public static void checkHttpConnection(URLConnection urlConnection) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0178. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/ssrf/WeblogicUDDIHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.ssrf`
- 类型: class WeblogicUDDIHook
- 行数: 73
- 类级说明: WeblogicUDDIHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void getURL(String weblogicURL) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0179. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/ssrf/redirect/AbstractRedirectHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.ssrf.redirect`
- 类型: class AbstractRedirectHook
- 行数: 91
- 类级说明: AbstractRedirectHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0180. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/ssrf/redirect/HttpClientRedirectHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.ssrf.redirect`
- 类型: class HttpClientRedirectHook
- 行数: 65
- 类级说明: HttpClientRedirectHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: protected URI initialValue() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void cacheHttpRedirect(Object uri) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0181. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/ssrf/redirect/URLConnectionRedirectHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.ssrf.redirect`
- 类型: class URLConnectionRedirectHook
- 行数: 53
- 类级说明: URLConnectionRedirectHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: protected URL initialValue() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void cacheHttpRedirect(Object connection, Object isRedirect) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0182. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/system/ClassLoaderHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.system`
- 类型: class ClassLoaderHook
- 行数: 38
- 类级说明: ClassLoaderHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0183. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/system/LoadLibraryHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.system`
- 类型: class LoadLibraryHook
- 行数: 78
- 类级说明: Created by tyy on 19-7-23. hook 系统加载

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: protected Boolean initialValue() {；public String getType() {；public static void closeCheckSystemLoad() {；public static void checkSystemLoadFile(File libFile) {；public static void checkSystemLoadPath(String libPath) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0184. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/system/NativeLoaderHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.system`
- 类型: class NativeLoaderHook
- 行数: 33
- 类级说明: NativeLoaderHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0185. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/system/ProcessBuilderHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.system`
- 类型: class ProcessBuilderHook
- 行数: 171
- 类级说明: Created by zhuming01 on 5/17/17. All rights reserved

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkCommand(byte[] command, byte[] args, final byte[] envBlock) {；public static void checkCommand(String[] command, String envBlock) {；public static void checkCommand(List<String> command, List<String> env) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0186. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/xxe/DisableDom4jXxeEntity.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.xxe`
- 类型: class DisableDom4jXxeEntity
- 行数: 59
- 类级说明: 说明: 关闭dom4j的XXE entity 作者: anyang @create: 2019/04/30 15:21

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void setFeature(Object reader) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0187. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/xxe/DisableDomXxeEntity.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.xxe`
- 类型: class DisableDomXxeEntity
- 行数: 62
- 类级说明: 说明: 关闭DocumentBuilderFactory的XXE entity 作者: anyang @create: 2019/04/30 14:35

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void setFeature(Object parser) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0188. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/xxe/DisableJdomXxeEntity.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.xxe`
- 类型: class DisableJdomXxeEntity
- 行数: 61
- 类级说明: 说明: 关闭jdom的XXE entity 作者: anyang @create: 2019/04/30 15:10

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void setFeature(Object builder) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0189. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/xxe/DisableSaxXxeEntity.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.xxe`
- 类型: class DisableSaxXxeEntity
- 行数: 62
- 类级说明: 说明: 关闭sax的XXE entity 作者: anyang @create: 2019/04/30 15:07

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void setFeature(Object factory) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0190. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/xxe/DisableStaxXxeEntity.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.xxe`
- 类型: class DisableStaxXxeEntity
- 行数: 64
- 类级说明: 说明: 关闭stax的XXE entity 作者: anyang @create: 2019/04/30 15:25

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void setFeature(Object factory) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0191. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/xxe/DisableXxeEntity.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.xxe`
- 类型: class DisableXxeEntity
- 行数: 79
- 类级说明: 说明: 关闭XML的外部实体引用 作者: anyang @create: 2019/04/30 14:48

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public String getType() {；protected static String getAction() {；protected static boolean getStatus(String type) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0192. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/xxe/IBMXmlHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.xxe`
- 类型: class IBMXmlHook
- 行数: 53
- 类级说明: 说明: websphere stax hook 点 作者: anyang @create: 2019/05/24 18:54

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkXXE(String expandedSystemId) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0193. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/xxe/WoodStoxHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.xxe`
- 类型: class WoodStoxHook
- 行数: 61
- 类级说明: 说明: woodStox解析xxe 作者: anyang @create: 2019/05/16 15:53

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: public boolean isClassMatched(String className) {；public String getType() {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkXXE(Object entity) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0194. `agent/java/engine/src/main/java/com/baidu/openrasp/hook/xxe/XXEHook.java`
- 模块: Java Agent Hook
- 包名: `com.baidu.openrasp.hook.xxe`
- 类型: class XXEHook
- 行数: 109
- 类级说明: Created by lxk on 6/1/17. XXE漏洞检测hook点

理解这个文件时, 先把它放回 `Java Agent Hook` 模块。它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。 阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。 当前可抽取的方法线索包括: protected HashSet<String> initialValue() {；public static HashSet<String> getLocalExpandedSystemIds() {；public static void resetLocalExpandedSystemIds() {；public String getType() {；public boolean isClassMatched(String className) {；protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {；public static void checkXXE(String expandedSystemId) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0195. `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/BurstFilter.java`
- 模块: 日志系统
- 包名: `com.baidu.openrasp.messaging`
- 类型: class BurstFilter, class TokenBucket
- 行数: 135
- 类级说明: 日志限速过滤器 (令牌桶算法) 职责: 使用令牌桶 (Token Bucket) 算法限制日志输出频率, 防止在攻击高峰期产生过多日志导致磁盘空间或网络带宽耗尽 工作原理: 1. 初始化时创建容量为 maxBurst 的令牌桶 2. 每条日志消费一个令牌 3. 当令牌用尽时, 后续日志被拒绝 (返回 DENY) 4. 经过 refillInterval 秒后, 令牌桶自动重置为满容量 配置参数: - maxBurst: 令牌桶最大容量 ...

理解这个文件时, 先把它放回 `日志系统` 模块。它属于日志链路, 需要关注日志分类、限流、远程发送和失败降级。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public long getRefillAmount() {；public void setRefillAmount(long refillAmount) {；public long getRefillInterval() {；public void setRefillInterval(long refillInterval) {；public long getMaxBurst() {；public void setMaxBurst(long maxBurst) {；public TokenBucket(long refillInterval, long capacity) {；public synchronized boolean consume() {；另有 2 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0196. `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/ErrorType.java`
- 模块: 日志系统
- 包名: `com.baidu.openrasp.messaging`
- 类型: enum ErrorType
- 行数: 110
- 类级说明: RASP 错误类型枚举 定义了 RASP 系统中所有可能的错误类型, 每种类型包含: - code: 错误编码 (20001-20016), 用于日志和云控中心识别 - message: 错误描述信息 错误分类: - 20001-20002: 基础运行时错误 (文件监控、通用错误) - 20004-20007: 配置和插件相关错误 - 20008-20011: 云控通信相关错误 (注册、心跳、统计、日志上传) - 20012-20016...

理解这个文件时, 先把它放回 `日志系统` 模块。它属于日志链路, 需要关注日志分类、限流、远程发送和失败降级。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public int getCode() {；public String getMessage() {；public String toString() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0197. `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/ExceptionModel.java`
- 模块: 日志系统
- 包名: `com.baidu.openrasp.messaging`
- 类型: class ExceptionModel
- 行数: 51
- 类级说明: 异常信息模型 职责: 封装 RASP 系统中的结构化错误信息, 包含: - errorType: 错误类型枚举, 包含错误编码 - message: 具体的错误描述信息 用途: 1. 作为 Log4j LoggingEvent 的 message 对象 2. HttpAppender 在上传日志时, 从此对象提取错误编码和消息 3. toString() 输出格式: [E编码] 消息 使用示例: LOGGER.warn(new Exce...

理解这个文件时, 先把它放回 `日志系统` 模块。它属于日志链路, 需要关注日志分类、限流、远程发送和失败降级。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public ExceptionModel(ErrorType errorType, String message) {；public String getMessage() {；public ErrorType getErrorType() {；public String toString() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0198. `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/HttpClient.java`
- 模块: 日志系统
- 包名: `com.baidu.openrasp.messaging`
- 类型: class HttpClient
- 行数: 103
- 类级说明: HTTP 客户端工具类 职责: 提供简单的 HTTP POST 请求能力, 用于向外部系统推送告警信息 特性: - 支持 HTTPS 连接 (可配置跳过证书验证) - 使用 application/json 作为请求内容类型 - 支持 Keep-Alive 连接复用 注意: 此类是独立的 HTTP 工具类, 与 CloudHttp 不同: - CloudHttp: 用于云控中心通信, 包含认证头和 GZIP 解压 - HttpClien...

理解这个文件时, 先把它放回 `日志系统` 模块。它属于日志链路, 需要关注日志分类、限流、远程发送和失败降级。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public HttpClient() {；protected void request(String requestUrl, String attackInfoJson, int connectionTimeout, int readTimeout) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0199. `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/LogConfig.java`
- 模块: 日志系统
- 包名: `com.baidu.openrasp.messaging`
- 类型: class LogConfig
- 行数: 87
- 类级说明: 日志配置管理器 职责: 1. 初始化 Log4j 日志系统, 创建四种日志文件的 Appender: - rasp.log: RASP 运行日志 - alarm.log: 攻击告警日志 - policy_alarm.log: 策略违规告警日志 - plugin.log: 插件运行日志 2. 为所有 Appender 添加限速过滤器 (BurstFilter) 3. 管理 Syslog 远程日志功能的开启和关闭 调用时机: Engine ...

理解这个文件时, 先把它放回 `日志系统` 模块。它属于日志链路, 需要关注日志分类、限流、远程发送和失败降级。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static void ConfigFileAppender() throws Exception {；public static void syslogManager() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0200. `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/LogTool.java`
- 模块: 日志系统
- 包名: `com.baidu.openrasp.messaging`
- 类型: class LogTool
- 行数: 115
- 类级说明: 日志工具类 职责: 1. 提供统一的日志记录接口, 封装 Log4j Logger 2. 区分两种日志级别: - trace 系列: 仅在 debug 模式下输出, 用于调试信息 - warn/error 系列: 始终输出, 用于生产环境错误记录 3. 将错误信息封装为 ExceptionModel 对象, 包含错误类型编码 日志流向: LogTool.warn/error() -> Log4j Logger (ExceptionMod...

理解这个文件时, 先把它放回 `日志系统` 模块。它属于日志链路, 需要关注日志分类、限流、远程发送和失败降级。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static void traceWarn(ErrorType errorType, String message, Throwable t) {；public static void traceError(ErrorType errorType, String message, Throwable t) {；public static void traceInfo(String message) {；public static void traceWarn(ErrorType errorType, String message) {；public static void traceError(ErrorType errorType, String message) {；public static void traceHookWarn(String message, Throwable t) {；public static void warn(ErrorType errorType, String message, Throwable t) {；public static void error(ErrorType errorType, String message, Throwable t) {；另有 2 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0201. `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/OpenraspDailyRollingFileAppender.java`
- 模块: 日志系统
- 包名: `com.baidu.openrasp.messaging`
- 类型: class OpenraspDailyRollingFileAppender, class OpenraspRollingCalendar
- 行数: 463
- 类级说明: 该文件没有可抽取的类级 Javadoc, 需要结合类型名、包名和调用方理解。

理解这个文件时, 先把它放回 `日志系统` 模块。它属于日志链路, 需要关注日志分类、限流、远程发送和失败降级。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public OpenraspDailyRollingFileAppender() {；public int getMaxBackupIndex() {；public void setMaxBackupIndex(int maxBackupIndex) {；public void setDatePattern(String pattern) {；public String getDatePattern() {；public void activateOptions() {；void printPeriodicity(int type) {；int computeCheckPeriod() {；另有 9 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0202. `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/SyslogTcpAppender.java`
- 模块: 日志系统
- 包名: `com.baidu.openrasp.messaging`
- 类型: class SyslogTcpAppender, class Connector
- 行数: 799
- 类级说明: 该类基于 Log4j AppenderSkeleton 改造远程日志发送能力, 负责维护 syslog facility、远端地址端口、重连线程和可选 header。 append() 写入失败时会进入错误处理和重连流程, 不能在业务请求线程中长时间阻塞。

理解这个文件时, 先把它放回 `日志系统` 模块。它属于日志链路, 需要关注日志分类、限流、远程发送和失败降级。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public SyslogTcpAppender() {；public SyslogTcpAppender(InetAddress address, int port, int syslogFacility, Layout layout) {；public SyslogTcpAppender(String host, int port, int syslogFacility, Layout layout) {；public void activateOptions() {；synchronized public void close() {；private void initSyslogFacilityStr() {；static String getFacilityString(int syslogFacility) {；static int getFacility(String facilityName) {；另有 27 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0203. `agent/java/engine/src/main/java/com/baidu/openrasp/messaging/SyslogTcpWriter.java`
- 模块: 日志系统
- 包名: `com.baidu.openrasp.messaging`
- 类型: class SyslogTcpWriter
- 行数: 77
- 类级说明: SyslogTcpWriter 运行日志、异常日志、告警日志和限流发送。

理解这个文件时, 先把它放回 `日志系统` 模块。它属于日志链路, 需要关注日志分类、限流、远程发送和失败降级。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public SyslogTcpWriter(OutputStream out, String charsetName, int syslogFacility) throws UnsupportedEncodingException {；public SyslogTcpWriter(OutputStream out, int syslogFacility) {；public SyslogTcpWriter(OutputStream out, Charset cs, int syslogFacility) {；public SyslogTcpWriter(OutputStream out, CharsetEncoder enc, int syslogFacility) {；public void setLevel(int level) {；public void setSyslogFacility(int syslogFacility) {；public void writeString(String string) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0204. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AbstractChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker`
- 类型: class AbstractChecker
- 行数: 83
- 类级说明: Created by tyy on 17-11-20. hook点参数检测接口

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public AbstractChecker() {；public AbstractChecker(boolean canBlock) {；public boolean check(CheckParameter checkParameter) {；public void addCheckEventListener(CheckEventListener listener) {；public void dispatchCheckEvent(EventInfo info) {；public boolean isCanBlock() {；public void setCanBlock(boolean canBlock) {；public abstract List<EventInfo> checkParam(CheckParameter checkParameter);。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0205. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackCheckListener.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker`
- 类型: class AttackCheckListener
- 行数: 36
- 类级说明: Created by tyy on 17-11-22. 攻击检测事件监听器

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void onCheckUpdate(EventInfo info) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0206. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/AttackChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker`
- 类型: class AttackChecker
- 行数: 36
- 类级说明: Created by tyy on 17-11-27. 攻击类型 hook 点检测

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public AttackChecker() {；public AttackChecker(boolean canBlock) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0207. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckParameter.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker`
- 类型: class CheckParameter, enum Type
- 行数: 166
- 类级说明: Created by tyy on 3/31/17. 用于转化hook参数和filter所需要的参数

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public String getName() {；public Checker getChecker() {；public Integer getCode() {；public String toString() {；public CheckParameter(Type type, Map params) {；public CheckParameter(Type type, Map params, AbstractRequest request) {；public Object getParam(String key) {；public Type getType() {；另有 4 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0208. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/Checker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker`
- 类型: interface Checker
- 行数: 40
- 类级说明: Created by tyy on 17-11-22. hook点检测接口

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: boolean check(CheckParameter parameter);。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0209. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckerManager.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker`
- 类型: class CheckerManager
- 行数: 46
- 类级说明: Created by tyy on 17-11-20. 用于管理 hook 点参数的检测

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public synchronized static void init() throws Exception {；public synchronized static void release() {；public static boolean check(Type type, CheckParameter parameter) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0210. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/ConfigurableChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.local`
- 类型: class ConfigurableChecker
- 行数: 133
- 类级说明: Created by tyy on 17-12-21. 检测内容可以通过 json 配置

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static String getActionElement(JsonObject config, String key) {；public static JsonArray getJsonObjectAsArray(JsonObject config, String key, String subKey) {；public static HashMap<String, Boolean> getJsonObjectAsMap(JsonObject config, String key, String subKey) {；public static HashMap<String, Integer> getJsonObjectAsIntMap(JsonObject config, String key, String subKey) {；public static String getStringElement(JsonObject config, String key, String subKey) {；public static JsonElement getElement(JsonObject config, String key, String subKey) {；public static int getIntElement(JsonObject config, String key, String subKey) {；public static void logJsonError(Exception e) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0211. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/SqlResultChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.local`
- 类型: class SqlResultChecker
- 行数: 56
- 类级说明: Created by tyy on 17-11-20. sql查询结果检测

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public SqlResultChecker() {；public SqlResultChecker(boolean canBlock) {；public List<EventInfo> checkParam(CheckParameter checkParameter) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0212. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/local/XssChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.local`
- 类型: class XssChecker
- 行数: 111
- 类级说明: 该检测器读取算法配置中的 xss_userinput 规则, 从当前请求参数中筛选 达到最小长度且命中正则的输入值, 再判断响应内容是否反射了该值。 命中后会生成本地 AttackInfo, 并移除大体积响应内容以减少告警负载。 边界说明: WebSphere 下命中前会尝试 resetBuffer, 避免已经写出的响应体影响阻断页。 exceedLengthCount 用于限制单次响应最多检查的疑似参数数量。

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public List<EventInfo> checkParam(CheckParameter checkParameter) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0213. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/LogChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy`
- 类型: class LogChecker
- 行数: 106
- 类级说明: 说明: 敏感日志检测checker 作者: anyang @create: 2019/06/12 18:54

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public LogChecker(boolean canBlock) {；public List<EventInfo> checkParam(CheckParameter checkParameter) {；private String maskSensitiveData(String data) {；private String stringify(StackTraceElement[] trace) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0214. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/MongoConnectionChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy`
- 类型: class MongoConnectionChecker
- 行数: 74
- 类级说明: 说明: mongo 数据库基线检测 作者: anyang @create: 2019/05/14 17:53

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public MongoConnectionChecker(boolean canBlock) {；private boolean checkPassword(String password) {；public List<EventInfo> checkParam(CheckParameter checkParameter) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0215. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/PolicyCheckListener.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy`
- 类型: class PolicyCheckListener
- 行数: 38
- 类级说明: Created by tyy on 17-11-22. 基线检测事件监听器

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void onCheckUpdate(EventInfo info) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0216. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/PolicyChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy`
- 类型: class PolicyChecker
- 行数: 38
- 类级说明: Created by tyy on 17-11-14. 用于检测安全基线类型hook点

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public PolicyChecker() {；public PolicyChecker(boolean canBlock) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0217. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/SqlConnectionChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy`
- 类型: class SqlConnectionChecker
- 行数: 303
- 类级说明: 该文件没有可抽取的类级 Javadoc, 需要结合类型名、包名和调用方理解。

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public SqlConnectionChecker(boolean canBlock) {；private boolean checkUser(String user, String sqlType) {；private boolean checkPassword(String password) {；public List<EventInfo> checkParam(CheckParameter checkParameter) {；private Map<String, String> parseConnectionString(String jdbcUrl) {；private Map<String, String> parseSqlServerUrl(String jdbcUrl) {；private Map<String, String> parseUrl(String jdbcUrl) {；private Map<String, String> parseOracleUrl(String jdbcUrl) {；另有 2 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0218. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/BESSecurityChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy.server`
- 类型: class BESSecurityChecker
- 行数: 35
- 类级说明: BESSecurityChecker 承接 Hook 事件生成的检查参数, 执行本地或策略类安全检查并产出检测事件。

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public BESSecurityChecker() {；public BESSecurityChecker(boolean canBlock) {；public void checkServer(CheckParameter checkParameter, List<EventInfo> infos) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0219. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/JBossEAPSecurityChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy.server`
- 类型: class JBossEAPSecurityChecker
- 行数: 42
- 类级说明: 说明: jboss eap 基线检测 作者: anyang @create: 2019/03/15 17:02

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public JBossEAPSecurityChecker() {；public JBossEAPSecurityChecker(boolean canBlock) {；public void checkServer(CheckParameter checkParameter, List<EventInfo> infos) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0220. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/JBossSecurityChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy.server`
- 类型: class JBossSecurityChecker
- 行数: 167
- 类级说明: * 说明: 检测JBoss的JMX Console配置 * @author anyang * @date 2018/7/30 15:51

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public JBossSecurityChecker() {；public JBossSecurityChecker(boolean canBlock) {；public void checkServer(CheckParameter checkParameter, List<EventInfo> infos) {；public void checkJBossWebXml(String path, List<EventInfo> infos) {；public void checkWebXml(String path, List<EventInfo> infos) {；public Document getXMLDocument(String path) {；public void checkXmlElement(Element element, String key, List<String> reference, List<EventInfo> infos, String path, String type) {；public void handleError(String tagName, String path, List<EventInfo> infos, String type) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0221. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/JettySecurityChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy.server`
- 类型: class JettySecurityChecker
- 行数: 42
- 类级说明: 说明: jetty基线检查 作者: anyang @create: 2018/09/10 12:22

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public JettySecurityChecker() {；public JettySecurityChecker(boolean canBlock) {；public void checkServer(CheckParameter checkParameter, List<EventInfo> infos) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0222. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/ResinSecurityChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy.server`
- 类型: class ResinSecurityChecker
- 行数: 41
- 类级说明: 说明: resin基线检查 作者: anyang @create: 2018/09/10 12:16

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public ResinSecurityChecker() {；public ResinSecurityChecker(boolean canBlock) {；public void checkServer(CheckParameter checkParameter, List<EventInfo> infos) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0223. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/ServerPolicyChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy.server`
- 类型: class ServerPolicyChecker
- 行数: 102
- 类级说明: 说明: 服务器基线检查基类 作者: anyang @create: 2018/09/10 11:53

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public ServerPolicyChecker() {；public ServerPolicyChecker(boolean canBlock) {；public List<EventInfo> checkParam(CheckParameter checkParameter) {；public abstract void checkServer(CheckParameter checkParameter, List<EventInfo> infos);；private void checkStartUser(List<EventInfo> infos) {；private int getProcessID() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0224. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/TomcatSecurityChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy.server`
- 类型: class TomcatSecurityChecker
- 行数: 300
- 类级说明: Created by tyy on 8/8/17. 检测tomcat安全规范的工具类

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public TomcatSecurityChecker() {；public TomcatSecurityChecker(boolean canBlock) {；public void checkServer(CheckParameter checkParameter, List<EventInfo> infos) {；private void checkHttpOnlyIsOpen(String tomcatBaseDir, List<EventInfo> infos) {；private void checkManagerPassword(String tomcatBaseDir, List<EventInfo> infos) {；private void checkDirectoryListing(String tomcatBaseDir, List<EventInfo> infos) {；private boolean isOpenListingDirectory(Element servletElement) {；private Element getXmlFileRootElement(File xmlFile) {；另有 4 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0225. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/TongwebSecurityChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy.server`
- 类型: class TongwebSecurityChecker
- 行数: 32
- 类级说明: TongwebSecurityChecker 承接 Hook 事件生成的检查参数, 执行本地或策略类安全检查并产出检测事件。

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public TongwebSecurityChecker() {；public TongwebSecurityChecker(boolean canBlock) {；public void checkServer(CheckParameter checkParameter, List<EventInfo> infos) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0226. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/WeblogicSecurityChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy.server`
- 类型: class WeblogicSecurityChecker
- 行数: 146
- 类级说明: 说明: weblogic基线检查 作者: anyang @create: 2018/09/11 11:12

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public WeblogicSecurityChecker() {；public WeblogicSecurityChecker(boolean canBlock) {；public void checkServer(CheckParameter checkParameter, List<EventInfo> infos) {；private void checkManagerPassword(String domainPath, List<EventInfo> infos) {；private String getProperties(File file, String keyWord) {；private String decrypt(String decrypted, String path) {；private List<String> searchFiles(File folder, final String keyword) {；public boolean accept(File file) {；另有 1 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0227. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/WebsphereSecurityChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy.server`
- 类型: class WebsphereSecurityChecker
- 行数: 43
- 类级说明: @program openrasp 说明: websphere基线检查 作者: anyang @create: 2018/10/12 10:36

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public WebsphereSecurityChecker() {；public WebsphereSecurityChecker(boolean canBlock) {；public void checkServer(CheckParameter checkParameter, List<EventInfo> infos) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0228. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/WildflySecurityChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.policy.server`
- 类型: class WildflySecurityChecker
- 行数: 40
- 类级说明: 说明: wildfly服务器基线检查 作者: anyang @create: 2019/02/26 16:44

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public WildflySecurityChecker() {；public WildflySecurityChecker(boolean canBlock) {；public void checkServer(CheckParameter checkParameter, List<EventInfo> infos) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0229. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/v8/V8AttackChecker.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.checker.v8`
- 类型: class V8AttackChecker
- 行数: 52
- 类级说明: Created by tyy on 17-11-20. 使用 js 插件检测

理解这个文件时, 先把它放回 `检测与插件` 模块。它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public V8AttackChecker() {；public V8AttackChecker(boolean canBlock) {；public List<EventInfo> checkParam(CheckParameter checkParameter) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0230. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/event/CheckEventDispatcher.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.event`
- 类型: class CheckEventDispatcher
- 行数: 42
- 类级说明: Created by tyy on 17-11-21. 插件事件派发

理解这个文件时, 先把它放回 `检测与插件` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void addCheckEventListener(CheckEventListener listener) {；public void onCheckUpdate(EventInfo eventInfo) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0231. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/event/CheckEventListener.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.event`
- 类型: interface CheckEventListener
- 行数: 30
- 类级说明: Created by tyy on 17-11-21. 监听插件检测事件

理解这个文件时, 先把它放回 `检测与插件` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: void onCheckUpdate(EventInfo info);。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0232. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/info/AttackInfo.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.info`
- 类型: class AttackInfo
- 行数: 257
- 类级说明: Created by zhuming01 on 7/11/17. All rights reserved 攻击信息类，主要用于报警 @see <a href="https://rasp.baidu.com/doc/setup/log/main.html">document</a>

理解这个文件时, 先把它放回 `检测与插件` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public Map<String, Object> getInfo() {；private Map<String, String> getLogRequestParameter(AbstractRequest request) {；private boolean checkTomcatVersion() {；public String getType() {；public String getPluginName() {；public String getAction() {；public String getMessage() {；public int getConfidence() {；另有 1 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0233. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/info/EventInfo.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.info`
- 类型: class EventInfo
- 行数: 93
- 类级说明: 报警事件信息类

理解这个文件时, 先把它放回 `检测与插件` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public abstract String getType();；public abstract Map<String, Object> getInfo();；public boolean isBlock() {；public void setBlock(boolean block) {；public String toString() {；protected String stringify(StackTraceElement[] trace) {；protected Map<String, String> getRequestHeader(AbstractRequest request) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0234. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/info/ExceptInfo.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.info`
- 类型: class ExceptInfo
- 行数: 129
- 类级说明: 说明: 异常信息类，用于异常上报 作者: anyang @create: 2018/12/17 14:52

理解这个文件时, 先把它放回 `检测与插件` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public ExceptInfo(String level, String message, int errorCode, int pid, StackTraceElement[] trace) {；public Map<String, Object> getInfo() {；public String getAppId() {；public void setAppId(String appId) {；public String getLevel() {；public void setLevel(String level) {；public String getMessage() {；public void setMessage(String message) {；另有 6 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0235. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/info/SecurityPolicyInfo.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.info`
- 类型: class SecurityPolicyInfo, enum Type
- 行数: 110
- 类级说明: 该文件没有可抽取的类级 Javadoc, 需要结合类型名、包名和调用方理解。

理解这个文件时, 先把它放回 `检测与插件` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public String toString() {；public SecurityPolicyInfo(Type policy, String message, boolean isBlock, Map<String, Object> params) {；public SecurityPolicyInfo(Type policy, String message, boolean isBlock) {；public String getType() {；public Map<String, Object> getInfo() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0236. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/js/Context.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.js`
- 类型: class Context
- 行数: 321
- 类级说明: Context 将 AbstractRequest 中的 URI、Header、参数、Body、服务器信息、 网卡信息和云控标识按 V8 约定拆成 string/object/buffer 三类 key。 JavaScript 插件通过 native 层回调读取这些字段, 因此这里的 key 名和 setKeys() 必须与 openrasp-v8 侧的上下文读取逻辑保持一致。 失败策略: 单个字段读取失败时返回空字符串或 null, ...

理解这个文件时, 先把它放回 `检测与插件` 模块。它连接 Java 检测事件和 V8/JavaScript 插件运行时, 需要关注 key 名、序列化和 native 回调。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static void setKeys() {；public Context(AbstractRequest request) {；public String getString(String key) {；public byte[] getObject(String key) {；public byte[] getBuffer(String key) {；public String getPath() {；public String getMethod() {；public String getUrl() {；另有 18 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0237. `agent/java/engine/src/main/java/com/baidu/openrasp/plugin/js/JS.java`
- 模块: 检测与插件
- 包名: `com.baidu.openrasp.plugin.js`
- 类型: class JS
- 行数: 286
- 类级说明: 该类负责初始化 V8 worker、加载本地插件、监听插件目录变化, 并把 Hook 侧收集的 CheckParameter 序列化后交给 V8.Check 执行。 检测结果会被转换为 AttackInfo/EventInfo, 供后续告警、阻断和日志流程使用。 关键边界: 1. Initialize/Dispose 会切换文件监听和 V8 回调, 调用时需要避免 Hook 重入。 2. Check 会基于部分高频类型使用 LRU 去重...

理解这个文件时, 先把它放回 `检测与插件` 模块。它连接 Java 检测事件和 V8/JavaScript 插件运行时, 需要关注 key 名、序列化和 native 回调。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public synchronized static boolean Initialize() {；public void log(String msg) {；public byte[] get() {；private static void pluginLog(String msg) {；public synchronized static void Dispose() {；public static List<EventInfo> Check(CheckParameter checkParameter) {；public synchronized static boolean UpdatePlugin() {；public synchronized static boolean UpdatePlugin(String name, String content) {；另有 5 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0238. `agent/java/engine/src/main/java/com/baidu/openrasp/request/AbstractRequest.java`
- 模块: 请求/响应封装
- 包名: `com.baidu.openrasp.request`
- 类型: class AbstractRequest
- 行数: 504
- 类级说明: HTTP 请求抽象基类 <p>职责说明：</p> <ul> <li>为不同服务器（Tomcat/JBoss/Jetty/WebLogic 等）的请求对象提供统一抽象</li> <li>定义请求信息的访问接口（URL、参数、Header 等）</li> <li>管理请求体的读取和缓存</li> <li>提供请求 ID 生成和管理</li> </ul> <p>设计模式：适配器模式（Adapter Pattern）</p> <p>将不同服务器...

理解这个文件时, 先把它放回 `请求/响应封装` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public AbstractRequest() {；public AbstractRequest(Object request) {；public AbstractRequest(Object request, String requestId) {；public AbstractRequest(int request) {；public boolean isCanGetParameter() {；public void setCanGetParameter(boolean canGetParameter) {；public void setRequest(Object request) {；public Object getRequest() {；另有 39 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0239. `agent/java/engine/src/main/java/com/baidu/openrasp/request/CoyoteRequest.java`
- 模块: 请求/响应封装
- 包名: `com.baidu.openrasp.request`
- 类型: class CoyoteRequest
- 行数: 316
- 类级说明: Tomcat Coyote 请求适配器 <p>职责说明：</p> <ul> <li>适配 org.apache.coyote.Request（Tomcat 内部请求对象）</li> <li>处理 MessageBytes 类型的转换（Tomcat 特有的字节消息类型）</li> <li>用于在 Servlet 处理之前的早期 Hook 点获取请求信息</li> </ul> <p>使用场景：</p> <p>Tomcat 的 Coyote ...

理解这个文件时, 先把它放回 `请求/响应封装` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public CoyoteRequest(Object request) {；private String mb2string(Object messageBytes) {；public String getLocalAddr() {；public String getMethod() {；public String getProtocol() {；public String getAuthType() {；public String getContextPath() {；public String getRemoteAddr() {；另有 15 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0240. `agent/java/engine/src/main/java/com/baidu/openrasp/request/DubboRequest.java`
- 模块: 请求/响应封装
- 包名: `com.baidu.openrasp.request`
- 类型: class DubboRequest
- 行数: 148
- 类级说明: Apache Dubbo RPC 请求适配器 <p>职责说明：</p> <ul> <li>适配 Apache Dubbo 框架的 RPC 请求</li> <li>大多数 HTTP 相关方法返回 null（Dubbo 不是 HTTP 协议）</li> <li>协议标识为 "dubbo"</li> <li>参数通过 request 对象直接传递（Map 类型）</li> </ul> @see AbstractRequest

理解这个文件时, 先把它放回 `请求/响应封装` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public DubboRequest(Object request) {；public Map<String, String[]> getParameterMap() {；public String getLocalAddr() {；public String getMethod() {；public String getProtocol() {；public String getAuthType() {；public String getContextPath() {；public String getRemoteAddr() {；另有 13 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0241. `agent/java/engine/src/main/java/com/baidu/openrasp/request/EmptyRequest.java`
- 模块: 请求/响应封装
- 包名: `com.baidu.openrasp.request`
- 类型: class EmptyRequest
- 行数: 138
- 类级说明: 空请求实现类 <p>职责说明：</p> <ul> <li>用于非请求线程中的安全检测（如定时任务、后台线程）</li> <li>所有请求相关方法返回 null</li> <li>仅提供基本的服务器上下文信息（language=java）</li> </ul> @see AbstractRequest

理解这个文件时, 先把它放回 `请求/响应封装` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public String getLocalAddr() {；public String getMethod() {；public String getProtocol() {；public String getAuthType() {；public String getContextPath() {；public String getRemoteAddr() {；public String getRequestURI() {；public StringBuffer getRequestURL() {；另有 12 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0242. `agent/java/engine/src/main/java/com/baidu/openrasp/request/HttpServletRequest.java`
- 模块: 请求/响应封装
- 包名: `com.baidu.openrasp.request`
- 类型: class HttpServletRequest
- 行数: 363
- 类级说明: Servlet HTTP 请求适配器 <p>职责说明：</p> <ul> <li>适配 javax.servlet.http.HttpServletRequest 接口</li> <li>通过反射调用原始请求对象的方法，避免直接依赖 Servlet API</li> <li>处理 WebLogic 等特殊服务器的兼容性问题</li> <li>合并普通参数和 multipart 表单参数</li> </ul> <p>反射调用设计：</p>...

理解这个文件时, 先把它放回 `请求/响应封装` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public HttpServletRequest(Object request) {；public HttpServletRequest(Object request, String requestId) {；public String getLocalAddr() {；public String getMethod() {；public String getProtocol() {；public String getAuthType() {；public String getContentType() {；public String getContextPath() {；另有 19 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0243. `agent/java/engine/src/main/java/com/baidu/openrasp/request/RequestFileItem.java`
- 模块: 请求/响应封装
- 包名: `com.baidu.openrasp.request`
- 类型: class RequestFileItem
- 行数: 33
- 类级说明: 请求文件上传项数据类 <p>职责说明：</p> <ul> <li>封装 multipart/form-data 请求中的文件上传信息</li> <li>存储表单项名称（name）和文件名（filename）</li> <li>用于文件上传安全检测</li> </ul> @see AbstractRequest#fileParamCache

理解这个文件时, 先把它放回 `请求/响应封装` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public RequestFileItem(String name, String fileName) {；public String getName() {；public String getFilename() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0244. `agent/java/engine/src/main/java/com/baidu/openrasp/response/HttpServletResponse.java`
- 模块: 请求/响应封装
- 包名: `com.baidu.openrasp.response`
- 类型: class HttpServletResponse
- 行数: 295
- 类级说明: HTTP 响应封装类 <p>职责说明：</p> <ul> <li>封装 javax.servlet.http.HttpServletResponse 对象</li> <li>提供响应头操作接口（setHeader/getHeader 等）</li> <li>实现请求阻断时的错误响应发送逻辑</li> <li>根据 Content-Type 选择合适的阻断响应格式（JSON/XML/HTML）</li> </ul> <p>阻断响应策略：<...

理解这个文件时, 先把它放回 `请求/响应封装` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public HttpServletResponse(Object response) {；public Object getResponse() {；public void setHeader(String key, String value) {；public void setIntHeader(String key, int value) {；public void addHeader(String key, String value) {；public String getHeader(String key) {；public String getCharacterEncoding() {；public String getContentType() {；另有 5 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0245. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/FileUtil.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool`
- 类型: class FileUtil
- 行数: 102
- 类级说明: 文件操作工具类 <p>职责说明：</p> <ul> <li>提供文件读取功能</li> <li>获取文件真实路径（处理符号链接、Windows ADS 等绕过）</li> <li>获取 RASP 安装根目录</li> <li>提供流复制功能</li> </ul> <p>安全考虑：</p> <p>getRealPath 方法处理了 Windows NTFS Alternate Data Streams (ADS) 的绕过问题， 通过截取 ...

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static String readFileByFile(File file) throws IOException {；public static String getRealPath(File file) {；public static String getBaseDir() {；public static void copyStream(InputStream in, OutputStream out, int bufferSize) throws Exception {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0246. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/FilterConstructor.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool`
- 类型: class FilterConstructor
- 行数: 46
- 类级说明: 安全的 YAML 构造器 <p>职责说明：</p> <ul> <li>继承 SnakeYAML 的 Constructor 类</li> <li>限制 YAML 反序列化时可实例化的类（白名单机制）</li> <li>防止 YAML 反序列化漏洞攻击</li> </ul> <p>安全考虑：</p> <p>SnakeYAML 默认支持任意类的反序列化，可能导致远程代码执行。 此类通过白名单机制，只允许 java.util.Map 类的反序...

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: protected Class<?> getClassForName(String name) throws ClassNotFoundException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0247. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/JsonStringify.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool`
- 类型: class JsonStringify
- 行数: 98
- 类级说明: JSON 字符串处理工具类 <p>职责说明：</p> <ul> <li>处理字符串中的 JSON 特殊字符转义</li> <li>提供 JsonObject 元素的安全访问方法</li> </ul> <p>转义规则：</p> <ul> <li>" -> \"</li> <li>\ -> \\</li> <li>/ -> \/</li> <li>换行符 -> \n</li> <li>回车符 -> \r</li> <li>制表符 -> \t...

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static String stringify(String jsonString) {；public static String getJsonStringElement(JsonObject jsonObject, String key) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0248. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/LRUCache.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool`
- 类型: class LRUCache
- 行数: 199
- 类级说明: LRU（最近最少使用）缓存实现 <p>职责说明：</p> <ul> <li>基于 LinkedHashMap 实现 LRU 淘汰策略</li> <li>使用 ReentrantLock 保证线程安全</li> <li>主要用于 SQL 检测结果缓存，避免重复检测相同 SQL</li> </ul> <p>设计模式：装饰器模式</p> <p>在 LinkedHashMap 基础上添加线程安全和容量限制功能。</p> <p>使用场景：</p>...

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public LRUCache(int cacheSize) {；protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {；public V get(K key) {；public void put(K key, V value) {；public void clear() {；public boolean isContainsKey(K key) {；public Set<K> getKeySet() {；public Set<Map.Entry<K, V>> getEntrySet() {；另有 3 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0249. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/OSUtil.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool`
- 类型: class OSUtil
- 行数: 211
- 类级说明: OSUtil 引擎通用工具、反射、采样、缓存和系统信息辅助能力。

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static String getHostName() {；public static LinkedList<NicModel> getIpAddress() {；public static String getOs() {；public static String getRaspId() throws Exception {；private static LinkedList<String> getMacAddress() throws SocketException {；private static String hexByte(byte b) {；public static boolean isWindows() {；public static boolean isLinux() {；另有 5 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0250. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/Reflection.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool`
- 类型: class Reflection
- 行数: 156
- 类级说明: 反射工具类 <p>职责说明：</p> <ul> <li>提供便捷的方法反射调用接口</li> <li>支持实例方法、静态方法的反射调用</li> <li>支持私有字段的反射访问</li> <li>自动处理方法的可访问性设置</li> </ul> <p>使用场景：</p> <p>OpenRASP 运行在 Java Agent 中，无法直接引用应用的类， 所有与应用代码的交互都通过反射完成。此工具类封装了反射调用的复杂性。</p> <p>典...

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static Object invokeMethod(Object object, String methodName, Class[] paramTypes, Object... parameters) {；public static String invokeStringMethod(Object object, String methodName, Class[] paramTypes, Object... parameters) {；public static Object getField(Object object, String fieldName) throws NoSuchFieldException, IllegalAccessException {；public static Object getSuperField(Object paramClass, String fieldName) {；public static Object invokeStaticMethod(String className, String methodName, Class[] paramTypes, Object... parameters) {；public static Object invokeMethod(Object object, Class clazz, String methodName, Class[] paramTypes, Object... parameters) {；public static boolean isPrimitiveType(Object object) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0251. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/Sampler.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool`
- 类型: class Sampler
- 行数: 102
- 类级说明: 请求采样器 <p>职责说明：</p> <ul> <li>实现基于时间窗口的请求采样</li> <li>限制每个时间窗口内的最大采样数量（burst）</li> <li>用于控制日志上报频率，避免高频日志导致的性能问题</li> </ul> <p>工作原理：</p> <ol> <li>每个时间窗口（interval 秒）重置计数器</li> <li>在窗口内，每次 check() 调用计数器加 1</li> <li>当计数器超过 burs...

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public Sampler() {；public Sampler(int interval, int burst) {；public void update(int interval, int burst) {；public boolean check() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0252. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/StackTrace.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool`
- 类型: class StackTrace
- 行数: 103
- 类级说明: Created by tyy on 3/28/17. 获取栈信息工具类

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static String getStackTrace() {；public static List<String> getStackTraceArray(boolean isFilter, boolean hasLineNumber) {；public static List<String> getParamStackTraceArray() {；public static StackTraceElement[] filter(StackTraceElement[] trace) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0253. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/TimeUtils.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool`
- 类型: class TimeUtils
- 行数: 51
- 类级说明: 时间格式化工具类 <p>职责说明：</p> <ul> <li>提供 ISO 8601 格式的时间字符串生成</li> <li>用于日志时间戳和云控通信</li> </ul> <p>ISO 8601 格式：yyyy-MM-dd'T'HH:mm:ss'Z'（UTC 时区）</p>

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static String getISO8601FormatDate() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0254. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/annotation/AnnotationScanner.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.annotation`
- 类型: class AnnotationScanner
- 行数: 120
- 类级说明: 说明: 扫描特定包名下的含有特定的注解的类 作者: anyang @create: 2018/08/29 21:04

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static Set<Class> getClassWithAnnotation(String packageName, Class annotationClass) {；private static void findAndAddClass(String packageName, String packagePath, Set<Class> classes) {；public boolean accept(File file) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0255. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/annotation/HookAnnotation.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.annotation`
- 类型: @interface HookAnnotation
- 行数: 30
- 类级说明: @author anyang 说明: hook点标识 @date 2018/8/16 10:12

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: 该类型以接口、枚举或注解声明为主, 文档不展开实现方法; 阅读时重点看抽象契约、枚举值、注解字段和调用方。。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0256. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/cpumonitor/CpuMonitor.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.cpumonitor`
- 类型: class CpuMonitor, class CpuMonitorThread
- 行数: 165
- 类级说明: 说明: rasp 监控java进程的cpu使用情况 作者: anyang @create: 2019/06/03 15:38

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: private float getCpuUsage() {；private String getPid() {；private int getCpuUsageNumber(String pid) {；private void checkCpuUsage() {；public void start() {；public void stop() {；public void run() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0257. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/cpumonitor/CpuMonitorManager.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.cpumonitor`
- 类型: class CpuMonitorManager
- 行数: 57
- 类级说明: 说明: cpu监控管理类 作者: anyang @create: 2019/06/10 20:07

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static void start() {；public static void resume(boolean isEnable) {；public static void release() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0258. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/cpumonitor/ProcCpuProcess.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.cpumonitor`
- 类型: class ProcCpuProcess
- 行数: 60
- 类级说明: 说明: 统计特定进程的cpu利用率 作者: anyang @create: 2019/06/05 11:20

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public ProcCpuProcess(String pid) {；public long getProcessTotalCpuTime() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0259. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/decompile/Decompiler.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.decompile`
- 类型: class Decompiler
- 行数: 138
- 类级说明: 说明: 反编译工具类 作者: anyang @create: 2018/10/18 20:50

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: private static String getDecompilerString(InputStream in, String className) throws Exception {；private static String matchStringByRegularExpression(String line, int lineNumber) {；public static ArrayList<String> getAlarmPoint(StackTraceElement[] stackTraceElements) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0260. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/decompile/DecompilerProvider.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.decompile`
- 类型: class DecompilerProvider
- 行数: 68
- 类级说明: 说明: 反编译类 作者: anyang @create: 2018/10/19 10:01

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void generateContent() {；public void writeDefinition(String text, Object definition, boolean isLocal) {；public void writeReference(String text, Object reference, boolean isLocal) {；public String getTextContent() {；public void setDecompilerReferences(DecompilerSettings settings, DecompilationOptions decompilationOptions) {；public void setType(TypeDefinition type) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0261. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/filemonitor/FileEventListener.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.filemonitor`
- 类型: class FileEventListener
- 行数: 75
- 类级说明: Created by tyy on 6/7/17. 可用于监听某一个文件夹事件的监听器 使用系统事件作为驱动，实时性高 将事件传递给观察者，由观察者扫描该文件夹来进一步确定事件事件具体类型

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public FileEventListener(FileAlterationObserver observer) {；public void fileModified(int wd, String rootPath, String name) {；public void fileDeleted(int wd, String rootPath, String name) {；public void fileCreated(int wd, String rootPath, String name) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0262. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/filemonitor/FileScanListener.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.filemonitor`
- 类型: class FileScanListener
- 行数: 101
- 类级说明: Created by tyy on 4/18/17. 观察者扫描文件夹触发的文件变化事件的监听器 屏蔽掉了文件夹事件

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void onStart(FileAlterationObserver fileAlterationObserver) {；public void onDirectoryCreate(File file) {；public void onDirectoryChange(File file) {；public void onDirectoryDelete(File file) {；public abstract void onFileCreate(File file);；public abstract void onFileChange(File file);；public abstract void onFileDelete(File file);；public void onStop(FileAlterationObserver fileAlterationObserver) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0263. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/filemonitor/FileScanMonitor.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.filemonitor`
- 类型: class FileScanMonitor
- 行数: 99
- 类级说明: Created by tyy on 4/17/17. 文件事件的监视器，监视单位为文件夹

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static Object addMonitor(String path, FileAlterationListener listener) throws Exception {；public static void removeMonitor(Object watchId) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0264. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/filemonitor/JnotifyWatcher.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.filemonitor`
- 类型: class JnotifyWatcher
- 行数: 39
- 类级说明: * 说明: 监测并收集jnotify的内部错误，写入rasp.log * @author anyang * @date 2018/5/14 11:12

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void update(String s) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0265. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/model/ApplicationModel.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.model`
- 类型: class ApplicationModel
- 行数: 138
- 类级说明: Created by tyy on 18-8-13. 缓存服务器进程基本信息

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static synchronized void setServerInfo(String serverName, String version) {；public static synchronized void setExtraInfo(String extra, String extraVersion) {；public static synchronized void setStartUpInfo(String startUpInfo) {；public static Map<String, String> getApplicationInfo() {；public static Map<String, String> getSystemEnv() {；public static String getVersion() {；public static String getServerName() {；public static boolean getStartUpInfo() {；另有 2 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0266. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/model/BuildRASPModel.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.model`
- 类型: class BuildRASPModel
- 行数: 61
- 类级说明: 说明: 缓存RASP的build信息 作者: anyang @create: 2019/02/18 11:22

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static void initRaspInfo(String projectVersion, String buildTime, String gitCommit) {；public static HashMap<String, String> getRaspInfo() {；public static String getRaspVersion() {；public static String getBuildTime() {；public static String getGitCommit() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0267. `agent/java/engine/src/main/java/com/baidu/openrasp/tool/model/NicModel.java`
- 模块: 工具与模型
- 包名: `com.baidu.openrasp.tool.model`
- 类型: class NicModel
- 行数: 52
- 类级说明: NicModel 引擎通用工具、反射、采样、缓存和系统信息辅助能力。

理解这个文件时, 先把它放回 `工具与模型` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public NicModel(String name, String ip) {；public String getName() {；public void setName(String name) {；public String getIp() {；public void setIp(String ip) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0268. `agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java`
- 模块: Java Agent Engine
- 包名: `com.baidu.openrasp.transformer`
- 类型: class CustomClassTransformer
- 行数: 283
- 类级说明: 自定义类字节码转换器 <p>职责说明：</p> <ul> <li>实现 {@link ClassFileTransformer} 接口，拦截类加载过程</li> <li>通过 Javassist 库修改目标类的字节码，在关键方法中插入 Hook 代码</li> <li>管理所有 {@link AbstractClassHook} 实例的注册和生命周期</li> <li>支持对已加载类的重新转换（retransform）</li> <li...

理解这个文件时, 先把它放回 `Java Agent Engine` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public CustomClassTransformer(Instrumentation inst) {；public void release() {；public void retransform() {；private void addHook(AbstractClassHook hook, String className) {；private void addAnnotationHook() {；private void checkNecessaryHookType(String type) {；public boolean isClassMatched(String className) {；private void addLoader(ClassPool classPool, ClassLoader loader) {；另有 1 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0269. `agent/java/integration-test/dubbo-master/dubbo-consumer/src/main/java/com/dubbo/consumer/UserController.java`
- 模块: Java 集成测试
- 包名: `com.dubbo.consumer`
- 类型: class UserController
- 行数: 32
- 类级说明: UserController 集成测试样例应用, 用于触发框架入口、请求调用和 Hook 链路验证。

理解这个文件时, 先把它放回 `Java 集成测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public String find(HttpServletRequest request) throws Exception {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0270. `agent/java/integration-test/dubbo-master/dubbo-interface/src/main/java/com/dubbo/demo_interface/api/IUserService.java`
- 模块: Java 集成测试
- 包名: `com.dubbo.demo_interface.api`
- 类型: interface IUserService
- 行数: 17
- 类级说明: IUserService 集成测试样例应用, 用于触发框架入口、请求调用和 Hook 链路验证。

理解这个文件时, 先把它放回 `Java 集成测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public String select() throws Exception;。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0271. `agent/java/integration-test/dubbo-master/dubbo-provider/src/main/java/com/dubbo/provider/main/Provider.java`
- 模块: Java 集成测试
- 包名: `com.dubbo.provider.main`
- 类型: class Provider
- 行数: 26
- 类级说明: Provider 集成测试样例应用, 用于触发框架入口、请求调用和 Hook 链路验证。

理解这个文件时, 先把它放回 `Java 集成测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static void main(String[] args) throws IOException {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0272. `agent/java/integration-test/dubbo-master/dubbo-provider/src/main/java/com/dubbo/provider/serviceImpl/UserService.java`
- 模块: Java 集成测试
- 包名: `com.dubbo.provider.serviceImpl`
- 类型: class UserService
- 行数: 36
- 类级说明: UserService 集成测试样例应用, 用于触发框架入口、请求调用和 Hook 链路验证。

理解这个文件时, 先把它放回 `Java 集成测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public String select() throws Exception {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0273. `agent/java/integration-test/springboot-jsp-master/src/main/java/com/hellokoding/springboot/WebApplication.java`
- 模块: Java 集成测试
- 包名: `com.hellokoding.springboot`
- 类型: class WebApplication
- 行数: 27
- 类级说明: WebApplication 集成测试样例应用, 用于触发框架入口、请求调用和 Hook 链路验证。

理解这个文件时, 先把它放回 `Java 集成测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {；public static void main(String[] args) throws Exception {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0274. `openrasp-v8/java/bench/src/main/java/org/sample/Context.java`
- 模块: V8 benchmark
- 包名: `org.sample`
- 类型: class Context
- 行数: 40
- 类级说明: Context V8 Java 绑定性能基准和调用样例, 关注上下文生命周期、参数规模和调用开销。

理解这个文件时, 先把它放回 `V8 benchmark` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public String getString(String key) {；public byte[] getObject(String key) {；public byte[] getBuffer(String key) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0275. `openrasp-v8/java/bench/src/main/java/org/sample/Logger.java`
- 模块: V8 benchmark
- 包名: `org.sample`
- 类型: class Logger
- 行数: 18
- 类级说明: Logger V8 Java 绑定性能基准和调用样例, 关注上下文生命周期、参数规模和调用开销。

理解这个文件时, 先把它放回 `V8 benchmark` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void log(String msg) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0276. `openrasp-v8/java/bench/src/main/java/org/sample/MyBenchmark.java`
- 模块: V8 benchmark
- 包名: `org.sample`
- 类型: class MyBenchmark
- 行数: 93
- 类级说明: MyBenchmark V8 Java 绑定性能基准和调用样例, 关注上下文生命周期、参数规模和调用开销。

理解这个文件时, 先把它放回 `V8 benchmark` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void setupTrial() throws Exception {；public void tearDownTrial() throws Exception {；public void setupIteration() throws Exception {；public void tearDownIteration() throws Exception {；public void testCheck() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0277. `openrasp-v8/java/bench/src/main/java/org/sample/Params.java`
- 模块: V8 benchmark
- 包名: `org.sample`
- 类型: class Params
- 行数: 43
- 类级说明: Params V8 Java 绑定性能基准和调用样例, 关注上下文生命周期、参数规模和调用开销。

理解这个文件时, 先把它放回 `V8 benchmark` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static String GetType() {；public static byte[] GetParams(String type) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0278. `openrasp-v8/java/bench/src/main/java/org/sample/StackGetter.java`
- 模块: V8 benchmark
- 包名: `org.sample`
- 类型: class StackGetter
- 行数: 29
- 类级说明: StackGetter V8 Java 绑定性能基准和调用样例, 关注上下文生命周期、参数规模和调用开销。

理解这个文件时, 先把它放回 `V8 benchmark` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public byte[] get() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0279. `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/BaseJniExtractor.java`
- 模块: V8 native loader
- 包名: `com.baidu.openrasp.nativelib`
- 类型: class BaseJniExtractor
- 行数: 368
- 类级说明: BaseJniExtractor 定义 native 资源抽取的通用流程: 计算候选资源目录、 清理历史临时目录、为当前 ClassLoader 创建 JNI 工作目录, 并把 jar 中的 原生库复制成真实文件供 System.load 使用。 边界说明: Bootstrap ClassLoader 场景下会通过 ModuleContainer.engineClass 找回引擎类加载器; 子类负责决定 nativeDir/jniDir...

理解这个文件时, 先把它放回 `V8 native loader` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要注意 classpath、Bootstrap ClassLoader、临时目录和平台架构推断之间的耦合。 当前可抽取的方法线索包括: public BaseJniExtractor() throws IOException {；public BaseJniExtractor(final Class<?> libraryJarClass) throws IOException {；private void init(final Class<?> libraryJarClass) {；private static boolean deleteRecursively(final File directory) {；protected static File getTempDir() throws IOException {；public abstract File getNativeDir();；public abstract File getJniDir();；public File extractJni(final String libPath, final String libname)；另有 10 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0280. `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/DefaultJniExtractor.java`
- 模块: V8 native loader
- 包名: `com.baidu.openrasp.nativelib`
- 类型: class DefaultJniExtractor
- 行数: 86
- 类级说明: DefaultJniExtractor 从 classpath 或 Web 应用目录抽取 V8 原生库, 处理临时目录、平台命名和加载失败。

理解这个文件时, 先把它放回 `V8 native loader` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要注意 classpath、Bootstrap ClassLoader、临时目录和平台架构推断之间的耦合。 当前可抽取的方法线索包括: public DefaultJniExtractor(final Class<?> libraryJarClass) throws IOException {；public File getJniDir() {；public File getNativeDir() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0281. `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/JniExtractor.java`
- 模块: V8 native loader
- 包名: `com.baidu.openrasp.nativelib`
- 类型: interface JniExtractor
- 行数: 70
- 类级说明: JniExtractor 从 classpath 或 Web 应用目录抽取 V8 原生库, 处理临时目录、平台命名和加载失败。

理解这个文件时, 先把它放回 `V8 native loader` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要注意 classpath、Bootstrap ClassLoader、临时目录和平台架构推断之间的耦合。 当前可抽取的方法线索包括: public File extractJni(String libPath, String libname) throws IOException, ClassNotFoundException, NoSuchFieldException, IllegalAccessException;；public void extractRegistered() throws IOException;。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0282. `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/MxSysInfo.java`
- 模块: V8 native loader
- 包名: `com.baidu.openrasp.nativelib`
- 类型: class MxSysInfo
- 行数: 109
- 类级说明: MxSysInfo 从 classpath 或 Web 应用目录抽取 V8 原生库, 处理临时目录、平台命名和加载失败。

理解这个文件时, 先把它放回 `V8 native loader` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要注意 classpath、Bootstrap ClassLoader、临时目录和平台架构推断之间的耦合。 当前可抽取的方法线索包括: public static String getMxSysInfo() {；public static String guessMxSysInfo() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0283. `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/NativeLibraryUtil.java`
- 模块: V8 native loader
- 包名: `com.baidu.openrasp.nativelib`
- 类型: class NativeLibraryUtil, enum Architecture, enum Processor
- 行数: 384
- 类级说明: NativeLibraryUtil 负责识别当前 OS/CPU/libc 组合, 拼出 natives 或 META-INF/lib 下的原生库资源路径, 并通过 JniExtractor 抽取后加载。 OpenRASP 的 V8 Java 绑定依赖它定位 openrasp_v8_java 及其 native 依赖。

理解这个文件时, 先把它放回 `V8 native loader` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要注意 classpath、Bootstrap ClassLoader、临时目录和平台架构推断之间的耦合。 当前可抽取的方法线索包括: public static Architecture getArchitecture() {；private static Processor getProcessor() {；public static String getPlatformLibraryPath(String searchPath) {；public static String getPlatformLibraryName(final String libName) {；public static String getVersionedLibraryName(final Class<?> libraryJarClass, String libName) {；public static boolean loadVersionedNativeLibrary(final Class<?> libraryJarClass, String libName) {；public static boolean loadNativeLibrary(final Class<?> libraryJarClass, final String libName) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0284. `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/NativeLoader.java`
- 模块: V8 native loader
- 包名: `com.baidu.openrasp.nativelib`
- 类型: class NativeLoader
- 行数: 174
- 类级说明: NativeLoader 从 classpath 或 Web 应用目录抽取 V8 原生库, 处理临时目录、平台命名和加载失败。

理解这个文件时, 先把它放回 `V8 native loader` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要注意 classpath、Bootstrap ClassLoader、临时目录和平台架构推断之间的耦合。 当前可抽取的方法线索包括: public static void loadLibrary(final String libName, final String... searchPaths) throws IOException {；public static void extractRegistered() throws IOException {；public static JniExtractor getJniExtractor() {；public static void setJniExtractor(final JniExtractor jniExtractor) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0285. `openrasp-v8/java/src/main/java/com/baidu/openrasp/nativelib/WebappJniExtractor.java`
- 模块: V8 native loader
- 包名: `com.baidu.openrasp.nativelib`
- 类型: class WebappJniExtractor
- 行数: 120
- 类级说明: WebappJniExtractor 从 classpath 或 Web 应用目录抽取 V8 原生库, 处理临时目录、平台命名和加载失败。

理解这个文件时, 先把它放回 `V8 native loader` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要注意 classpath、Bootstrap ClassLoader、临时目录和平台架构推断之间的耦合。 当前可抽取的方法线索包括: public WebappJniExtractor(final String classloaderName) throws IOException {；protected void finalize() throws Throwable {；public File getJniDir() {；public File getNativeDir() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0286. `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/ByteArrayOutputStream.java`
- 模块: V8 Java API
- 包名: `com.baidu.openrasp.v8`
- 类型: class ByteArrayOutputStream
- 行数: 33
- 类级说明: ByteArrayOutputStream 暴露底层 byte[] 缓冲区, 供 Java 侧向 native 层传递零结尾序列化数据。

理解这个文件时, 先把它放回 `V8 Java API` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public byte getByteArray()[] {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0287. `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Context.java`
- 模块: V8 Java API
- 包名: `com.baidu.openrasp.v8`
- 类型: class Context
- 行数: 25
- 类级说明: Context 定义 V8 native 回调读取 string/object/buffer 三类上下文数据的抽象契约。

理解这个文件时, 先把它放回 `V8 Java API` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public synchronized static native void setStringKeys(String[] keys);；public synchronized static native void setObjectKeys(String[] keys);；public synchronized static native void setBufferKeys(String[] keys);；public abstract String getString(String key);；public abstract byte[] getObject(String key);；public abstract byte[] getBuffer(String key);。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0288. `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/CrashReporter.java`
- 模块: V8 Java API
- 包名: `com.baidu.openrasp.v8`
- 类型: class CrashReporter
- 行数: 13
- 类级说明: CrashReporter 暴露 native 崩溃上报安装入口, 由 Agent 在云控开启时传入上报地址和身份信息。

理解这个文件时, 先把它放回 `V8 Java API` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public synchronized static native void install(String url, String appid, String appSecret, String raspid);。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0289. `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Loader.java`
- 模块: V8 Java API
- 包名: `com.baidu.openrasp.v8`
- 类型: class Loader
- 行数: 23
- 类级说明: Loader 负责防重复加载 openrasp_v8_java 原生库, 是 Agent 启动 V8 前的加载入口。

理解这个文件时, 先把它放回 `V8 Java API` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public synchronized static void load() throws Exception {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0290. `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Logger.java`
- 模块: V8 Java API
- 包名: `com.baidu.openrasp.v8`
- 类型: interface Logger
- 行数: 13
- 类级说明: Logger 定义 native 层向 Java 插件日志系统回调输出字符串的接口。

理解这个文件时, 先把它放回 `V8 Java API` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void log(String msg);。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0291. `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/StackGetter.java`
- 模块: V8 Java API
- 包名: `com.baidu.openrasp.v8`
- 类型: interface StackGetter
- 行数: 13
- 类级说明: StackGetter 定义 native 层按需获取 Java 参数调用栈的回调接口。

理解这个文件时, 先把它放回 `V8 Java API` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public byte[] get();。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0292. `openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/V8.java`
- 模块: V8 Java API
- 包名: `com.baidu.openrasp.v8`
- 类型: class V8
- 行数: 81
- 类级说明: V8 暴露 Initialize、Dispose、CreateSnapshot、Check 和 ExecuteScript 等 JNI 方法, Java Agent 的 JS 类通过这些入口创建 worker、加载插件并执行检测。 生命周期边界: Load 只负责加载 openrasp_v8_java 原生库且使用 isLoad 防重入; Initialize 会按 CPU 数创建 isolate 池, Check 调用需要传入 Con...

理解这个文件时, 先把它放回 `V8 Java API` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public synchronized static native boolean Dispose();；public synchronized static native boolean CreateSnapshot(String config, Object[] plugins, String version);；public static native byte[] Check(String type, byte[] params, int params_size, Context context, int timeout);；public static native String ExecuteScript(String source, String filename) throws Exception;；public synchronized static void Load() throws Exception {；public synchronized static boolean Initialize() {；public static void Log(String msg) {；public static void SetLogger(Logger logger) {；另有 4 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0293. `openrasp-v8/java/src/test/java/com/baidu/openrasp/v8/ContextImpl.java`
- 模块: V8 测试
- 包名: `com.baidu.openrasp.v8`
- 类型: class ContextImpl
- 行数: 131
- 类级说明: ContextImpl V8 Java 绑定测试辅助代码, 用于模拟回调上下文、参数传递和结果校验。

理解这个文件时, 先把它放回 `V8 测试` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public String getString(String key) {；public byte[] getObject(String key) {；public byte[] getBuffer(String key) {；public String getPath() {；public String getMethod() {；public String getUrl() {；public String getQuerystring() {；public String getAppBasePath() {；另有 8 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0294. `openrasp-v8/java/src/test/java/com/baidu/openrasp/v8/V8Test.java`
- 模块: V8 测试
- 包名: `com.baidu.openrasp.v8`
- 类型: class V8Test, class Task
- 行数: 251
- 类级说明: 该文件没有可抽取的类级 Javadoc, 需要结合类型名、包名和调用方理解。

理解这个文件时, 先把它放回 `V8 测试` 模块。它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static void Initialize() throws Exception {；public void log(String msg) {；public byte[] get() {；public static void Dispose() {；public void InitializeAgain() {；public void ExecuteScript() throws Exception {；public void GetStack() throws Exception {；public void CreateSnapshot() {；另有 9 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0295. `rasp-install/java/src/main/java/com/baidu/rasp/App.java`
- 模块: 安装器入口
- 包名: `com.baidu.rasp`
- 类型: class App
- 行数: 283
- 类级说明: App 是 RaspInstall.jar 的命令行入口, 负责解析 install/uninstall、server、 baseDir、云控参数、attach 进程号和 keepConfig 等选项, 并根据系统平台 选择对应的 InstallerFactory 或 UninstallerFactory。 失败边界: 参数校验失败时抛出 RaspError 并输出错误码; attach 模式会在安装脚本处理后 调用 Attacher,...

理解这个文件时, 先把它放回 `安装器入口` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: private static InstallerFactory newInstallerFactory() {；private static UninstallerFactory newUninstallerFactory() {；private static void argsParser(String[] args) throws ParseException, RaspError {；private static int getIntegerParam(CommandLine cmd, String param) throws RaspError {；private static String checkRaspId(String raspId) {；private static void checkArgs() throws RaspError {；private static void showBanner() {；private static void showNotice() {；另有 4 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0296. `rasp-install/java/src/main/java/com/baidu/rasp/Attacher.java`
- 模块: 安装器入口
- 包名: `com.baidu.rasp`
- 类型: class Attacher
- 行数: 63
- 类级说明: Attacher 只负责通过 Attach API 连接目标 JVM, 调用 loadAgent 注入或卸载 rasp.jar。

理解这个文件时, 先把它放回 `安装器入口` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public Attacher(String pid, String baseDir) {；public void doAttach(String action) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0297. `rasp-install/java/src/main/java/com/baidu/rasp/RaspError.java`
- 模块: 安装器入口
- 包名: `com.baidu.rasp`
- 类型: class RaspError
- 行数: 50
- 类级说明: RaspError 统一封装安装器错误码和异常信息, 便于命令行入口输出可诊断结果。

理解这个文件时, 先把它放回 `安装器入口` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public RaspError(String message) {；public RaspError(String message, Throwable cause) {；public RaspError(Throwable cause) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0298. `rasp-install/java/src/main/java/com/baidu/rasp/Util.java`
- 模块: 安装器入口
- 包名: `com.baidu.rasp`
- 类型: class Util
- 行数: 33
- 类级说明: Util 提供安装器共享的小型工具方法, 当前用于定位当前 JVM 的 java 可执行文件。

理解这个文件时, 先把它放回 `安装器入口` 模块。它是支撑型代码, 需要结合调用方确认职责边界和失败处理。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static String getJavaPath() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0299. `rasp-install/java/src/main/java/com/baidu/rasp/install/BaseStandardInstaller.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install`
- 类型: class BaseStandardInstaller
- 行数: 351
- 类级说明: BaseStandardInstaller 封装标准安装流程: 定位当前 RaspInstall 所在目录、 复制 rasp 目录到目标服务器、生成 openrasp.yml、修改启动脚本, 并在 attach 模式下调用 Attacher 注入当前进程。 关键副作用: 1. 已存在的 jar 会被移动到 jar_tmp, 避免直接覆盖运行中依赖。 2. 非首次安装会备份 openrasp.yml 到 openrasp.yml.bak。...

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public BaseStandardInstaller(String serverName, String serverRoot) {；public void install() throws RaspError, IOException {；private void generateStartScript(String installPath) throws RaspError, IOException {；private boolean generateConfig(String dir, boolean firstInstall) {；private void setRaspConfItem(String key, Object value, String comment) {；public static String read(File file) throws IOException {；public static void write(File file, String content) throws IOException {；public static String runCommand(String[] args) {；另有 10 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0300. `rasp-install/java/src/main/java/com/baidu/rasp/install/GenericInstaller.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install`
- 类型: class GenericInstaller
- 行数: 33
- 类级说明: Created by tyy on 19-5-28. 通用的 RASP 安装模块，不做启动脚本的修改

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public GenericInstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String modifyStartScript(String content) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0301. `rasp-install/java/src/main/java/com/baidu/rasp/install/Installer.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install`
- 类型: interface Installer
- 行数: 36
- 类级说明: Installer 按不同服务器和操作系统写入启动参数、复制 Agent 文件, 并处理备份与幂等安装。

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: void install() throws RaspError, IOException;。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0302. `rasp-install/java/src/main/java/com/baidu/rasp/install/InstallerFactory.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install`
- 类型: class InstallerFactory
- 行数: 128
- 类级说明: InstallerFactory 根据服务器根目录中的标志文件识别 Tomcat、JBoss、 Resin、WebLogic、WildFly/JBoss EAP 等服务器, 再交给平台相关工厂 创建具体 Installer。noDetect 模式会退回 GenericInstaller, 由用户自行处理脚本。

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: protected abstract Installer getInstaller(String serverName, String serverRoot);；public Installer getInstaller(File serverRoot, boolean noDetect) throws RaspError {；public static String detectServerName(String serverRoot) throws RaspError {；public static boolean isWildfly(String serverRoot) throws Exception {；public boolean accept(File file) {；private static boolean detectWildfly(String severRoot) throws Exception {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0303. `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/Jboss4Installer.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install.linux`
- 类型: class Jboss4Installer
- 行数: 87
- 类级说明: Jboss4Installer 按不同服务器和操作系统写入启动参数、复制 Agent 文件, 并处理备份与幂等安装。

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String modifyStartScript(String content) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0304. `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/JbossEAPInstaller.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install.linux`
- 类型: class JbossEAPInstaller
- 行数: 88
- 类级说明: 说明: jbossEAP自动化安装 作者: anyang @create: 2019/03/16 21:03

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public JbossEAPInstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String modifyStartScript(String content) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0305. `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/LinuxInstallerFactory.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install.linux`
- 类型: class LinuxInstallerFactory
- 行数: 58
- 类级说明: LinuxInstallerFactory 按不同服务器和操作系统写入启动参数、复制 Agent 文件, 并处理备份与幂等安装。

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: protected Installer getInstaller(String serverName, String serverRoot) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0306. `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/TomcatInstaller.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install.linux`
- 类型: class TomcatInstaller
- 行数: 158
- 类级说明: Created by OpenRASP on 5/11/17.

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public TomcatInstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installDir) {；public static String foundScriptPath(String installDir) {；protected String modifyStartScript(String content) throws RaspError {；private StringBuilder buildStartupScript(StringBuilder sb, boolean versionFlag) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0307. `rasp-install/java/src/main/java/com/baidu/rasp/install/linux/WeblogicInstaller.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install.linux`
- 类型: class WeblogicInstaller
- 行数: 79
- 类级说明: 说明: weblogic安装 作者: anyang @create: 2018/09/06 16:01

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public WeblogicInstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String modifyStartScript(String content) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0308. `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/Jboss4Installer.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install.windows`
- 类型: class Jboss4Installer
- 行数: 86
- 类级说明: Jboss4Installer 按不同服务器和操作系统写入启动参数、复制 Agent 文件, 并处理备份与幂等安装。

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public Jboss4Installer(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String modifyStartScript(String content) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0309. `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/JbossEAPInstaller.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install.windows`
- 类型: class JbossEAPInstaller
- 行数: 89
- 类级说明: 说明: jbossEAP自动化安装 作者: anyang @create: 2019/04/25 18:49

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public JbossEAPInstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String modifyStartScript(String content) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0310. `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/ResinInstaller.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install.windows`
- 类型: class ResinInstaller
- 行数: 134
- 类级说明: * 说明: resin自动安装 * @author anyang * @date 2018/4/25 19:31

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public ResinInstaller(String serverName, String serverRoot) {；public String getOpenRASPConfig() {；public static int getVersion(String installPath) {；protected String getInstallPath(String serverRoot) {；protected String modifyStartScript(String content) throws RaspError {；protected String getScript(String installPath) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0311. `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/TomcatInstaller.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install.windows`
- 类型: class TomcatInstaller
- 行数: 89
- 类级说明: Created by OpenRASP on 5/15/17.

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public TomcatInstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String modifyStartScript(String content) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0312. `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/WeblogicInstaller.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install.windows`
- 类型: class WeblogicInstaller
- 行数: 79
- 类级说明: 说明: weblogic安装 作者: anyang @create: 2018/09/06 16:01

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public WeblogicInstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String modifyStartScript(String content) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0313. `rasp-install/java/src/main/java/com/baidu/rasp/install/windows/WindowsInstallerFactory.java`
- 模块: Java 安装器
- 包名: `com.baidu.rasp.install.windows`
- 类型: class WindowsInstallerFactory
- 行数: 58
- 类级说明: WindowsInstallerFactory 按不同服务器和操作系统写入启动参数、复制 Agent 文件, 并处理备份与幂等安装。

理解这个文件时, 先把它放回 `Java 安装器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: protected Installer getInstaller(String serverName, String serverRoot) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0314. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/BaseStandardUninstaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall`
- 类型: class BaseStandardUninstaller
- 行数: 142
- 类级说明: @author anyang 说明: 自动卸载基础类 @date 2018/4/25 19:37

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public BaseStandardUninstaller(String serverName, String serverRoot) {；public void uninstall() throws RaspError, IOException {；public void delAllFile(String path) throws RaspError {；public void delRaspFolder(String folderPath) throws RaspError {；protected boolean checkTomcatVersion() {；protected String getUninstallContent(String content) {；protected abstract String getInstallPath(String serverRoot);；protected abstract String getScript(String installPath);；另有 1 个方法签名未在此展开。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0315. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/Uninstaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall`
- 类型: interface Uninstaller
- 行数: 31
- 类级说明: @author anyang 说明: 自动卸载接口 @date 2018/4/25 19:37

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: void uninstall() throws RaspError, IOException;。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0316. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/UninstallerFactory.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall`
- 类型: class UninstallerFactory
- 行数: 57
- 类级说明: UninstallerFactory 按不同服务器和操作系统清理启动参数、恢复备份文件, 并处理重复卸载场景。

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: protected abstract Uninstaller getUninstaller(String serverName, String serverRoot);；public Uninstaller getUninstaller(File serverRoot) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0317. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/Jboss4Uninstaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.linux`
- 类型: class Jboss4Uninstaller
- 行数: 63
- 类级说明: @author anyang 说明:jboss自动卸载 @date 2018/4/25 19:33

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public Jboss4Uninstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String recoverStartScript(String content) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0318. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/JbossEAPUninstaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.linux`
- 类型: class JbossEAPUninstaller
- 行数: 49
- 类级说明: 说明: jbossEAP自动化卸载 作者: anyang @create: 2019/04/25 19:24

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public JbossEAPUninstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String recoverStartScript(String content) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0319. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/LinuxUninstallerFactory.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.linux`
- 类型: class LinuxUninstallerFactory
- 行数: 61
- 类级说明: LinuxUninstallerFactory 按不同服务器和操作系统清理启动参数、恢复备份文件, 并处理重复卸载场景。

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: protected Uninstaller getUninstaller(String serverName, String serverRoot) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0320. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/TomcatUninstaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.linux`
- 类型: class TomcatUninstaller
- 行数: 49
- 类级说明: @author anyang 说明: tomcat自动卸载 @date 2018/4/25 19:34

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public TomcatUninstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String recoverStartScript(String content) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0321. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/WeblogicUninstaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.linux`
- 类型: class WeblogicUninstaller
- 行数: 62
- 类级说明: 说明: weblogic的rasp卸载 作者: anyang @create: 2018/09/06 16:42

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public WeblogicUninstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String recoverStartScript(String content) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0322. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/linux/WildflyUninstaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.linux`
- 类型: class WildflyUninstaller
- 行数: 48
- 类级说明: 说明: wildfly自动化卸载 作者: anyang @create: 2019/04/25 19:25

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public WildflyUninstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String recoverStartScript(String content) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0323. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/windows/Jboss4Uninstaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.windows`
- 类型: class Jboss4Uninstaller
- 行数: 61
- 类级说明: @author anyang 说明: jboss自动卸载 @date 2018/4/25 19:35

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public Jboss4Uninstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String recoverStartScript(String content) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0324. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/windows/JbossEAPUnistaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.windows`
- 类型: class JbossEAPUnistaller
- 行数: 46
- 类级说明: 说明: jbossEAP自动化卸载 作者: anyang @create: 2019/04/25 19:39

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public JbossEAPUnistaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String recoverStartScript(String content) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0325. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/windows/ResinUninstaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.windows`
- 类型: class ResinUninstaller
- 行数: 73
- 类级说明: @author anyang 说明:resin自动卸载 @date 2018/4/25 19:36

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public ResinUninstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String recoverStartScript(String content) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0326. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/windows/TomcatUnInstaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.windows`
- 类型: class TomcatUnInstaller
- 行数: 52
- 类级说明: TomcatUnInstaller 按不同服务器和操作系统清理启动参数、恢复备份文件, 并处理重复卸载场景。

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public TomcatUnInstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String recoverStartScript(String content) {；protected String getScript(String installPath) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0327. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/windows/WeblogicUninstaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.windows`
- 类型: class WeblogicUninstaller
- 行数: 62
- 类级说明: 说明: weblogic的rasp卸载 作者: anyang @create: 2018/09/06 16:42

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public WeblogicUninstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String recoverStartScript(String content) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0328. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/windows/WildflyUninstaller.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.windows`
- 类型: class WildflyUninstaller
- 行数: 48
- 类级说明: 说明: wildfly自动化卸载 作者: anyang @create: 2019/04/25 19:41

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: public WildflyUninstaller(String serverName, String serverRoot) {；protected String getInstallPath(String serverRoot) {；protected String getScript(String installPath) {；protected String recoverStartScript(String content) throws RaspError {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0329. `rasp-install/java/src/main/java/com/baidu/rasp/uninstall/windows/WindowsUninstallerFactory.java`
- 模块: Java 卸载器
- 包名: `com.baidu.rasp.uninstall.windows`
- 类型: class WindowsUninstallerFactory
- 行数: 62
- 类级说明: WindowsUninstallerFactory 按不同服务器和操作系统清理启动参数、恢复备份文件, 并处理重复卸载场景。

理解这个文件时, 先把它放回 `Java 卸载器` 模块。它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。 阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。 当前可抽取的方法线索包括: protected Uninstaller getUninstaller(String serverName, String serverRoot) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0330. `rasp-install/java/src/test/java/AppTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class AppTest
- 行数: 270
- 类级说明: AppTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testMain() {；public void testArgsParser() {；public void testNewInstallerFactory() {；public void testNewUninstallerFactory() {；public void testCheckArgs() {；public void testShowNotice() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0331. `rasp-install/java/src/test/java/AttacherTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class AttacherTest
- 行数: 31
- 类级说明: AttacherTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testDoAttach() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0332. `rasp-install/java/src/test/java/BaseStandardInstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class BaseStandardInstallerTest
- 行数: 53
- 类级说明: BaseStandardInstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testModifyFolerPermission() {；public void testRunCommand() {；public void testFindFile() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0333. `rasp-install/java/src/test/java/BaseStandardUninstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class BaseStandardUninstallerTest
- 行数: 50
- 类级说明: BaseStandardUninstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testCheckTomcatVersion() {；public void testDelRaspFolder() {；public void testUninstall() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0334. `rasp-install/java/src/test/java/InstallerFactoryTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class InstallerFactoryTest
- 行数: 33
- 类级说明: InstallerFactoryTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetInstaller() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0335. `rasp-install/java/src/test/java/LinuxInstallerFactoryTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class LinuxInstallerFactoryTest
- 行数: 36
- 类级说明: LinuxInstallerFactoryTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetInstaller() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0336. `rasp-install/java/src/test/java/LinuxJboss4InstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class LinuxJboss4InstallerTest
- 行数: 32
- 类级说明: LinuxJboss4InstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testModifyStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0337. `rasp-install/java/src/test/java/LinuxJbossEAPInstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class LinuxJbossEAPInstallerTest
- 行数: 32
- 类级说明: LinuxJbossEAPInstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testModifyStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0338. `rasp-install/java/src/test/java/LinuxTomcatInstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class LinuxTomcatInstallerTest
- 行数: 32
- 类级说明: LinuxTomcatInstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testModifyStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0339. `rasp-install/java/src/test/java/LinuxUninstallerFactoryTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class LinuxUninstallerFactoryTest
- 行数: 26
- 类级说明: LinuxUninstallerFactoryTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetUninstaller() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0340. `rasp-install/java/src/test/java/LinuxWeblogicInstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class LinuxWeblogicInstallerTest
- 行数: 62
- 类级说明: LinuxWeblogicInstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetInstallPath() {；public void testGetScript() {；public void testModifyStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0341. `rasp-install/java/src/test/java/LinuxWeblogicUninstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class LinuxWeblogicUninstallerTest
- 行数: 61
- 类级说明: LinuxWeblogicUninstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetInstallPath() {；public void testGetScript() {；public void testRecoverStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0342. `rasp-install/java/src/test/java/TestWildflyInstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class TestWildflyInstallerTest
- 行数: 32
- 类级说明: TestWildflyInstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testModifyStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0343. `rasp-install/java/src/test/java/UninstallerFactoryTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class UninstallerFactoryTest
- 行数: 34
- 类级说明: UninstallerFactoryTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetInstaller() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0344. `rasp-install/java/src/test/java/Utils.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class Utils
- 行数: 49
- 类级说明: Utils 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public static Object invokeStaticMethod(String className, String methodName, Class[] paramTypes, Object... parameters) {；public static String invokeStringMethod(Object object, String methodName, Class[] paramTypes, Object... parameters) {；public static Object invokeMethod(Object object, String methodName, Class[] paramTypes, Object... parameters) {；public static Object invokeMethod(Object object, Class clazz, String methodName, Class[] paramTypes, Object... parameters) {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0345. `rasp-install/java/src/test/java/WindowsInstallerFactoryTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class WindowsInstallerFactoryTest
- 行数: 80
- 类级说明: WindowsInstallerFactoryTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetInstaller() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0346. `rasp-install/java/src/test/java/WindowsJboss4InstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class WindowsJboss4InstallerTest
- 行数: 74
- 类级说明: WindowsJboss4InstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetInstallPath() {；public void testGetScript() {；public void testModifyStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0347. `rasp-install/java/src/test/java/WindowsJboss4UninstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class WindowsJboss4UninstallerTest
- 行数: 62
- 类级说明: WindowsJboss4UninstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetInstallPath() {；public void testGetScript() {；public void testRecoverStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0348. `rasp-install/java/src/test/java/WindowsResinInstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class WindowsResinInstallerTest
- 行数: 32
- 类级说明: WindowsResinInstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testModifyStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0349. `rasp-install/java/src/test/java/WindowsTomcatInstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class WindowsTomcatInstallerTest
- 行数: 74
- 类级说明: WindowsTomcatInstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetInstallPath() {；public void testGetScript() {；public void testModifyStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0350. `rasp-install/java/src/test/java/WindowsTomcatUninstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class WindowsTomcatUninstallerTest
- 行数: 62
- 类级说明: WindowsTomcatUninstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetInstallPath() {；public void testGetScript() {；public void testRecoverStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0351. `rasp-install/java/src/test/java/WindowsUninstallerFactoryTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class WindowsUninstallerFactoryTest
- 行数: 53
- 类级说明: WindowsUninstallerFactoryTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetUninstaller() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0352. `rasp-install/java/src/test/java/WindowsWeblogicInstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class WindowsWeblogicInstallerTest
- 行数: 61
- 类级说明: WindowsWeblogicInstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetInstallPath() {；public void testGetScript() {；public void testModifyStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

### 0353. `rasp-install/java/src/test/java/WindowsWeblogicUninstallerTest.java`
- 模块: 安装器测试
- 包名: `默认包`
- 类型: class WindowsWeblogicUninstallerTest
- 行数: 65
- 类级说明: WindowsWeblogicUninstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。

理解这个文件时, 先把它放回 `安装器测试` 模块。它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。 阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。 当前可抽取的方法线索包括: public void testGetInstallPath() {；public void testGetScript() {；public void testRecoverStartScript() {。
对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。
排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。

## 配置键与接口线索附录

以下键名来自配置类、默认配置和云控 URL 定义的字符串抽取。抽取结果用于定位, 不等同于完整配置语义; 真实默认值和类型仍以 `ConfigItem.java`、`Config.java`、`openrasp.yml` 为准。

- `/v1/agent/dependency`
- `/v1/agent/heartbeat`
- `/v1/agent/log/attack`
- `/v1/agent/log/error`
- `/v1/agent/log/plugin`
- `/v1/agent/log/policy`
- `/v1/agent/rasp`
- `/v1/agent/report`
- `X-Protected-By`
- `algorithm.config`
- `block.content_html`
- `block.content_json`
- `block.content_xml`
- `block.redirect_url`
- `block.status_code`
- `body.maxbytes`
- `clientip.header`
- `cloud.app_id`
- `cloud.app_secret`
- `cloud.backend_url`
- `cloud.enable`
- `cloud.heartbeat_interval`
- `cpu.usage.enable`
- `cpu.usage.interval`
- `cpu.usage.percent`
- `debug.level`
- `decompile.enable`
- `dependency_check.enable`
- `dependency_check.interval`
- `file_monitor.interval`
- `file_monitor.mode`
- `hook.white.ALL`
- `hooks.ignore`
- `iast.enable`
- `inject.custom_headers`
- `inject.urlprefix`
- `log.maxbackup`
- `log.maxburst`
- `log.path`
- `lru.compare_enable`
- `lru.compare_limit`
- `lru.max_size`
- `ognl.expression.minlength`
- `openrasp.ssl_verifypeer`
- `plugin.filter`
- `plugin.maxstack`
- `plugin.timeout.millis`
- `rasp.id`
- `request.param_encoding`
- `response.sampler_burst`
- `response.sampler_interval`
- `sql.slowquery.min_rows`
- `syslog.enable`
- `syslog.facility`
- `syslog.reconnect_interval`
- `syslog.tag`
- `syslog.url`

## Hook 注解索引附录

以下索引来自 Hook 文件中的 `@HookAnnotation`。它能帮助读者把 Hook 类和目标运行时类联系起来, 但具体插桩代码仍要看对应 hookMethod。

## 维护审查清单

- 新增 Hook 时同时核对 @HookAnnotation、hookMethod、CheckParameter.Type、插件 check point 名称和测试样例。
- 新增配置项时同时更新 ConfigItem、默认 openrasp.yml、Config getter/setter、云控覆盖逻辑和文档。
- 修改云控协议时同时核对 CloudRequestUrl、Request 子类、GenericResponse 解析和失败日志。
- 修改安装器时分别验证 Linux/Windows 脚本标记、备份恢复、重复安装和 attach 模式。
- 修改 V8 Java 绑定时同时验证 native 库加载、Context key、Logger/StackGetter 回调和插件超时。
- 遇到检测误报时先还原 Hook 输入参数和插件算法配置, 不要直接改阻断动作。
- 遇到启动失败时先分清 Agent boot、engine module、V8 native、配置文件和服务器探测五个阶段。
- 生成文档时优先引用源码路径和方法名, 避免只复述历史 README。
