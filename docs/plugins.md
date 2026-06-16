# OpenRASP JavaScript 插件系统深度分析文档

> 版本: 2022-0908-1700 (官方插件) | 分析日期: 2026-06-15

---

## 一、插件架构总览

### 1.1 整体架构

OpenRASP 插件系统采用 **事件驱动 + Hook 注册** 架构。核心流程如下:

```
请求进入 --> Agent(Hook点) --> JS插件(检测逻辑) --> 返回 action(block/log/ignore)
```

每个插件通过 `new RASP(plugin_name)` 创建实例，然后通过 `plugin.register(checkpoint, callback)` 注册到对应的检测点(Hook Point)。

### 1.2 检测点(Hook Points)一览

| 检测点名称 | 触发时机 | 说明 |
|---|---|---|
| `sql` | SQL 查询执行前 | 检测 SQL 注入 |
| `sql_exception` | SQL 执行抛出异常后 | 检测报错注入 |
| `ssrf` | 发起 HTTP 请求前 | 检测 SSRF |
| `ssrfRedirect` | SSRF 重定向后 | 检测重定向 SSRF |
| `readFile` | 读取文件时 | 检测任意文件读取 |
| `writeFile` | 写入文件时 | 检测 WebShell 写入 |
| `deleteFile` | 删除文件时 | 检测任意文件删除 |
| `include` | 文件包含时 | 检测文件包含漏洞 |
| `directory` | 列目录时 | 检测目录遍历 |
| `fileUpload` | 文件上传时 | 检测恶意文件上传 |
| `webdav` | WebDAV 操作时 | 检测 MOVE 方式上传后门 |
| `rename` | 文件重命名时 | 检测重命名获取 WebShell |
| `link` | 创建文件链接时 | 检测链接方式获取 WebShell |
| `command` | 系统命令执行前 | 检测命令注入/执行 |
| `xxe` | XML 解析时 | 检测 XXE 攻击 |
| `ognl` | OGNL 表达式求值时 | 检测 OGNL 代码执行 |
| `eval` | 代码执行时 | 检测 eval 类后门 |
| `deserialization` | 反序列化时 | 检测反序列化攻击 |
| `jndi` | JNDI 查找时 | 检测 JNDI 注入 |
| `dns` | DNS 查询时 | 检测 DNSLog 域名 |
| `loadLibrary` | 加载动态库时 | 检测 UNC 路径加载 |
| `request` | HTTP 请求到达时 | 请求级别的检测 |
| `requestEnd` | HTTP 请求结束时 | 响应级别的检测 |
| `response` | 响应返回前 | 检测敏感信息泄露 |

### 1.3 返回值规范

每个检测函数必须返回一个对象，包含以下字段:

```javascript
{
    action:     'block' | 'log' | 'ignore',  // 动作: 拦截/记录日志/忽略
    message:    '报警信息',                    // 报警描述
    confidence: 0-100,                         // 置信度，数值越高越确定是攻击
    algorithm:  '算法名称'                     // 使用的检测算法标识
}
```

### 1.4 文件结构

```
plugins/
  official/
    plugin.js              -- 官方主插件，包含全部检测逻辑(3240行)
  iast/
    plugin.js              -- IAST 交互式安全测试插件(312行)
  addons/
    001-xss-demo.js        -- XSS 检测示例(已废弃)
    002-detect-scanner.js  -- 扫描器识别插件
    003-unusual-request.js -- 异常请求检测插件
    004-identify-file-writer.js -- 文件写入监控插件
    888-block-all.js       -- 全量拦截测试插件
    999-event-logger.js    -- 事件日志记录插件
    999-event-logger-normailize.js -- 事件日志(含SQL范式化)
```

---

## 二、官方 plugin.js 算法配置详解

官方插件是 OpenRASP 的核心，共 3240 行代码，实现了对 20+ 种 Web 攻击的检测。

### 2.1 全局配置 `meta`

```javascript
meta: {
    all_log: true,      // 观察模式: 将所有 block 降级为 log，仅记录不拦截
    is_dev: false,      // 研发模式: 开启更多性能消耗的检测，关闭误报过滤
    log_event: false,   // 事件日志: 将所有应用行为打印到 plugin.log
    schema_version: 1   // 配置版本号
}
```

**关键逻辑**: 当 `all_log = true` 时，启动阶段会遍历所有算法配置，将 `action == 'block'` 改为 `'log'`（`xxe_disable_entity` 除外）。这是 OpenRASP 的"观察模式"，用于上线初期收集数据而不影响业务。

### 2.2 SQL 注入检测 -- 4 套算法

#### 算法1: `sql_userinput` -- 用户输入匹配算法

**核心思想**: 检查用户输入是否完整出现在 SQL 语句中，并导致 SQL 语句的 token 结构发生变化。

**检测流程**:

```
1. 遍历 GET/POST/Cookie/Header/JSON 参数
2. 过滤长度 < min_length(默认8) 的输入
3. [可选] 预过滤: 输入必须包含 select|file|from|; 等关键词
4. 检查输入是否出现在 SQL 语句中
5. 过滤误报: 逗号分隔列表(1,2,3,4)、数据库管理器(phpmyadmin)
6. 对 SQL 进行 tokenize，使用 is_token_changed() 判断输入是否跨越了 >= 2 个 token
7. [反探测] 当 token 差异 < 10 时，检查是否有 >= 2 个非 SQL 关键词 token
```

**`is_token_changed()` 算法详解**:
- 将 SQL 语句切分为 token 数组
- 找到用户输入在 SQL 中的起始位置和结束位置
- 计算跨越的 token 数量(称为 `diff`)
- 如果 `diff >= distance`（默认2，长输入为3），则认为 SQL 结构被改变
- 反探测模式下: 当 `diff < 10` 时，检查被跨越的 token 中是否有 >= 2 个非 SQL 关键词，防止 WAF 绕过

**参数来源覆盖**: GET/POST 参数、Cookie（自动解析）、特定 Header（User-Agent/Referer/X-Forwarded-For）、JSON Body（递归处理嵌套对象）。

#### 算法2: `sql_policy` -- SQL 语句策略检查(SQL防火墙)

**核心思想**: 对 SQL 语句进行 tokenize 后，逐 token 检查危险特征。

**检测项**:

| 特征 | 配置键 | 说明 | 默认状态 |
|---|---|---|---|
| 多语句执行 | `stacked_query` | 检测 `;` 分隔的多条 SQL | 关闭 |
| 十六进制值 | `no_hex` | 检测 `0x4142...` | 关闭 |
| MySQL版本注释 | `version_comment` | 检测 `/*!50000 ...*/` | 开启 |
| 函数黑名单 | `function_blacklist` | load_file/benchmark/sleep/updatexml 等 | 开启 |
| 敏感函数频次 | `function_count` | chr()/char() 超过5次 | 关闭 |
| UNION NULL | `union_null` | 检测 `UNION SELECT NULL,NULL,...` | 开启 |
| INTO OUTFILE | `into_outfile` | 检测写文件操作 | 开启 |
| information_schema | `information_schema` | 检测读取元数据表 | 关闭 |

**函数黑名单详解**:
- **文件操作**: `load_file` -- 读取服务器文件
- **时间差注入**: `benchmark`、`sleep`、`pg_sleep` -- 延迟判断注入
- **探测阶段**: `is_srvrolemember` -- MSSQL 角色探测
- **报错注入**: `updatexml`、`extractvalue` -- MySQL 报错注入经典函数
- **盲注函数**: `hex`、`mid`、`ord`、`ascii`、`bin`（默认关闭，因为误报较多）

#### 算法3: `sql_exception` -- 数据库异常检测

**核心思想**: 监控数据库返回的错误码，异常错误码可能是报错注入的信号。

**支持的数据库及关键错误码**:

| 数据库 | 错误码 | 说明 |
|---|---|---|
| MySQL | 1060 | 重复列名(报错注入) |
| MySQL | 1062 | 重复键值(rand函数报错注入) |
| MySQL | 1064 | SQL 语法错误 |
| MySQL | 1105 | XPATH 语法错误 |
| MySQL | 1367 | 非法几何值 |
| PostgreSQL | 42601 | 语法错误 |
| PostgreSQL | 22P02 | 类型转换错误 |
| SQLite | 1 | 通用错误(语法/MATCH异常) |
| Oracle | 933/904/907/911 | 语法错误/无效标识符等 |
| MSSQL | 105/245 | 未闭合引号/类型转换失败 |
| HSQL | -5583/-5584/-5590 | 格式错误的标识符/字符串 |

**误报过滤**: 对 MySQL 1062 错误，仅当 SQL 中包含 `rand` 时才报警; 对 1064 错误，仅当错误信息包含 `syntax` 且 SQL 不含 `IN()` 空语法时才报警。

#### 算法4: `sql_regex` -- 正则表达式应急算法

**用途**: 应急使用，默认关闭。允许管理员自定义正则匹配 SQL 语句。注意 ReDoS 风险。

### 2.3 SSRF 检测 -- 5 套算法

#### 算法1: `ssrf_userinput` -- 用户输入匹配 + Rebind 检测

**检测逻辑**:
1. 判断 URL 是否来自用户输入
2. 解析目标 IP，检查是否为内网地址（`127.x`、`10.x`、`192.168.x`、`172.16-31.x`、`0.0.0.x`）
3. 检查 IPv6 内网地址 `[::]`、`[::1]`
4. 白名单: `*.bcebos.com`（百度云OSS）、`*.aliyuncs.com`（阿里云OSS）

**Rebind 检测**: 重定向场景下，对比原始 IP/hostname 和重定向后的 IP/hostname，即使原始请求指向外网，重定向到内网也会被拦截。

#### 算法2: `ssrf_aws` -- 云平台 Metadata 拦截

拦截对以下云平台 Metadata 服务的访问:
- AWS: `169.254.169.254`
- 阿里云: `100.100.100.200`
- Azure: `168.63.129.16`
- Google Cloud: `metadata.google.internal`

#### 算法3: `ssrf_common` -- DNSLog 域名拦截

检查目标域名是否属于已知的 DNSLog/漏洞探测平台，包括:
`ceye.io`、`exeye.io`、`sslip.io`、`nip.io`、`oastify.com`、`burpcollaborator.net`、`dnslog.cn`、`ngrok.io`、`pipedream.net` 等 40+ 域名。

#### 算法4: `ssrf_obfuscate` -- IP 混淆检测

检测数字形式的 IP 地址，如 `http://2130706433`（即 `http://127.0.0.1`）。默认关闭，因为十六进制等混淆方式容易误报。

#### 算法5: `ssrf_protocol` -- 危险协议检测

拦截以下协议: `file`、`gopher`、`local_file`、`local-file`、`jar`、`netdoc`、`dict`、`php`、`phar`、`compress.zlib`、`compress.bzip2`

### 2.4 文件操作检测

#### 任意文件读取 (`readFile`) -- 5 套算法

**算法1 `readFile_userinput`**: 用户输入匹配，检查请求路径是否以用户输入结尾（支持路径穿越 `../`）。使用白名单排除常见文件类型（.doc/.xls/.zip/.jpg 等）。

**算法2 `readFile_userinput_http`**: 拦截通过 `file_get_contents` 等函数读取 `http://` / `https://` 内容的行为。

**算法3 `readFile_userinput_unwanted`**: 拦截 `file://`、`php://` 等特殊协议。

**算法4 `readFile_outsideWebroot`**: 检测读取 Web 目录之外的文件（使用 `../../` 跳出），默认关闭。

**算法5 `readFile_unwanted`**: 文件探针算法，检测对敏感文件的读取:
- `/etc/passwd`、`/etc/shadow`、`/etc/issue`
- `/root/.bash_history`、`/root/.bash_profile`
- Windows: `c:\windows\system32\inetsrv\metabase.xml`

#### 文件写入 (`writeFile`) -- 3 套算法

**算法1 `writeFile_NTFS`**: 拦截 NTFS Alternate Data Streams 写入（`::$DATA`），防止绕过文件名限制。

**算法2 `writeFile_script`**: 拦截向 `.php`、`.jsp`、`.asp`、`.py`、`.sh` 等脚本文件的写入操作。可配置是否关联用户输入。

**算法3 `writeFile_reflect`**: 通过堆栈分析检测由反射/反序列化触发的 JSP 文件写入。

#### 文件删除 (`deleteFile`)

检查用户输入是否包含 `../` 路径穿越，防止任意文件删除。

#### 文件重命名/链接 (`rename`/`link`)

检测将非脚本文件（如 `.jpg`）重命名/链接为脚本文件（如 `.php`）的行为。典型场景: CVE-2018-9134 dedecms 后台重命名 getshell。

### 2.5 文件上传检测 (`fileUpload`)

**WebDAV 方式** (`fileUpload_webdav`): 检测 MOVE 方法将非脚本文件移动为脚本文件，针对 Tomcat 环境。

**Multipart 脚本文件** (`fileUpload_multipart_script`): 拦截上传 `.php`、`.jsp`、`.asp`、`.sh` 等脚本文件以及 `.htaccess`、`.user.ini` 配置文件。

**Multipart HTML 文件** (`fileUpload_multipart_html`): 拦截 `.htm`、`.html`、`.js` 文件上传，防止钓鱼和 CORS 绕过。默认关闭。

**Multipart 可执行文件** (`fileUpload_multipart_exe`): 拦截 `.exe`、`.dll`、`.bat` 等文件上传。默认关闭。

### 2.6 命令执行检测 (`command`) -- 6 套算法

#### 算法1: `command_reflect` -- 反射/反序列化命令执行

**Java 堆栈分析** (`validate_stack_java`):

扫描调用堆栈，识别以下已知攻击框架和工具:
- `ysoserial.Pwner` -- YsoSerial 反序列化工具
- `org.su18` -- ysuserial 工具
- `net.rebeyond.behinder` -- 冰蝎 WebShell
- `com.fasterxml.jackson.databind` -- Jackson 反序列化
- `ognl.OgnlRuntime` -- OGNL 表达式注入
- 以及 20+ 个已知漏洞相关类，如 `XStream`、`XMLDecoder`、`Commons Collections`、`Fastjson`、`SpEL`、`FreeMarker`、`Groovy`、`BeanShell`、`Shiro`、`C3P0` 等

**PHP 堆栈分析** (`validate_stack_php`):
- 检测 `runtime-created function`（eval/assert/create_function 生成的函数）
- 检测 `regexp code@`（preg_replace /e 修饰符）
- 检测嵌套 `eval()\'d code`（eval 出现两次以上 = WebShell）
- 检测 `call_user_func` 直接调用系统命令

#### 算法2: `command_userinput` -- 命令注入检测

与 SQL 注入检测类似的思路:
1. 遍历所有用户输入参数
2. 检查输入是否出现在命令字符串中
3. 使用 `RASP.cmd_tokenize()` 对命令进行分词
4. 通过 `is_token_changed()` 检测命令结构是否被改变
5. Java 环境下，仅当命令匹配 `sh.*-c` 模式时才检测（过滤不可利用的场景）

#### 算法3: `command_common` -- 渗透命令识别

正则匹配常见的渗透操作:
- `cat /etc/passwd` -- 读取密码文件
- `nc -e /bin/sh` -- 反弹 Shell
- `bash -i /dev/tcp/` -- Bash 反弹 Shell
- `subprocess.call(/bin/sh)` -- Python 命令执行
- `fsockopen(/bin/sh)` -- PHP 反弹 Shell
- Perl/Python socket + exec 组合
- Base64 编码的命令 `{echo,...}{base64,-d}`

#### 算法4: `command_error` -- 语法异常和敏感操作检测

**敏感 Token 检测**: 检测 `$IFS`、`${IFS}` 等命令分隔符替代技巧（绕过空格过滤）。

**敏感连接命令检测**: 检测 `| curl`、`; bash`、`| cat`、`; sh` 等管道/分号后跟敏感命令的模式。

**引号不匹配检测**: 统计双引号 `"`、反引号 `` ` ``、单引号 `'` 的数量，奇数个说明存在注入导致的引号不闭合。

#### 算法5: `command_other` -- 全量命令记录

记录或拦截所有命令执行操作。默认 `ignore`，可配置为 `block` 实现白名单模式。

#### 算法6: `command_dnslog` -- DNSlog 类命令检测

两层检测:
1. 命令中包含网络工具: `curl`、`ping`、`wget`、`nslookup`、`dig`
2. 命令中包含 DNSLog 域名: `.ceye.io`、`.dnslog.cn`、`.burpcollaborator.net` 等

### 2.7 XXE 检测 (`xxe`)

**算法1 `xxe_disable_entity`**: 禁用外部实体加载（通过 Java XML 解析器配置实现）。支持 DOM/DOM4J/JDOM/SAX/StAX 五种解析器。

**算法2 `xxe_protocol`**: 拦截使用危险协议加载外部实体: `ftp`、`dict`、`gopher`、`netdoc`、`mailto`。同时检测 Windows UNC 路径 (`\\`)，防止 NTLM 信息泄露。

**算法3 `xxe_file`**: 检测使用 `file://` 协议读取文件，特别是:
- 使用 `../` 路径穿越
- 使用 URL 注释 `#` 或参数 `?`
- 绝对路径且非 XML/XSD/DTD 文件
- 与用户输入关联

### 2.8 OGNL 代码执行检测 (`ognl`)

**算法1 `ognl_blacklist`**: 黑名单匹配，包含 17 个危险关键词:
- OGNL 内部类: `OgnlContext`、`TypeConverter`、`MemberAccess`、`ClassResolver`
- Java 危险类: `Runtime`、`ProcessBuilder`、`System`、`ClassLoader`
- 框架类: `ActionContext`

**算法2 `ognl_length_limit`**: 长度限制，超过 400 字符的 OGNL 表达式报警。正常业务很少使用超长 OGNL。

### 2.9 反序列化检测 (`deserialization`)

**黑名单类**（12个）:
- Apache Commons Collections 3/4 的 `ChainedTransformer`、`InvokerTransformer`、`InstantiateTransformer`
- Groovy `ConvertedClosure`、`MethodClosure`
- Spring `ObjectFactory`、`ClassPathXmlApplicationContext`
- Xalan `TemplatesImpl`（两个包路径）
- C3P0 `PoolBackedDataSourceBase`

### 2.10 JNDI 注入检测 (`jndi`)

拦截所有 JNDI 调用，包括 `ldap://`、`rmi://` 等远程查找。用于防御 Log4Shell (CVE-2021-44228) 等漏洞。

### 2.11 DNS 查询检测 (`dns`)

拦截查询 DNSLog 类域名的行为，域名列表与 SSRF 共用。

### 2.12 代码执行检测 (`eval`)

正则匹配 `base64_decode`、`gzuncompress`、`create_function` 等 PHP 危险函数。默认关闭。

### 2.13 动态库加载检测 (`loadLibrary`)

仅 Windows 环境下生效，拦截通过 UNC 路径 (`\\server\share`) 加载 DLL 的行为。

### 2.14 敏感信息泄露检测 (`response_dataLeak`)

检查 HTTP 响应中是否包含:
- **身份证号**: 18 位，使用加权校验和算法验证
- **手机号**: 中国手机号格式，含运营商前缀验证
- **银行卡号**: 使用 Luhn 算法验证

仅检查 `html`、`json`、`xml` 类型的 Content-Type。

### 2.15 XSS 检测 (`xss_userinput` / `xss_echo`)

**算法1 `xss_echo`** (PHP专用): 检测 PHP 直接输出 GPC 参数的情况（如 `echo $_GET['name']`），当输出包含 HTML 标签时报警。

**算法2 `xss_userinput`**: 用户输入匹配算法，当用户输入长度 > 15 且匹配 `<script>`/`<iframe>` 等标签正则时，在响应阶段拦截。默认关闭。

### 2.16 PHP WebShell 检测 -- 5 套算法

**算法1 `webshell_eval`**: 拦截中国菜刀后门的 `eval()` 执行模式。

**算法2 `webshell_command`**: 拦截通过 `eval/system/exec` 执行命令的后门。

**算法3 `webshell_file_put_contents`**: 拦截通过 `file_put_contents` 写入 WebShell 的后门。

**算法4 `webshell_callable`**: 拦截通过 `array_map`/`array_walk`/`array_filter` + 危险函数的后门。危险函数列表: `system`、`exec`、`passthru`、`proc_open`、`shell_exec`、`popen`、`pcntl_exec`、`assert`。

**算法5 `webshell_ld_preload`**: 拦截通过 `putenv` 设置 `LD_PRELOAD`/`LD_AUDIT`/`GCONV_PATH` 环境变量的后门技术。

---

## 三、核心工具函数分析

### 3.1 `has_traversal(path)` -- 路径穿越检测

将路径中的 `\` 统一为 `/`，然后查找是否存在两个或以上的 `/../`。只出现一个 `/../` 不判定为穿越（可能是正常路径），出现两个即判定。

### 3.2 `is_token_changed()` -- Token 结构变化检测

这是 OpenRASP "零规则检测" 的核心算法:
1. 将代码（SQL/命令）进行分词(tokenize)
2. 找到用户输入在代码中的位置
3. 计算用户输入跨越了多少个 token
4. 如果跨越 >= 2 个 token，说明用户输入改变了代码结构，判定为注入

### 3.3 `lcs_search()` -- 最长公共子串算法

使用动态规划计算两个字符串的最长公共子串(LCS)。用于在用户输入与目标路径/语句之间寻找共同部分，应对用户输入被部分修改的场景。

### 3.4 `validate_stack_java()` -- Java 堆栈验证

扫描 Java 调用堆栈:
1. 区分用户代码和 JDK 框架代码
2. 匹配已知漏洞利用链（20+ 个签名）
3. 检测工具特征（YsoSerial、冰蝎等）

### 3.5 `get_all_parameter()` -- 参数聚合

将以下来源的参数合并为统一的参数集合:
- GET/POST 参数 (`context.parameter`)
- Cookie（自动解析 `context.header.cookie`）
- 特定 Header（User-Agent、Referer、X-Forwarded-For）
- JSON Body（递归展开嵌套对象）

---

## 四、IAST 插件分析 (`plugins/iast/plugin.js`)

### 4.1 概述

IAST (Interactive Application Security Testing) 插件用于交互式安全测试。它不主动拦截攻击，而是收集所有 Hook 点的信息，发送给独立的 IAST 扫描服务器进行分析。

### 4.2 配置

```javascript
{
    fuzz_server:     'http://127.0.0.1:25931/openrasp-result',  // 扫描服务器地址
    request_timeout: 5000,                                       // 请求超时(毫秒)
    byhost_regex:    '.*'                                        // 适用的主机名正则
}
```

### 4.3 工作原理

1. **Hook 收集阶段**: 注册所有检测点（sql/ssrf/command/xxe 等 16 个），在每个检测点触发时调用 `add_hook()` 将信息存入 `context.hook_info` 数组
2. **堆栈哈希**: 对调用堆栈计算 32 位哈希值（XOR + 位移），用于去重和关联
3. **扫描请求识别**: 检查 HTTP Header 中是否包含 `scan-request-id`，如有则为 IAST 扫描器发出的测试请求
4. **过滤机制**: 通过 `x-iast-filter` Header 传递 JSON 过滤条件，只记录匹配的 Hook 信息
5. **结果发送**: 在 `requestEnd` 事件中，将收集到的 Hook 信息通过 HTTP POST 发送给扫描服务器

### 4.4 发送的数据结构

```javascript
{
    web_server:     { host, port },     // Web 服务器信息
    context:        { ... },            // HTTP 请求上下文
    hook_info:      [ ... ],            // 所有触发的 Hook 信息
    plugin_version: '2019-1220-1800'    // 插件版本
}
```

### 4.5 支持的检测点

sql、ssrf、directory、readFile、include、writeFile、fileUpload、webdav、rename、command、xxe、ognl、deserialization、eval、mongodb、deleteFile

---

## 五、Addon 插件说明

Addon 插件是可选的扩展插件，按文件名数字顺序加载。它们通常用于特定场景或作为示例。

### 5.1 `001-xss-demo.js` -- XSS 检测示例

**状态**: 已废弃（文件内有明确标注）

**功能**: 在 `request` 阶段检测 XSS 攻击。使用正则 `<script|<iframe|javascript:` 匹配所有请求参数。

**局限性**:
- Java 版本需要设置 `request.param_encoding` 才能使用
- PHP 版本不支持 `request` 检测点
- 已被官方插件的 `xss_userinput` 和 `xss_echo` 算法取代

### 5.2 `002-detect-scanner.js` -- 扫描器识别

**功能**: 通过 User-Agent 特征识别已知的安全扫描器。

**检测方式**:
1. 检查特定 Header: `acunetix-product`（Acunetix）、`x-wipp`
2. 匹配 UA 中的扫描器关键词（34个），包括:
   - 商业扫描器: `nessus`、`netsparker`、`webinspect`、`acunetix`
   - 开源工具: `sqlmap`、`nikto`、`dirbuster`、`w3af`、`hydra`、`nmap nse`
   - 通用特征: `attack`、`scan`、`vulnerability`、`exploit`

**动作**: 匹配到即 `block` 拦截。

### 5.3 `003-unusual-request.js` -- 异常请求检测

**功能**: 检测不常见的 HTTP 请求特征。

**检测规则**:
1. 缺少 `Accept` 请求头 -- 正常浏览器都会发送
2. 非 GET/POST/HEAD 方法 -- 如 PUT/DELETE/OPTIONS/TRACE 等

**适用场景**: 对抗简单的自动化工具和自定义脚本攻击。

### 5.4 `004-identify-file-writer.js` -- 文件写入监控

**功能**: 监控对特定文件的写入操作。示例中监控 `abc.js` 文件。

**用途**: 帮助管理员发现是谁在修改特定的配置文件或代码文件。纯粹的日志记录（`action: 'log'`），不影响业务。

### 5.5 `888-block-all.js` -- 全量拦截测试

**功能**: 注册所有检测点，对任何触发的操作一律返回 `block`。

**用途**: 测试 RASP 的拦截功能是否正常工作。

**安全机制**: 文件顶部有 `throw new Error(...)` 防止误加载，使用前需手动删除。

**覆盖的检测点**: sql、ssrf、directory、readFile、webdav、include、writeFile、fileUpload、command、xxe、ognl、deserialization（共12个）。

### 5.6 `999-event-logger.js` -- 事件日志记录器

**功能**: 注册所有检测点，将每个事件记录到 `plugin.log`。

**覆盖的检测点**: directory、webdav、fileUpload、rename、ssrf、command、ognl、xxe、eval、loadLibrary、include、readFile、writeFile、sql、requestEnd（共15个）。

**用途**:
- 调试和审计: 了解应用在运行时执行了哪些敏感操作
- 基线建立: 收集正常业务行为数据
- 所有操作返回 `ignore`，不影响业务

### 5.7 `999-event-logger-normailize.js` -- 事件日志（含 SQL 范式化）

**功能**: 与 `999-event-logger` 基本相同，但对 SQL 查询进行了范式化处理。

**SQL 范式化算法** (`normalize_query`):
1. 使用 `RASP.sql_tokenize()` 将 SQL 分词
2. 将所有字符串常量（单引号/双引号包裹）替换为 `"S"`
3. 重新拼接

**示例**:
```
原始: SELECT * FROM users WHERE name = 'admin' AND pass = '123456'
范式: SELECT * FROM users WHERE name = "S" AND pass = "S"
```

**用途**: SQL 日志去重，同一结构的 SQL 只记录一条，大幅减少日志量。同时避免在日志中泄露敏感数据（如密码、个人信息）。

---

## 六、关键设计模式总结

### 6.1 零规则检测 (Zero-Rule Detection)

OpenRASP 最核心的设计思想。不依赖攻击特征库，而是通过以下方式检测攻击:
1. **用户输入追踪**: 记录所有 HTTP 参数，检查它们是否出现在敏感操作中
2. **代码结构分析**: 对 SQL/命令进行 tokenize，检测用户输入是否改变了代码结构
3. **堆栈分析**: 检查敏感操作的调用链，识别是否来自反射/反序列化等非常规路径

### 6.2 多层防御

每种攻击类型都有 2-6 套算法，形成纵深防御:
- 算法1 通常是核心算法（用户输入匹配）
- 后续算法覆盖不同攻击变种
- 每套算法独立配置 action（block/log/ignore）

### 6.3 白名单机制

- **phpMyAdmin 白名单**: SQL 检测自动跳过 phpMyAdmin 的操作
- **文件类型白名单**: 读取 Office/压缩/图片文件不触发检测
- **OSS 白名单**: SSRF 检测自动放行百度云/阿里云 OSS 地址
- **WebLogic 白名单**: 自动跳过 .war/.ear 文件读取

### 6.4 性能优化

- **懒加载 Token**: 只有在需要时才对 SQL/命令进行 tokenize
- **预过滤正则**: 先用简单正则快速排除不匹配的语句
- **all_log 模式**: 观察模式下不进行深度检测，减少性能开销
- **缓存友好**: Prepared SQL 检测完成后直接返回 `clean`
