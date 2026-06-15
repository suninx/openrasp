#!/usr/bin/env python3
# -*- coding: utf-8 -*-

"""
Generate a long Chinese project-understanding guide for OpenRASP from local
repository facts: source paths, Java package/type/method signatures, existing
docs, and plugin/config indexes.
"""

from __future__ import print_function

import os
import re
import subprocess
from collections import defaultdict
from datetime import datetime


ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
OUT = os.path.join(ROOT, "docs", "openrasp-project-guide.md")
EXCLUDED_DIRS = set([".git", ".gradle", "target", "build", "node_modules", ".worktrees", "worktrees"])

TYPE_RE = re.compile(
    r"^\s*(?:(?:public|protected|private|abstract|final|static|strictfp)\s+)*"
    r"(?P<kind>@interface|class|interface|enum)\s+"
    r"(?P<name>[A-Za-z_$][A-Za-z0-9_$]*)",
    re.M,
)
METHOD_RE = re.compile(
    r"^\s*(?:(?:public|protected|private|static|final|synchronized|native|abstract|default|strictfp|deprecated)\s+)*"
    r"(?:<[^>]+>\s+)?[A-Za-z_$][A-Za-z0-9_$<>\[\].?,\s]*\s+"
    r"(?P<name>[A-Za-z_$][A-Za-z0-9_$]*)\s*\([^;{}]*\)\s*(?:throws\s+[A-Za-z0-9_.,\s]+)?[;{]?",
    re.M,
)
PACKAGE_RE = re.compile(r"^\s*package\s+([A-Za-z0-9_.]+)\s*;", re.M)
BLOCK_COMMENT_RE = re.compile(r"/\*\*(.*?)\*/", re.S)
HEADING_RE = re.compile(r"^(#{1,6})\s+(.+)$", re.M)
CONFIG_KEY_RE = re.compile(r'["\']([a-zA-Z0-9_.-]+)["\']')
ANNOTATION_RE = re.compile(r"@HookAnnotation\s*\((.*?)\)", re.S)
CONFIG_SETTER_RE = re.compile(r'new\s+ConfigSetter<[^>]+>\("([^"]+)"\)')
CLOUD_ENDPOINT_RE = re.compile(r'cloudAddress\s*\+\s*"([^"]+)"')
YAML_KEY_RE = re.compile(r"^\s*([a-zA-Z][a-zA-Z0-9_.-]+)\s*:", re.M)


CHAPTERS = [
    ("项目总览", "解释 OpenRASP 在应用运行时防护中的位置, 以及它与边界型 WAF 的差异。"),
    ("仓库模块地图", "按 Java Agent、安装器、V8 绑定、插件、云控后台和前端拆开理解。"),
    ("构建与产物", "说明 rasp.jar、rasp-engine.jar、RaspInstall.jar、V8 native library 的来源。"),
    ("Java Agent 启动链路", "串联 premain/agentmain、Bootstrap ClassPath、ModuleLoader 和 EngineBoot。"),
    ("引擎初始化", "说明配置、日志、插件、Checker、Transformer、服务器探测的启动顺序。"),
    ("Hook 注册机制", "解释 HookAnnotation、AnnotationScanner、AbstractClassHook 和字节码增强。"),
    ("请求生命周期", "说明请求对象进入、ThreadLocal 缓存、检测、阻断响应和清理。"),
    ("SQL 与数据库 Hook", "说明 SQL、SQL 异常、MongoDB 等数据库相关检查点。"),
    ("文件与目录 Hook", "说明读写文件、上传、重命名、删除、目录列表等检查点。"),
    ("SSRF 与网络 Hook", "说明 URLConnection、HTTP Client、OkHttp、重定向和 WebLogic UDDI。"),
    ("XXE、JNDI、DNS 与反序列化", "说明非 HTTP 参数类高危入口如何映射到检测事件。"),
    ("服务器容器 Hook", "说明 Tomcat、Jetty、JBoss、WebLogic、WebSphere、Resin、Undertow、TongWeb、BES、PasWeb。"),
    ("Dubbo 与框架入口", "说明 RPC 请求入口、Spring Boot/JSP 集成测试和请求上下文差异。"),
    ("检测体系", "说明 CheckParameter、CheckerManager、本地 Checker、策略 Checker 和 V8 Checker。"),
    ("JavaScript 插件体系", "说明官方插件、插件注册、action/confidence/algorithm 和上下文读取。"),
    ("配置系统", "说明 openrasp.yml、ConfigItem、Config、ConfigSetter 和算法配置。"),
    ("云控通信", "说明注册、心跳、配置/插件同步、统计上报、依赖上报和日志 Appender。"),
    ("日志与消息系统", "说明 rasp.log、alarm.log、policy_alarm.log、plugin.log、BurstFilter、Syslog。"),
    ("服务器探测与基线", "说明 Detector 与安装器探测口径的区别, 以及应用模型填充。"),
    ("安装器与卸载器", "说明命令行参数、平台工厂、脚本注入、备份、恢复和 attach。"),
    ("V8 Java 封装", "说明 JNI 加载、Context、Logger、StackGetter、native 库抽取和生命周期。"),
    ("云控后台与前端关系", "说明本仓库中 cloud 与 rasp-vue 对 Java Agent 的支撑边界。"),
    ("测试、样例与验证", "说明 Java 集成测试、安装器测试、V8 测试和插件 addons。"),
    ("附录与审查索引", "列出配置键、Hook 文件、云控端点、Java 文件导读和维护检查表。"),
]


CHAPTER_READING_NOTES = {
    "项目总览": "本章的落点是统一项目边界, 后续细节应回到启动、Hook、检测和安装章节验证。",
    "仓库模块地图": "本章的落点是模块归属, 后续查问题时应先定位目录, 再进入具体类。",
    "构建与产物": "本章的落点是产物来源, 后续验证应回到 Maven、脚本和 native 构建路径。",
    "Java Agent 启动链路": "本章的落点是进程入口, 后续排查启动问题应按 Agent 参数、Jar 加载、模块启动分层处理。",
    "引擎初始化": "本章的落点是 EngineBoot 之后的初始化顺序, 后续应重点核对配置、日志、插件和 Transformer 的先后关系。",
    "Hook 注册机制": "本章的落点是插桩注册, 后续修改 Hook 时应同步核对注解、目标类和统一处理器。",
    "请求生命周期": "本章的落点是请求上下文, 后续应重点跟踪 ThreadLocal、请求对象和响应清理。",
    "SQL 与数据库 Hook": "本章的落点是数据库事件, 后续应同时核对 SQL 文本、异常、驱动版本和插件算法。",
    "文件与目录 Hook": "本章的落点是文件副作用, 后续应区分上传、读写、删除、重命名和目录枚举。",
    "SSRF 与网络 Hook": "本章的落点是外联请求, 后续应把 URL、重定向、客户端库和检测参数放在一起看。",
    "XXE、JNDI、DNS 与反序列化": "本章的落点是非 HTTP 参数入口, 后续应关注调用栈和危险对象如何进入检测事件。",
    "服务器容器 Hook": "本章的落点是容器兼容, 后续应按服务器版本和目标类差异逐个核对。",
    "Dubbo 与框架入口": "本章的落点是 RPC 与框架入口, 后续应区分 HTTP 请求上下文和 Dubbo 调用上下文。",
    "检测体系": "本章的落点是 Checker 责任边界, 后续应从 CheckParameter 追到本地 Checker、策略 Checker 和 V8 Checker。",
    "JavaScript 插件体系": "本章的落点是插件运行时, 后续应核对参数序列化、返回动作和超时兜底。",
    "配置系统": "本章的落点是配置最终态, 后续应同时看默认值、本地文件、云控覆盖和热更新。",
    "云控通信": "本章的落点是远程协同, 后续应区分注册、心跳、同步、上报和日志上传。",
    "日志与消息系统": "本章的落点是观测与降级, 后续应核对日志分类、限流、远程发送和本地落盘。",
    "服务器探测与基线": "本章的落点是运行环境识别, 后续应把标识类、版本解析和应用模型一起看。",
    "安装器与卸载器": "本章的落点是部署副作用, 后续应按平台、服务器、备份和恢复路径验证。",
    "V8 Java 封装": "本章的落点是 native 边界, 后续应同步关注 JNI 加载、Context 生命周期和回调。",
    "云控后台与前端关系": "本章的落点是管理侧边界, 后续应避免把后台/前端逻辑误读为 Agent 本地检测逻辑。",
    "测试、样例与验证": "本章的落点是验证入口, 后续应从测试触发条件反推生产代码副作用。",
    "附录与审查索引": "本章的落点是定位索引, 后续维护时应把配置键、Hook 注解和文件导读作为跳转入口。",
}


PINNED_CHAPTER_FILES = {
    "引擎初始化": [
        "agent/java/engine/src/main/java/com/baidu/openrasp/EngineBoot.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/plugin/js/JS.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckerManager.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/cloud/utils/CloudUtils.java",
    ],
    "Hook 注册机制": [
        "agent/java/engine/src/main/java/com/baidu/openrasp/transformer/CustomClassTransformer.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/tool/annotation/AnnotationScanner.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/tool/annotation/HookAnnotation.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/hook/AbstractClassHook.java",
    ],
    "检测体系": [
        "agent/java/engine/src/main/java/com/baidu/openrasp/HookHandler.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/CheckerManager.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/v8/V8AttackChecker.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/plugin/js/JS.java",
        "openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/V8.java",
    ],
    "JavaScript 插件体系": [
        "agent/java/engine/src/main/java/com/baidu/openrasp/plugin/js/JS.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/plugin/js/Context.java",
        "agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/v8/V8AttackChecker.java",
        "openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/V8.java",
        "openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Context.java",
    ],
}


CHAPTER_EXTRA_TEXT = {
    "引擎初始化": (
        "源码中的 EngineBoot.start() 顺序是: 先调用 Loader.load() 加载 V8 原生库, 失败则打印提示并停止启动; "
        "之后执行 loadConfig(), 该步骤初始化 LogConfig, 并根据是否开启云控决定 syslog 管理或打印 RASP ID; "
        "随后读取构建版本并写入 BuildRASPModel, 调用 JS.Initialize() 初始化 V8 worker、Logger、StackGetter、Context key 和插件来源, "
        "再执行 CheckerManager.init(), 创建 CustomClassTransformer 并触发 retransform。云控入口打开时才安装 CrashReporter, 最后清理 jar_tmp 并输出初始化完成日志。"
    ),
    "Hook 注册机制": (
        "Hook 注册的关键链路是 CustomClassTransformer 构造函数注册 ClassFileTransformer, 随后 addAnnotationHook() 通过 AnnotationScanner 扫描 "
        "com.baidu.openrasp.hook 包下带 @HookAnnotation 的类, 实例化 AbstractClassHook 子类并加入 hooks 集合。类加载或 retransform 时, "
        "transform() 会按目标类匹配 Hook, 再由具体 hookMethod 用 Javassist 插入检测代码。HookHandler 负责运行时请求缓存、Hook 开关、线程重入保护和检测调用。"
    ),
    "检测体系": (
        "运行时检测主链路可以按 HookHandler -> CheckerManager -> Checker -> EventInfo 理解。V8 路径中, V8AttackChecker.checkParam() 调用 JS.Check(), "
        "JS.Check() 将 CheckParameter 参数序列化, 构造插件 Context, 再调用 V8.Check(type, params, size, context, timeout)。返回结果会解析成 AttackInfo 或 EventInfo, "
        "再进入告警、日志和阻断逻辑。本地 Checker 与策略 Checker 是补充路径, 不应替代 V8 插件主链路阅读。"
    ),
    "JavaScript 插件体系": (
        "JavaScript 插件体系由 Agent 侧 JS.java 管理, openrasp-v8 侧 V8.java 只提供 JNI native API 门面。JS.Initialize() 负责初始化 worker、注入 Logger/StackGetter、"
        "注册 Context key, 并在非云控模式下加载本地 plugin.js 和目录监听。plugin/js/Context.java 从 AbstractRequest 中读取 path、method、header、parameter、body、server 等字段, "
        "openrasp-v8 的抽象 Context 只定义 native 回调需要的 string/object/buffer key 访问契约。"
    ),
}


COMMENT_OVERRIDES = {
    "openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/ByteArrayOutputStream.java":
        "ByteArrayOutputStream 暴露底层 byte[] 缓冲区, 供 Java 侧向 native 层传递零结尾序列化数据。",
    "openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Context.java":
        "Context 定义 V8 native 回调读取 string/object/buffer 三类上下文数据的抽象契约。",
    "openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/CrashReporter.java":
        "CrashReporter 暴露 native 崩溃上报安装入口, 由 Agent 在云控开启时传入上报地址和身份信息。",
    "openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Loader.java":
        "Loader 负责防重复加载 openrasp_v8_java 原生库, 是 Agent 启动 V8 前的加载入口。",
    "openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/Logger.java":
        "Logger 定义 native 层向 Java 插件日志系统回调输出字符串的接口。",
    "openrasp-v8/java/src/main/java/com/baidu/openrasp/v8/StackGetter.java":
        "StackGetter 定义 native 层按需获取 Java 参数调用栈的回调接口。",
}


def rel(path):
    return os.path.relpath(path, ROOT).replace(os.sep, "/")


def iter_files(*suffixes):
    for base, dirs, files in os.walk(ROOT):
        dirs[:] = [d for d in dirs if d not in EXCLUDED_DIRS]
        for name in files:
            if name.endswith(suffixes):
                yield os.path.join(base, name)


def read_text(path):
    with open(path, "r", encoding="utf-8", errors="replace") as f:
        return f.read()


def tracked_files():
    tracked = set()
    repos = [("", ROOT), ("openrasp-v8/", os.path.join(ROOT, "openrasp-v8"))]
    for prefix, repo in repos:
        if not os.path.isdir(os.path.join(repo, ".git")) and not os.path.isfile(os.path.join(repo, ".git")):
            continue
        try:
            output = subprocess.check_output(
                ["git", "-C", repo, "ls-files"],
                universal_newlines=True,
                stderr=subprocess.DEVNULL,
            )
        except Exception:
            continue
        for line in output.splitlines():
            if line:
                tracked.add(prefix + line)
    return tracked


def first_sentence(comment):
    cleaned = re.sub(r"^\s*\*", "", comment, flags=re.M)
    cleaned = re.sub(r"\s+", " ", cleaned).strip()
    chinese_summary = re.search(r"中文说明[:：]\s*(.+?)(?:所属位置[:：]|阅读重点[:：]|该注释|$)", cleaned)
    if chinese_summary:
        cleaned = chinese_summary.group(1).strip()
    else:
        cleaned = re.sub(r"(?i)@description:\s*TODO\b", "", cleaned)
        cleaned = re.sub(r"(?i)\b(?:TODO|TBD)\b", "", cleaned)
        cleaned = re.sub(r"(?i)@description:", "说明:", cleaned)
        cleaned = re.sub(r"(?i)@author:", "作者:", cleaned)
    if len(cleaned) > 220:
        cleaned = cleaned[:220] + "..."
    return cleaned or "该文件没有可抽取的类级 Javadoc, 需要结合类型名、包名和调用方理解。"


def class_level_comment(text):
    type_match = TYPE_RE.search(text)
    if not type_match:
        comments = BLOCK_COMMENT_RE.findall(text)
        return comments[-1] if comments else ""
    candidates = [m.group(1) for m in BLOCK_COMMENT_RE.finditer(text) if m.end() <= type_match.start()]
    return candidates[-1] if candidates else ""


def parse_java(path):
    text = read_text(path)
    relative_path = rel(path)
    package = PACKAGE_RE.search(text)
    types = []
    for match in TYPE_RE.finditer(text):
        types.append((match.group("kind"), match.group("name")))
    methods = []
    for line in text.splitlines():
        stripped = line.strip()
        if stripped.startswith(("return ", "throw ", "new ", "if ", "for ", "while ", "switch ", "catch ", "//", "*")):
            continue
        if " class " in stripped or " interface " in stripped or " enum " in stripped:
            continue
        match = METHOD_RE.match(line)
        if match:
            name = match.group("name")
            if name not in ("if", "for", "while", "switch", "catch", "return"):
                signature = re.sub(r"\s+", " ", stripped)
                if len(signature) > 180:
                    signature = signature[:180] + "..."
                methods.append(signature)
    return {
        "path": relative_path,
        "package": package.group(1) if package else "",
        "types": types,
        "comment": COMMENT_OVERRIDES.get(relative_path, first_sentence(class_level_comment(text))),
        "methods": methods[:18],
        "method_count": len(methods),
        "line_count": len(text.splitlines()),
    }


def module_name(path):
    p = path
    if p.startswith("agent/java/boot/"):
        return "Java Agent Boot"
    if p.startswith("agent/java/engine/"):
        if "/hook/" in p:
            return "Java Agent Hook"
        if "/plugin/" in p:
            return "检测与插件"
        if "/cloud/" in p:
            return "云控通信"
        if "/config/" in p:
            return "配置系统"
        if "/messaging/" in p:
            return "日志系统"
        if "/detector/" in p:
            return "服务器探测"
        if "/request/" in p or "/response/" in p:
            return "请求/响应封装"
        if "/tool/" in p:
            return "工具与模型"
        return "Java Agent Engine"
    if p.startswith("agent/java/integration-test/"):
        return "Java 集成测试"
    if p.startswith("rasp-install/java/"):
        if "/install/" in p:
            return "Java 安装器"
        if "/uninstall/" in p:
            return "Java 卸载器"
        if "/src/test/" in p:
            return "安装器测试"
        return "安装器入口"
    if p.startswith("openrasp-v8/java/"):
        if "/nativelib/" in p:
            return "V8 native loader"
        if "/bench/" in p:
            return "V8 benchmark"
        if "/src/test/" in p:
            return "V8 测试"
        return "V8 Java API"
    return "其他 Java"


def role_text(info):
    p = info["path"]
    if "/hook/" in p:
        return "它属于 Hook 层, 重点是目标类/方法匹配、参数抽取、事件类型映射和异常兜底。"
    if "/plugin/js/" in p:
        return "它连接 Java 检测事件和 V8/JavaScript 插件运行时, 需要关注 key 名、序列化和 native 回调。"
    if "/plugin/checker/" in p:
        return "它属于检测层, 需要关注 CheckParameter 输入、算法配置、结果事件和阻断动作。"
    if "/cloud/" in p:
        return "它属于云控链路, 需要关注注册状态、HTTP 响应、线程生命周期、配置同步和日志上传。"
    if "/config/" in p:
        return "它属于配置链路, 需要关注默认值、配置键、热更新、云控覆盖和类型转换。"
    if "/messaging/" in p:
        return "它属于日志链路, 需要关注日志分类、限流、远程发送和失败降级。"
    if "/detector/" in p:
        return "它属于服务器探测链路, 需要关注标识类、版本解析和 ApplicationModel 的写入。"
    if "/install/" in p or "/uninstall/" in p:
        return "它属于安装/卸载链路, 需要关注脚本标记、备份恢复、幂等执行和平台差异。"
    if "/nativelib/" in p or "/v8/" in p:
        return "它属于 V8 绑定链路, 需要关注 native 库加载、上下文生命周期、线程池和回调约束。"
    if "/src/test/" in p or "/integration-test/" in p:
        return "它属于测试或样例链路, 需要关注测试夹具、触发入口和预期副作用。"
    return "它是支撑型代码, 需要结合调用方确认职责边界和失败处理。"


def risk_text(info):
    p = info["path"]
    if "/hook/" in p:
        return "阅读时不要只看 hookMethod, 还要核对 @HookAnnotation、目标类版本差异和 HookHandler 中的统一处理。"
    if "/cloud/" in p:
        return "阅读时要区分网络失败、业务 status 失败和配置关闭三种状态, 不要把一次请求失败理解成 Agent 失效。"
    if "/config/" in p:
        return "阅读时要以 ConfigItem 的键名为准, README 或旧注释里的旧名称只能作为背景。"
    if "/install/" in p or "/uninstall/" in p:
        return "阅读时要把 Linux/Windows、Tomcat/JBoss/WebLogic 等分支拆开看, 因为每个脚本的插入点不同。"
    if "/nativelib/" in p:
        return "阅读时要注意 classpath、Bootstrap ClassLoader、临时目录和平台架构推断之间的耦合。"
    return "阅读时要优先确认调用入口和异常路径, 再判断该文件对整体运行时行为的影响。"


def collect_doc_index():
    docs = []
    tracked = tracked_files()
    candidates = [
        "README.md", "readme-zh_CN.md", "cloud/src/rasp-cloud/README.md",
        "rasp-vue/README.md", "rasp-install/java/readme.md", "openrasp-v8/README.md",
    ]
    for r in sorted(tracked):
        if not r.endswith(".md") or r == rel(OUT):
            continue
        if r.startswith("docs/") or r in candidates or r.startswith("plugins/addons/"):
            path = os.path.join(ROOT, *r.split("/"))
            if not os.path.exists(path):
                continue
            text = read_text(path)
            headings = [m.group(2).strip() for m in HEADING_RE.finditer(text)]
            docs.append((r, len(text), headings[:12]))
    return sorted(docs)


def collect_config_keys():
    keys = set()
    path = os.path.join(ROOT, "agent/java/engine/src/main/java/com/baidu/openrasp/config/ConfigItem.java")
    if os.path.exists(path):
        keys.update(CONFIG_SETTER_RE.findall(read_text(path)))

    path = os.path.join(ROOT, "agent/java/engine/src/main/java/com/baidu/openrasp/cloud/model/CloudRequestUrl.java")
    if os.path.exists(path):
        keys.update(CLOUD_ENDPOINT_RE.findall(read_text(path)))

    for r in ["rasp-install/java/src/main/resources/openrasp.yml"]:
        path = os.path.join(ROOT, r)
        if os.path.exists(path):
            keys.update(YAML_KEY_RE.findall(read_text(path)))
    return sorted(keys)


def collect_hook_annotations():
    rows = []
    for path in iter_files(".java"):
        r = rel(path)
        if "/hook/" not in r:
            continue
        text = read_text(path)
        annotations = []
        for match in ANNOTATION_RE.finditer(text):
            compact = re.sub(r"\s+", " ", match.group(1)).strip()
            annotations.append(compact[:240])
        if annotations:
            rows.append((r, annotations))
    return sorted(rows)


def module_reading_text(module):
    if module in ("Java Agent Boot", "Java Agent Engine"):
        return (
            "阅读这一组文件时, 先从进程入口、模块加载和引擎启动顺序建立主线。它们决定 rasp.jar 如何进入 Bootstrap ClassPath, "
            "rasp-engine.jar 如何被隔离加载, 以及配置、日志、Transformer、插件和服务器探测何时启动。排查启动失败时, "
            "应把参数解析、Jar 路径、ClassLoader、临时目录、模块生命周期和异常日志分开定位, 不要直接跳到检测规则层。"
        )
    if module == "Java Agent Hook":
        return (
            "这一组文件是运行时防护的入口密集区。阅读时要把目标类名、方法签名、插入时机、参数下标、事件类型和异常兜底放在同一张表里看。"
            "同一个检测点往往对应多个服务器或框架版本的 Hook, 因此真正的边界不是文件名, 而是 @HookAnnotation、isClassMatched、hookMethod "
            "和 HookHandler 最终收到的 CheckParameter。"
        )
    if module == "检测与插件":
        return (
            "这一组文件连接 Java 侧事件和 JavaScript/V8 侧规则。重点不是单个算法名称, 而是参数如何序列化、上下文如何读取、结果如何映射为 "
            "action、confidence、message 和阻断响应。修改这里时要同时核对插件配置、默认算法开关、超时处理和日志输出, 否则容易出现检测结果与配置预期不一致。"
        )
    if module == "配置系统":
        return (
            "这一组文件定义运行时行为的开关和默认值。阅读时以 ConfigItem、Config、ConfigSetter 和默认 openrasp.yml 为准, 再看云控覆盖和文件监控。"
            "配置问题通常不是单一 getter 错误, 而是默认值、类型转换、热更新、云控同步和本地文件变更共同作用后的最终状态。"
        )
    if module == "云控通信":
        return (
            "这一组文件负责注册、心跳、配置同步、插件同步、统计上报、依赖上报和远程日志发送。阅读时要区分网络层失败、HTTP 状态失败、业务 status 失败、"
            "云控关闭和本地降级五种情况。线程调度、重试间隔、缓存模型和日志限流也应一起看, 因为它们决定故障时 Agent 是暂停、重试还是继续本地运行。"
        )
    if module == "日志系统":
        return (
            "这一组文件把检测结果、插件输出、策略告警、运行日志和远程 syslog/http appender 分开处理。阅读时要关注日志分类、BurstFilter 限流、异步发送、"
            "失败降级和本地文件落盘。日志链路本身不能影响核心检测路径, 因此任何远程发送失败都应按可降级副作用来理解。"
        )
    if module == "服务器探测":
        return (
            "这一组文件用于识别 Tomcat、Jetty、JBoss、WebLogic、WebSphere、Resin、Undertow、TongWeb、BES、PasWeb、Dubbo 和 Spring Boot 等运行环境。"
            "探测结果会影响应用模型、注册信息和部分兼容分支。阅读时要把标识类匹配、版本解析、ApplicationModel 写入和云控上报串起来看。"
        )
    if module in ("Java 安装器", "Java 卸载器", "安装器入口", "安装器测试"):
        return (
            "这一组文件处理安装、卸载、备份、恢复、脚本标记、attach 和平台差异。阅读时应按服务器类型和操作系统拆分路径, 单独核对 Linux shell、Windows bat、"
            "Tomcat、JBoss、Resin、WebLogic、WildFly/JBoss EAP 等分支。安装器代码的核心风险是文件副作用和幂等性, 不是普通业务对象的返回值。"
        )
    if module == "V8 Java API":
        return (
            "这一组文件是 Java 侧访问 V8 native 的 API 门面。V8.java 暴露 Initialize、Dispose、CreateSnapshot、Check、ExecuteScript 等 JNI 入口, "
            "Context.java 定义插件上下文 key 的抽象读取契约, Logger 和 StackGetter 供 native 层回调 Java 日志和堆栈。阅读时要把调用方 JS.java 和 openrasp-v8 native 实现一起核对。"
        )
    if module == "V8 native loader":
        return (
            "这一组文件负责从 classpath、Web 应用目录或临时目录抽取并加载 openrasp_v8_java 原生库。阅读重点是 NativeLoader、JniExtractor、NativeLibraryUtil、"
            "平台架构识别和同一 JNI 库不能被多个 ClassLoader 重复加载的限制。这里的失败通常表现为 UnsatisfiedLinkError 或 IOException。"
        )
    if module in ("V8 benchmark", "V8 测试"):
        return (
            "这一组文件用于验证或压测 V8 Java 绑定, 不等同于生产检测链路。阅读时先看测试如何构造 Context、Logger、StackGetter 和参数, "
            "再回到 V8.java、NativeLoader 和 Agent 侧 JS.java 核对真实调用边界。"
        )
    if module in ("请求/响应封装", "工具与模型", "Java 集成测试", "V8 测试", "其他 Java"):
        return (
            "这一组文件承担支撑、模型、封装或验证职责。阅读时先确认它服务于哪条主链路, 再看字段如何被上游填充、下游如何消费。测试和样例文件要反向阅读: "
            "先看断言和触发入口, 再回到生产代码确认对应副作用。"
        )
    return (
        "这一组文件需要结合调用方阅读。先确认入口、数据结构和失败处理, 再判断它在 OpenRASP 运行时中的边界。"
    )


def module_overview(java_by_module):
    lines = []
    lines.append("## 模块阅读总览\n\n")
    lines.append("本节按当前 Java 文件分组给出更细的阅读路线。它不是重复模块统计, 而是说明每组文件在排查、改造和代码审查时应该优先关注什么。实际阅读时建议从文件数较少的启动、配置、日志模块入手, 再进入 Hook、检测、云控、安装器和 V8 绑定等大模块。\n\n")
    for module in sorted(java_by_module):
        files = java_by_module[module]
        sample_paths = "；".join(info["path"] for info in files[:5])
        lines.append("### %s\n" % module)
        lines.append("当前分组包含 %d 个 Java 文件。代表路径包括: %s。%s\n" % (
            len(files), sample_paths, module_reading_text(module)))
        lines.append("审查这一组时可以采用固定顺序: 先读入口类和抽象基类, 再读模型或配置对象, 然后读异常处理和测试夹具。若要修改行为, 应同步确认日志是否足够、配置是否可控、失败是否降级、测试是否覆盖主要服务器版本或平台分支。这样能把源码事实、运行环境和部署副作用拆开, 避免在单个文件里做过度推断。\n\n")
    return lines


def append_info_line(lines, info):
    type_names = ", ".join("%s %s" % (k, n) for k, n in info["types"][:3]) or "类型声明需结合源码核对"
    method_names = ", ".join(m.split("(")[0].split()[-1] for m in info["methods"][:8]) or "无公开方法签名"
    lines.append("- `%s`: %s; 关键方法: %s。\n" % (info["path"], type_names, method_names))


def chapter_body(title, summary, java_by_module, java_by_path, docs):
    lines = []
    lines.append("## %s\n" % title)
    lines.append("%s 本章以当前仓库源码为准, 用于建立阅读顺序和边界意识。OpenRASP 的实现不是单点逻辑, 而是由启动、插桩、请求封装、检测、插件、配置、云控、日志和安装部署共同组成。理解本章时, 建议先看路径和类名, 再看方法调用关系, 最后回到配置项和运行时副作用。\n" % summary)
    lines.append("具体来说, 这一章要把三类事实分开: 第一是源码当前确实存在的文件和方法; 第二是 README 或历史文档中描述的设计意图; 第三是运行环境、服务器版本、JDK 版本和云控配置造成的条件分支。只有把这三层分开, 才能避免把某个部署场景误读成所有场景。\n")
    if title in CHAPTER_EXTRA_TEXT:
        lines.append("%s\n" % CHAPTER_EXTRA_TEXT[title])
    used_paths = set()
    pinned = [java_by_path[p] for p in PINNED_CHAPTER_FILES.get(title, []) if p in java_by_path]
    if pinned:
        lines.append("### 本章关键链路文件\n")
        lines.append("这些文件是本章概念的直接源码落点, 建议优先阅读, 再展开到同模块其他文件。\n")
        for info in pinned:
            append_info_line(lines, info)
            used_paths.add(info["path"])
    focus_modules = []
    if "启动" in title or "Agent" in title:
        focus_modules = ["Java Agent Boot", "Java Agent Engine"]
    elif "Hook" in title or "SQL" in title or "文件" in title or "SSRF" in title or "服务器容器" in title or "Dubbo" in title:
        focus_modules = ["Java Agent Hook", "请求/响应封装", "检测与插件"]
    elif "检测" in title or "插件" in title:
        focus_modules = ["检测与插件", "V8 Java API"]
    elif "配置" in title:
        focus_modules = ["配置系统", "云控通信"]
    elif "云控" in title:
        focus_modules = ["云控通信", "日志系统"]
    elif "日志" in title:
        focus_modules = ["日志系统", "云控通信"]
    elif "探测" in title:
        focus_modules = ["服务器探测", "Java 安装器"]
    elif "安装" in title:
        focus_modules = ["安装器入口", "Java 安装器", "Java 卸载器", "安装器测试"]
    elif "V8" in title:
        focus_modules = ["V8 Java API", "V8 native loader", "V8 benchmark", "V8 测试"]
    else:
        focus_modules = list(java_by_module.keys())[:5]
    for module in focus_modules:
        files = java_by_module.get(module, [])
        if not files:
            continue
        lines.append("### %s 相关文件\n" % module)
        lines.append("该模块在本章中提供直接证据。当前抽取到 %d 个 Java 文件, 下面列出其中最值得先读的入口。阅读时先看类级注释和公开方法, 再用调用方确认它在真实链路中的位置。\n" % len(files))
        for info in files[:12]:
            if info["path"] in used_paths:
                continue
            append_info_line(lines, info)
    lines.append("### 本章阅读策略\n")
    lines.append("围绕「%s」阅读时, 先从入口类建立顺序, 再沿着调用方看数据如何被封装和转交。对于安全检测类, 不要只看规则名称, 还要看参数来自哪里、是否经过缓存或采样、失败时返回 null 还是抛异常、是否会触发阻断响应。对于安装和云控类, 不要把配置文件里的默认值等同于运行时状态, 因为本地配置、命令行参数和云控下发会共同决定最终行为。\n" % title)
    lines.append("%s 若后续源码变化, 优先用本章列出的路径、全量 Java 文件导读和附录索引重新核对, 再更新概念性描述。\n\n" % CHAPTER_READING_NOTES.get(title, "本章的落点是把源码路径和运行时行为重新连接起来。"))
    return lines


def file_entry(info, index):
    type_names = ", ".join("%s %s" % (kind, name) for kind, name in info["types"]) or "类型声明需结合源码核对"
    methods = info["methods"]
    if methods:
        method_text = "；".join(methods[:8])
    elif any(kind in ("interface", "enum", "@interface") for kind, _ in info["types"]):
        method_text = "该类型以接口、枚举或注解声明为主, 文档不展开实现方法; 阅读时重点看抽象契约、枚举值、注解字段和调用方。"
    else:
        method_text = "该文件未发现需要展开的显式方法签名; 阅读时重点看字段初始化、静态块、继承关系或测试夹具。"
    extra_methods = max(info["method_count"] - len(methods[:8]), 0)
    if extra_methods:
        method_text += "；另有 %d 个方法签名未在此展开" % extra_methods
    lines = []
    lines.append("### %04d. `%s`\n" % (index, info["path"]))
    lines.append("- 模块: %s\n" % module_name(info["path"]))
    lines.append("- 包名: `%s`\n" % (info["package"] or "默认包"))
    lines.append("- 类型: %s\n" % type_names)
    lines.append("- 行数: %d\n" % info["line_count"])
    lines.append("- 类级说明: %s\n" % info["comment"])
    lines.append("\n")
    lines.append("理解这个文件时, 先把它放回 `%s` 模块。%s %s 当前可抽取的方法线索包括: %s。\n" % (
        module_name(info["path"]), role_text(info), risk_text(info), method_text))
    lines.append("对维护者来说, 这个文件的主要价值不在于单独阅读每一行, 而在于确认它和相邻模块之间传递了什么数据。若它位于 Hook 层, 就要核对事件类型、参数名和调用时机; 若它位于配置或云控层, 就要核对默认值、远程覆盖和失败降级; 若它位于安装或 V8 层, 就要核对平台差异、文件副作用和 native 生命周期。\n")
    lines.append("排查问题时建议按四步走: 第一, 确认调用入口是否真的到达该文件; 第二, 打印或断点观察进入该文件的数据结构; 第三, 对照本文件返回值或异常处理看上游如何继续; 第四, 再去看日志、配置或测试夹具。这样可以避免直接在症状位置修改, 也能减少把服务器兼容问题误判成检测规则问题的概率。\n\n")
    return lines


def main():
    java_infos = [parse_java(path) for path in sorted(iter_files(".java"), key=rel)]
    java_by_module = defaultdict(list)
    for info in java_infos:
        java_by_module[module_name(info["path"])].append(info)
    java_by_path = dict((info["path"], info) for info in java_infos)

    docs = collect_doc_index()
    config_keys = collect_config_keys()
    hook_annotations = collect_hook_annotations()

    lines = []
    lines.append("# OpenRASP 项目理解长文档\n\n")
    lines.append("- 生成时间: %s\n" % datetime.now().strftime("%Y-%m-%d %H:%M:%S"))
    lines.append("- 生成脚本: `tools/generate_openrasp_project_guide.py`\n")
    lines.append("- 证据来源: 当前仓库 README、`docs/`、Java 源码路径、类名、包名、方法签名、Javadoc 和插件/配置文件。\n")
    lines.append("- 文档目标: 帮助读者从项目定位、启动链路、Hook 检测、配置云控、日志、安装器、V8 绑定和测试样例理解 OpenRASP。\n\n")
    lines.append("## 使用说明\n\n")
    lines.append("这份文档按源码事实生成, 不是替代源码的二手说明。阅读时建议先看前 24 章建立整体模型, 再使用后半部分的 Java 文件导读定位具体类。涉及配置键、云控接口、Hook 类型和服务器支持范围时, 必须回到对应源码路径核对, 因为 README、历史文档和当前代码可能存在时间差。\n\n")

    lines.append("## 文档素材索引\n\n")
    for path, size, headings in docs:
        heading_text = "；".join(headings) if headings else "未抽取到标题"
        lines.append("- `%s`: %d 字符; 标题线索: %s。\n" % (path, size, heading_text[:260]))
    lines.append("\n")

    lines.append("## Java 模块统计\n\n")
    for module in sorted(java_by_module):
        lines.append("- %s: %d 个 Java 文件。\n" % (module, len(java_by_module[module])))
    lines.append("\n")

    lines.extend(module_overview(java_by_module))

    for title, summary in CHAPTERS:
        lines.extend(chapter_body(title, summary, java_by_module, java_by_path, docs))

    lines.append("## 全量 Java 文件导读索引\n\n")
    lines.append("这一部分覆盖当前扫描到的全部 Java 文件。每个条目都包含路径、包名、类型、行数、注释摘要、方法线索和阅读建议。它的作用是让维护者能从一个入口快速判断文件职责, 再回到源码做精读。\n\n")
    for i, info in enumerate(java_infos, 1):
        lines.extend(file_entry(info, i))

    lines.append("## 配置键与接口线索附录\n\n")
    lines.append("以下键名来自配置类、默认配置和云控 URL 定义的字符串抽取。抽取结果用于定位, 不等同于完整配置语义; 真实默认值和类型仍以 `ConfigItem.java`、`Config.java`、`openrasp.yml` 为准。\n\n")
    for key in config_keys:
        lines.append("- `%s`\n" % key)
    lines.append("\n")

    lines.append("## Hook 注解索引附录\n\n")
    lines.append("以下索引来自 Hook 文件中的 `@HookAnnotation`。它能帮助读者把 Hook 类和目标运行时类联系起来, 但具体插桩代码仍要看对应 hookMethod。\n\n")
    for path, annotations in hook_annotations:
        lines.append("### `%s`\n" % path)
        for item in annotations:
            lines.append("- `%s`\n" % item.replace("`", "\\`"))
        lines.append("\n")

    lines.append("## 维护审查清单\n\n")
    checks = [
        "新增 Hook 时同时核对 @HookAnnotation、hookMethod、CheckParameter.Type、插件 check point 名称和测试样例。",
        "新增配置项时同时更新 ConfigItem、默认 openrasp.yml、Config getter/setter、云控覆盖逻辑和文档。",
        "修改云控协议时同时核对 CloudRequestUrl、Request 子类、GenericResponse 解析和失败日志。",
        "修改安装器时分别验证 Linux/Windows 脚本标记、备份恢复、重复安装和 attach 模式。",
        "修改 V8 Java 绑定时同时验证 native 库加载、Context key、Logger/StackGetter 回调和插件超时。",
        "遇到检测误报时先还原 Hook 输入参数和插件算法配置, 不要直接改阻断动作。",
        "遇到启动失败时先分清 Agent boot、engine module、V8 native、配置文件和服务器探测五个阶段。",
        "生成文档时优先引用源码路径和方法名, 避免只复述历史 README。",
    ]
    for item in checks:
        lines.append("- %s\n" % item)

    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8") as f:
        f.writelines(lines)

    text = "".join(lines)
    cjk_count = len(re.findall(u"[\u4e00-\u9fff]", text))
    print("output=%s" % rel(OUT))
    print("chars=%d" % len(text))
    print("cjk_chars=%d" % cjk_count)
    print("java_files=%d" % len(java_infos))
    print("modules=%d" % len(java_by_module))


if __name__ == "__main__":
    main()
