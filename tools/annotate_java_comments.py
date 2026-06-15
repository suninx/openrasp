#!/usr/bin/env python3
# -*- coding: utf-8 -*-

"""
Scan Java source files and add concise Chinese class comments where a file has
no Chinese text in comments.
"""

from __future__ import print_function

import os
import re
from datetime import datetime


ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
REPORT_PATH = os.path.join(ROOT, "docs", "java-comment-coverage.md")
EXCLUDED_DIRS = set([".git", ".gradle", "target", "build", "node_modules", ".worktrees", "worktrees"])


CJK_RE = re.compile(u"[\u4e00-\u9fff]")
BLOCK_COMMENT_RE = re.compile(r"/\*.*?\*/", re.S)
LINE_COMMENT_RE = re.compile(r"//.*")
GENERATED_SECTION_RE = re.compile(
    r"\n?\s*\*\s*\n?"
    r"\s*\* 中文(?:注释|说明): .*?\n"
    r"\s*\*\n"
    r"\s*\* 所属位置: .*?\n"
    r"\s*\* 主要职责: .*?\n"
    r"\s*\* 阅读该文件时, 可先关注公开入口、构造函数和被 Hook/安装流程调用的方法,\n"
    r"\s*\* 再结合调用方理解具体运行时行为。\n",
    re.S,
)
TYPE_RE = re.compile(
    r"^(?P<indent>\s*)"
    r"(?:(?:public|protected|private|abstract|final|static|strictfp)\s+)*"
    r"(?P<kind>@interface|class|interface|enum)\s+"
    r"(?P<name>[A-Za-z_$][A-Za-z0-9_$]*)"
)
ANNOTATION_RE = re.compile(r"^\s*@[A-Za-z_$][A-Za-z0-9_$.]*(?:\(.*\))?\s*$")


def iter_java_files():
    for base, dirs, files in os.walk(ROOT):
        dirs[:] = [d for d in dirs if d not in EXCLUDED_DIRS]
        for name in files:
            if name.endswith(".java"):
                yield os.path.join(base, name)


def rel(path):
    return os.path.relpath(path, ROOT)


def read_text(path):
    with open(path, "r", encoding="utf-8") as f:
        return f.read()


def write_text(path, text):
    with open(path, "w", encoding="utf-8", newline="") as f:
        f.write(text)


def extract_comments(text):
    comments = []
    comments.extend(match.group(0) for match in BLOCK_COMMENT_RE.finditer(text))
    comments.extend(match.group(0) for match in LINE_COMMENT_RE.finditer(text))
    return "\n".join(comments)


def has_chinese_comment(text):
    return bool(CJK_RE.search(extract_comments(text)))


def module_description(path):
    path = rel(path).replace(os.sep, "/")
    if path.startswith("agent/java/boot/"):
        return "Java Agent 启动、Bootstrap ClassPath 注入和引擎模块装载"
    if path.startswith("agent/java/engine/"):
        if "/plugin/checker/" in path:
            return "承接 Hook 事件生成的检查参数, 执行本地或策略类安全检查并产出检测事件"
        if "/hook/" in path:
            return "定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件"
        if "/cloud/" in path:
            return "云控注册、心跳、配置同步、统计上报和远程日志通道"
        if "/config/" in path:
            return "本地配置、云控配置和检测算法参数的读取与更新"
        if "/detector/" in path:
            return "应用服务器、框架和运行环境识别"
        if "/dependency/" in path:
            return "应用依赖收集、缓存和上报"
        if "/plugin/" in path:
            return "Java Hook 事件与 JavaScript 插件运行时之间的桥接"
        if "/request/" in path or "/response/" in path:
            return "不同 Web 容器请求与响应对象的统一封装"
        if "/messaging/" in path:
            return "运行日志、异常日志、告警日志和限流发送"
        if "/tool/" in path:
            return "引擎通用工具、反射、采样、缓存和系统信息辅助能力"
        if "/transformer/" in path:
            return "字节码转换器装配、Hook 类匹配和运行期增强入口"
        return "Java Agent 引擎启动、检测、配置和运行时支撑"
    if path.startswith("rasp-install/java/"):
        if "/src/test/" in path:
            return "安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为"
        if "/install/" in path:
            return "按不同服务器和操作系统写入启动参数、复制 Agent 文件, 并处理备份与幂等安装"
        if "/uninstall/" in path:
            return "按不同服务器和操作系统清理启动参数、恢复备份文件, 并处理重复卸载场景"
        return "解析安装/卸载命令行参数, 调度平台相关安装器或卸载器并输出结果码"
    if path.startswith("openrasp-v8/java/bench/"):
        return "V8 Java 绑定性能基准和调用样例, 关注上下文生命周期、参数规模和调用开销"
    if path.startswith("openrasp-v8/java/"):
        if "/src/test/" in path:
            return "V8 Java 绑定测试辅助代码, 用于模拟回调上下文、参数传递和结果校验"
        if "/nativelib/" in path:
            return "从 classpath 或 Web 应用目录抽取 V8 原生库, 处理临时目录、平台命名和加载失败"
        if "/v8/" in path:
            return "封装 Java 到 V8 的上下文创建、脚本加载、插件回调、日志和崩溃上报"
        return "OpenRASP V8 Java 绑定"
    if "integration-test" in path:
        return "集成测试样例应用, 用于触发框架入口、请求调用和 Hook 链路验证"
    return "OpenRASP Java 源码"


def focus_description(path):
    path = rel(path).replace(os.sep, "/")
    if "/src/test/" in path:
        return "关注测试准备的目录结构、输入配置、调用动作和断言的文件副作用。"
    if "/bench/" in path:
        return "关注基准参数、V8 初始化/释放时机以及样例数据如何影响性能结果。"
    if "/hook/" in path:
        return "关注目标类名、目标方法签名、参数下标、事件类型和异常兜底策略。"
    if "/nativelib/" in path:
        return "关注原生库路径选择、临时文件释放、平台差异和重复加载边界。"
    if "/install/" in path or "/uninstall/" in path:
        return "关注启动脚本标记位、备份/恢复逻辑、重复执行时的幂等性和平台差异。"
    if "/cloud/" in path:
        return "关注注册状态、请求重试、线程生命周期和云端配置对本地运行态的影响。"
    if "/config/" in path:
        return "关注默认值、动态更新、类型转换和配置项对检测行为的影响。"
    return "关注公开入口、关键字段、调用方约束和失败时的降级行为。"


def type_label(kind):
    if kind == "class":
        return "类"
    if kind == "interface":
        return "接口"
    if kind == "enum":
        return "枚举"
    if kind == "@interface":
        return "注解"
    return "类型"


def find_type_line(lines):
    for index, line in enumerate(lines):
        stripped = line.strip()
        if not stripped:
            continue
        match = TYPE_RE.match(line)
        if match:
            start = index
            while start > 0:
                previous = lines[start - 1]
                if previous.strip() == "":
                    start -= 1
                    continue
                if ANNOTATION_RE.match(previous):
                    start -= 1
                    continue
                break
            return index, start, match
    return None


def build_comment(path, match):
    name = match.group("name")
    kind = type_label(match.group("kind"))
    description = module_description(path)
    indent = match.group("indent")
    relative = rel(path).replace(os.sep, "/")
    return [
        indent + "/**\n",
        indent + " * 中文说明: %s %s。\n" % (name, description),
        indent + " *\n",
        indent + " * 所属位置: %s。\n" % relative,
        indent + " * 阅读重点: %s\n" % focus_description(path),
        indent + " * 该注释只解释职责和边界, 不改变任何运行时逻辑。\n",
        indent + " */\n",
    ]


def build_comment_section(path, match):
    name = match.group("name")
    description = module_description(path)
    relative = rel(path).replace(os.sep, "/")
    indent = match.group("indent")
    return [
        indent + " * 中文说明: %s %s。\n" % (name, description),
        indent + " *\n",
        indent + " * 所属位置: %s。\n" % relative,
        indent + " * 阅读重点: %s\n" % focus_description(path),
        indent + " * 该注释只解释职责和边界, 不改变任何运行时逻辑。\n",
    ]


def previous_javadoc_range(lines, insert_index):
    index = insert_index - 1
    while index >= 0 and lines[index].strip() == "":
        index -= 1
    if index < 0 or lines[index].strip() != "*/":
        return None
    end = index
    while index >= 0:
        if lines[index].lstrip().startswith("/**"):
            return index, end
        index -= 1
    return None


def strip_generated_sections(text):
    return GENERATED_SECTION_RE.sub("\n", text)


def annotate_file(path):
    original = read_text(path)
    text = strip_generated_sections(original)
    if text != original:
        write_text(path, text)
    if has_chinese_comment(text):
        return "covered-updated" if text != original else "covered"
    lines = text.splitlines(True)
    found = find_type_line(lines)
    if not found:
        return "skipped-no-type"
    type_index, insert_index, match = found
    existing_javadoc = previous_javadoc_range(lines, insert_index)
    if existing_javadoc:
        start, end = existing_javadoc
        lines[end:end] = build_comment_section(path, match)
    else:
        comment = build_comment(path, match)
        if insert_index > 0 and lines[insert_index - 1].startswith("import "):
            comment.insert(0, "\n")
        lines[insert_index:insert_index] = comment
    write_text(path, "".join(lines))
    return "annotated-updated" if text != original else "annotated"


def main():
    java_files = sorted(iter_java_files())
    annotated = []
    covered = []
    skipped = []
    for path in java_files:
        status = annotate_file(path)
        if status.startswith("annotated"):
            annotated.append(rel(path))
        elif status.startswith("covered"):
            covered.append(rel(path))
        else:
            skipped.append((rel(path), status))

    os.makedirs(os.path.dirname(REPORT_PATH), exist_ok=True)
    with open(REPORT_PATH, "w", encoding="utf-8") as report:
        report.write("# Java 中文注释覆盖报告\n\n")
        report.write("- 生成时间: %s\n" % datetime.now().strftime("%Y-%m-%d %H:%M:%S"))
        report.write("- Java 源文件总数: %d\n" % len(java_files))
        report.write("- 原本已有中文注释文件数: %d\n" % len(covered))
        report.write("- 本次自动补充中文注释文件数: %d\n" % len(annotated))
        report.write("- 未自动处理文件数: %d\n\n" % len(skipped))
        report.write("## 本次补充中文注释的文件\n\n")
        for item in annotated:
            report.write("- `%s`\n" % item)
        report.write("\n## 已有中文注释的文件\n\n")
        for item in covered:
            report.write("- `%s`\n" % item)
        if skipped:
            report.write("\n## 未自动处理的文件\n\n")
            for item, status in skipped:
                report.write("- `%s`: %s\n" % (item, status))

    print("java_files=%d" % len(java_files))
    print("covered=%d" % len(covered))
    print("annotated=%d" % len(annotated))
    print("skipped=%d" % len(skipped))
    print("report=%s" % rel(REPORT_PATH))


if __name__ == "__main__":
    main()
