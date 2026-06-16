# OpenRASP Java Agent Hook 类详细分析文档

## 目录

1. [Hook 分类总览](#1-hook-分类总览)
2. [Hook 注册机制说明](#2-hook-注册机制说明)
3. [继承关系图](#3-继承关系图)
4. [核心基类详解](#4-核心基类详解)
5. [SQL 注入检测 Hook](#5-sql-注入检测-hook)
6. [命令执行检测 Hook](#6-命令执行检测-hook)
7. [文件操作检测 Hook](#7-文件操作检测-hook)
8. [SSRF 检测 Hook](#8-ssrf-检测-hook)
9. [XXE 检测 Hook](#9-xxe-检测-hook)
10. [反序列化检测 Hook](#10-反序列化检测-hook)
11. [表达式注入检测 Hook](#11-表达式注入检测-hook)
12. [网络与 DNS 检测 Hook](#12-网络与-dns-检测-hook)
13. [JNDI 注入检测 Hook](#13-jndi-注入检测-hook)
14. [文件上传检测 Hook](#14-文件上传检测-hook)
15. [WebDAV 检测 Hook](#15-webdav-检测-hook)
16. [日志注入检测 Hook](#16-日志注入检测-hook)
17. [Web Shell 检测 Hook](#17-web-shell-检测-hook)
18. [服务器框架 Hook](#18-服务器框架-hook)
19. [Dubbo 框架 Hook](#19-dubbo-框架-hook)
20. [SSRF 重定向检测 Hook](#20-ssrf-重定向检测-hook)

---

## 1. Hook 分类总览

OpenRASP Java Agent 的 Hook 机制通过字节码注入（使用 Javassist 库）在关键 Java 方法执行前/后插入检测代码，实现对各类 Web 攻击的实时检测和阻断。共包含 **约 110 个 Hook 文件**，覆盖以下攻击类型：

| 攻击类型 | 检测类型标识 | 涉及 Hook 数量 | 说明 |
|---------|------------|--------------|------|
| SQL 注入 | `sql`, `sqlPrepared`, `sqlSlowQuery`, `hql`, `mongodb` | ~10 | 覆盖 JDBC/Hibernate/MongoDB |
| 命令执行 | `command` | 1 | ProcessBuilder/UNIXProcess |
| 文件操作 | `readFile`, `writeFile`, `deleteFile`, `directory`, `rename`, `link` | ~18 | 覆盖传统IO和NIO |
| SSRF | `ssrf`, `ssrfRedirect` | ~9 | 覆盖多种HTTP客户端 |
| XXE | `xxe` | ~9 | 覆盖DOM/SAX/StAX/Dom4j/JDom |
| 反序列化 | `deserialization` | 1 | ObjectInputStream |
| 表达式注入 | `ognl`, `jndi` | 2 | OGNL/JNDI |
| 文件上传 | `fileUpload`, `fileUploadParam` | ~4 | Commons FileUpload/Spring/Jersey |
| WebDAV | `webdav` | 1 | Tomcat WebDAV Servlet |
| 日志注入 | `log` | 1 | Log4j/Log4j2/Logback |
| 系统加载 | `loadLibrary` | 3 | ClassLoader/NativeLibrary |
| DNS 查询 | `dns` | 1 | InetAddress |
| Socket 连接 | `socket` | 1 | Socket.connect |
| XSS | `xss` | 各服务器实现 | 响应体检测 |
| 服务器请求生命周期 | `request`, `pre_request`, `requestEnd`, `parameter` | 各服务器实现 | 请求全生命周期 |
| Dubbo RPC | `dubboRequest`, `dubbo_preRequest` | 2 | Dubbo RPC 请求 |

---

## 2. Hook 注册机制说明

### 2.1 注册流程

OpenRASP 的 Hook 注册采用 **注解扫描 + 反射加载** 机制：

```
启动流程:
1. Agent 启动时通过 Instrumentation API 注册 ClassFileTransformer
2. 扫描所有带有 @HookAnnotation 注解的类
3. 实例化每个 Hook 类并注册到 ClassMatcher 中
4. 当 JVM 加载类时,Transformer 会检查该类是否匹配某个 Hook 的 isClassMatched()
5. 如果匹配,调用 hookMethod() 进行字节码注入
6. 注入完成后返回修改后的字节码
```

### 2.2 @HookAnnotation 注解

```java
@Target(ElementType.TYPE)      // 用于类级别
@Retention(RetentionPolicy.RUNTIME)  // 运行时保留
@Documented
public @interface HookAnnotation {
}
```

所有需要自动注册的 Hook 类都必须标注此注解。部分 Hook（如 `SocketHook`、`Struts2DispatcherHook`）未标注此注解，可能通过其他方式注册或默认禁用。

### 2.3 核心转换流程

```
AbstractClassHook.transformClass(CtClass)
  -> hookMethod(ctClass)        // 子类实现,插入检测代码
  -> ctClass.toBytecode()       // 输出修改后的字节码
```

### 2.4 BootstrapClassLoader 加载类的特殊处理

当 Hook 的目标类由 BootstrapClassLoader 加载（如 `java.io.*`、`java.net.*`）时，
`getInvokeStaticSrc()` 方法会生成通过反射调用的代码，使用 `ModuleLoader.moduleClassLoader`
来加载检测类，避免 ClassLoader 隔离导致的类找不到问题。

---

## 3. 继承关系图

```
AbstractClassHook (抽象基类)
├── AbstractSqlHook (SQL Hook 基类)
│   ├── SQLStatementHook         (Statement 检测)
│   ├── SQLPreparedStatementHook  (PreparedStatement 检测)
│   ├── SqlConnectionPreparedHook (Connection.prepare 检测)
│   ├── SQLResultSetHook         (ResultSet 检测)
│   └── SQLConnectionHook        (数据库连接异常检测)
│
├── AbstractSSRFHook (SSRF Hook 基类)
│   ├── URLConnectionHook         (JDK HttpURLConnection)
│   ├── HttpClientHook            (Apache HttpClient 4.x)
│   ├── CommonHttpClientHook      (Apache Commons HttpClient 3.x)
│   ├── OkHttpHook                (OkHttp 2.x/3.x)
│   ├── WeblogicUDDIHook          (WebLogic UDDI)
│   └── AbstractRedirectHook      (SSRF 重定向基类)
│       ├── HttpClientRedirectHook
│       └── URLConnectionRedirectHook
│
├── LoadLibraryHook (系统加载基类)
│   ├── ClassLoaderHook           (ClassLoader.loadLibrary0)
│   └── NativeLoaderHook          (NativeLibrary.<init>)
│
├── DisableXxeEntity (XXE 禁用基类)
│   ├── DisableDom4jXxeEntity     (Dom4j)
│   ├── DisableDomXxeEntity       (DOM Parser)
│   ├── DisableSaxXxeEntity       (SAX Parser)
│   ├── DisableStaxXxeEntity      (StAX)
│   └── DisableJdomXxeEntity      (JDom)
│
├── ServerRequestHook (服务器请求基类)
│   ├── ApplicationFilterHook     (Tomcat)
│   ├── JettyServerHandleHook     (Jetty)
│   ├── WeblogicRequestHook       (WebLogic)
│   ├── WebsphereRequestHook      (WebSphere)
│   ├── ResinRequestHook          (Resin)
│   └── ...
│
├── ServerPreRequestHook (预请求基类)
│   ├── CoyoteAdapterHook         (Tomcat)
│   ├── JettyServerHook           (Jetty)
│   └── ...
│
├── ServerParamHook (参数解析基类)
│   ├── CatalinaRequestHook       (Tomcat)
│   ├── WeblogicParseParamHook    (WebLogic)
│   └── ...
│
├── ServerInputHook (请求体读取基类)
│   ├── CatalinaHttpInputHook     (Tomcat)
│   ├── JettyHttpInputHook        (Jetty)
│   └── ...
│
├── ServerOutputCloseHook (响应输出基类)
│   ├── CatalinaOutputBufferHook  (Tomcat)
│   └── ...
│
├── ServerResponseBodyHook (XSS检测基类)
│   ├── CatalinaResponseBodyHook  (Tomcat)
│   └── ...
│
├── ServerRequestEndHook (请求结束基类)
│   ├── CatalinaRequestEndHook    (Tomcat)
│   └── ...
│
├── DNSHook
├── DeserializationHook
├── JNDIHook
├── OgnlHook
├── SocketHook
├── LogHook
├── JspCompilationContextHook
├── JstlImportHook
├── WebDAVCopyResourceHook
├── HQLHook
├── MongoSQLHook
├── MongoConnectionHook
├── SQLDriverManagerHook
├── ProcessBuilderHook
├── XXEHook
├── IBMXmlHook
├── WoodStoxHook
├── FileHook
├── FileDeleteHook
├── FileInputStreamHook
├── FileOutputStreamHook
├── FileRenameHook
├── FileRandomAccessReadHook
├── FileRandomAccessWriteHook
├── NioFilesReadHook
├── NioFilesWriteHook
├── NioFilesDeleteHook
├── NioFilesRenameHook
├── NioFilesListHook
├── FileUploadHook
├── FileUploadItemHook
├── FileUploadSpringframeworkHook
├── JerseyMultipart
├── DubboPreRequestHook
├── DubboRequestHook
└── Struts2DispatcherHook
```

---

## 4. 核心基类详解

### 4.1 AbstractClassHook

**文件**: `hook/AbstractClassHook.java`

**作用**: 所有 Hook 类的抽象基类，提供字节码注入的核心能力。

**核心字段**:
- `couldIgnore`: 是否可以在 `hook.ignore` 配置项中被忽略
- `isLoadedByBootstrapLoader`: 目标类是否被 BootstrapClassLoader 加载
- `isNecessary`: 是否为必需的 Hook 点

**抽象方法**:
- `isClassMatched(String className)`: 判断当前加载的类是否为目标 Hook 类
- `getType()`: 返回检测类型标识
- `hookMethod(CtClass ctClass)`: 实现具体的字节码注入逻辑

**核心方法**:
- `transformClass(CtClass)`: 主入口，调用 hookMethod 后输出字节码
- `insertBefore(CtClass, methodName, desc, src)`: 在方法入口前插入代码
- `insertAfter(CtClass, methodName, desc, src, asFinally)`: 在方法出口后插入代码
- `insertBeforeWithExclude(...)`: 插入代码但排除某些重载方法
- `getInvokeStaticSrc(Class, methodName, paramString, parameterTypes)`: 生成静态方法调用代码
  - 当目标类由 BootstrapClassLoader 加载时，使用反射方式调用
  - 否则直接生成静态方法调用语句
- `getMethod(CtClass, methodName, desc, excludeDesc)`: 获取目标方法实例

---

## 5. SQL 注入检测 Hook

### 5.1 AbstractSqlHook

**文件**: `hook/sql/AbstractSqlHook.java`

**作用**: SQL 相关 Hook 的基类，提供统一的 SQL 语句检测和异常检测能力。

**支持的数据库类型** (SqlType 枚举):
- MYSQL, SQLITE, ORACLE, SQLSERVER, PGSQL, DB2, HSQL

**核心功能**:
1. **SQL 执行异常检测** (`checkSQLErrorCode`): 捕获 `java.sql.SQLException`，提取错误码和错误状态，提交给插件检测
2. **异常添加** (`addCatch`): 使用 Javassist 的 `method.addCatch()` 在方法中添加 try-catch 块
3. **错误码过滤** (`filterErrorCode`): 根据配置中的错误码和错误状态列表进行过滤

### 5.2 SQLStatementHook

**文件**: `hook/sql/SQLStatementHook.java`

**检测类型**: `sql`

**Hook 目标类**:
| 数据库 | 目标类 |
|--------|--------|
| MySQL | `com.mysql.jdbc.StatementImpl`, `com.mysql.cj.jdbc.StatementImpl` |
| SQLite | `org.sqlite.Stmt`, `org.sqlite.jdbc3.JDBC3Statement` |
| Oracle | `oracle.jdbc.driver.OracleStatement` |
| SQL Server | `com.microsoft.sqlserver.jdbc.SQLServerStatement` |
| PostgreSQL | `org.postgresql.jdbc.PgStatement` 及多个版本的 AbstractStatement |
| DB2 | `com.ibm.db2.jcc.am.*` |
| HSqlDB | `org.hsqldb.jdbc.JDBCStatement` |

**Hook 方法**:
- `execute(String)`: 执行 SQL
- `executeUpdate(String)`: 执行更新
- `executeQuery(String)`: 执行查询
- `addBatch(String)`: 添加批处理

**检测算法**:
1. 在每个执行方法入口前插入 `checkSQL()` 调用
2. 传入数据库类型、Statement 对象和 SQL 语句
3. 同时使用 `addCatch()` 添加异常捕获，检测 SQL 执行错误

### 5.3 SQLPreparedStatementHook

**文件**: `hook/sql/SQLPreparedStatementHook.java`

**检测类型**: `sqlPrepared`

**Hook 目标类**: 与 SQLStatementHook 类似，但针对 PreparedStatement 实现类

**检测算法**:
- 由于 PreparedStatement 的 SQL 在创建时已确定，hook 点选择在 `execute`/`executeUpdate`/`executeQuery`/`executeBatch` 方法中
- 通过反射获取 `originalSql` 字段（不同数据库获取方式不同）获取原始 SQL 语句
- 主要通过 `addCatch()` 添加异常检测，而非在方法入口检测 SQL 语句

### 5.4 SqlConnectionPreparedHook

**文件**: `hook/sql/SqlConnectionPreparedHook.java`

**检测类型**: `sqlPrepared`

**Hook 目标类**: 各数据库的 Connection 实现类

**Hook 方法**:
- `prepareStatement(String, ...)`: 创建 PreparedStatement
- `prepareCall(String, ...)`: 创建 CallableStatement

**检测算法**: 在 Connection 创建 Prepared/Callable 语句时就进行 SQL 检测，比 StatementHook 更早捕获。

### 5.5 SQLResultSetHook

**文件**: `hook/sql/SQLResultSetHook.java`

**检测类型**: `sqlSlowQuery`

**Hook 目标类**: 各数据库的 ResultSet 实现类

**Hook 方法**: `next()` - 遍历结果集

**检测算法**:
- 在 `ResultSet.next()` 方法入口前插入检测
- 获取当前行号 `resultSet.getRow()` 作为查询结果行数
- 用于慢查询检测，当返回行数过多时触发告警

### 5.6 SQLConnectionHook

**文件**: `hook/sql/SQLConnectionHook.java`

**检测类型**: `sql`

**Hook 目标类**: MySQL 的 `NonRegisteringDriver`（5.x 和 8.x 版本）

**检测算法**: 捕获 MySQL 驱动 `connect()` 方法抛出的异常，解析 JDBC URL 获取主机名、端口、用户名等信息，检测暴力破解和 Access Denied 异常。

### 5.7 SQLDriverManagerHook

**文件**: `hook/sql/SQLDriverManagerHook.java`

**检测类型**: `sql`（策略检测）

**Hook 目标类**: 各数据库驱动类（MySQL, SQLite, SQL Server, PostgreSQL, Oracle, DB2）

**Hook 方法**: `connect(String url, Properties properties)`

**检测算法**:
1. 入口处调用 `preShieldHook()` 屏蔽其他 hook 点（避免重复检测）
2. 连接成功后检测连接规范（密码强度、连接配置等策略合规性）
3. 出口处调用 `postShieldHook()` 恢复检测
4. 使用 24 小时缓存避免同一 URL 重复告警

### 5.8 HQLHook

**文件**: `hook/sql/HQLHook.java`

**检测类型**: `hql`

**Hook 目标类**: `org.hibernate.internal.SessionImpl`

**Hook 方法**:
- `createQuery(String)`: 创建 HQL 查询
- `createSQLQuery(String)`: 创建原生 SQL 查询

**检测算法**: 在查询创建前拦截 HQL/SQL 语句，提交给 SQL 检测插件。

### 5.9 MongoSQLHook

**文件**: `hook/sql/MongoSQLHook.java`

**检测类型**: `mongodb`

**Hook 目标类**: `com.mongodb.MongoCollectionImpl`

**Hook 方法**: 覆盖 MongoDB 所有 CRUD 操作:
- `find`, `update`, `delete`, `insertOne`, `insertMany`
- `replaceOne`, `findOneAndDelete`, `findOneAndReplace`, `findOneAndUpdate`
- `aggregate`, `count`

**检测算法**:
1. 通过反射将 BSON 查询对象转换为 JSON 字符串
2. 提交 MongoDB 查询语句进行检测

### 5.10 MongoConnectionHook

**文件**: `hook/sql/MongoConnectionHook.java`

**检测类型**: `mongodb`（策略检测）

**Hook 目标类**: `com.mongodb.Mongo`

**Hook 方法**: MongoDB 构造函数（多种重载形式）

**检测算法**: 在 MongoDB 连接建立后，提取用户名、密码、主机列表等信息，检测连接配置是否合规。

---

## 6. 命令执行检测 Hook

### 6.1 ProcessBuilderHook

**文件**: `hook/system/ProcessBuilderHook.java`

**检测类型**: `command`

**Hook 目标类**:
| 操作系统 | JDK 版本 | 目标类 |
|---------|---------|--------|
| Linux/Mac | 传统 JDK | `java.lang.UNIXProcess` |
| Windows | 所有 | `java.lang.ProcessImpl` |
| 所有 | 模块化 JDK (9+) | `java.lang.ProcessImpl` |

**Hook 方法**: 构造函数 `<init>`

**检测算法**:
1. **Linux/Mac 传统 JDK**: 构造函数参数为 `(byte[] command, byte[] args, byte[] envBlock)`，解析以 `\0` 分隔的字节数组提取命令和环境变量
2. **Windows**: 构造函数参数为 `(String[] command, String envBlock)`，直接解析字符串数组
3. **模块化 JDK**: 参数格式与 Linux 类似
4. 将命令列表和环境变量提交给 `COMMAND` 检测类型
5. 同时采集调用栈信息（`StackTrace.getParamStackTraceArray()`）用于攻击溯源

---

## 7. 文件操作检测 Hook

### 7.1 传统 IO 操作

#### FileHook
**文件**: `hook/file/FileHook.java`
**检测类型**: `directory`
**Hook 目标类**: `java.io.File`
**Hook 方法**: `list()` - 列出目录内容
**检测逻辑**: 检测任意目录遍历攻击

#### FileInputStreamHook
**文件**: `hook/file/FileInputStreamHook.java`
**检测类型**: `readFile`
**Hook 目标类**: `java.io.FileInputInputStream`
**Hook 方法**: 构造函数 `FileInputStream(File)`
**检测逻辑**:
- 过滤 `.class` 文件（类加载正常操作）
- 提交文件路径进行任意文件读取检测

#### FileOutputStreamHook
**文件**: `hook/file/FileOutputStreamHook.java`
**检测类型**: `writeFile`
**Hook 目标类**: `java.io.FileOutputStream`
**Hook 方法**: 构造函数 `FileOutputStream(File, boolean)`
**检测逻辑**: 检测任意文件写入攻击，同时采集调用栈

#### FileDeleteHook
**文件**: `hook/file/FileDeleteHook.java`
**检测类型**: `deleteFile`
**Hook 目标类**: `java.io.File`
**Hook 方法**: `delete()`
**检测逻辑**: 检测任意文件删除攻击

#### FileRenameHook
**文件**: `hook/file/FileRenameHook.java`
**检测类型**: `rename`
**Hook 目标类**: `java.io.File`
**Hook 方法**: `renameTo(File)`
**检测逻辑**: 检测任意文件重命名攻击，过滤目录操作

#### FileRandomAccessReadHook
**文件**: `hook/file/FileRandomAccessReadHook.java`
**检测类型**: `readFile`
**Hook 目标类**: `java.io.RandomAccessFile`
**Hook 方法**: 构造函数 `RandomAccessFile(File, String)`
**检测逻辑**: 检测通过 RandomAccessFile 进行的文件读取，过滤 `.jar` 和 `.war` 文件

#### FileRandomAccessWriteHook
**文件**: `hook/file/FileRandomAccessWriteHook.java`
**检测类型**: `writeFile`
**Hook 目标类**: `java.io.RandomAccessFile`
**Hook 方法**: 构造函数 `RandomAccessFile(File, String)`
**检测逻辑**: 仅在 mode 以 "rw" 开头时触发检测，过滤 `.jar` 和 `.war` 文件

### 7.2 NIO 操作

#### NioFilesReadHook
**文件**: `hook/file/NioFilesReadHook.java`
**检测类型**: `readFile`
**Hook 目标类**: `java.nio.file.Files`
**Hook 方法**: `readAllBytes(Path)`, `newInputStream(Path, OpenOption[])`
**检测逻辑**: 将 NIO Path 转换为 File 对象后复用传统 IO 的检测逻辑

#### NioFilesWriteHook
**文件**: `hook/file/NioFilesWriteHook.java`
**检测类型**: `writeFile`
**Hook 目标类**: `java.nio.file.Files`
**Hook 方法**: `createFile(Path, FileAttribute[])`, `newOutputStream(Path, OpenOption[])`

#### NioFilesDeleteHook
**文件**: `hook/file/NioFilesDeleteHook.java`
**检测类型**: `deleteFile`
**Hook 目标类**: `java.nio.file.Files`
**Hook 方法**: `delete(Path)`, `deleteIfExists(Path)`

#### NioFilesRenameHook
**文件**: `hook/file/NioFilesRenameHook.java`
**检测类型**: `rename`, `link`
**Hook 目标类**: `java.nio.file.Files`
**Hook 方法**: `copy(Path, Path, CopyOption[])`, `move(Path, Path, CopyOption[])`, `createLink(Path, Path)`
**检测逻辑**: copy/move 使用 `RENAME` 检测类型，硬链接使用 `LINK` 检测类型

#### NioFilesListHook
**文件**: `hook/file/NioFilesListHook.java`
**检测类型**: `directory`
**Hook 目标类**: `java.nio.file.Files`
**Hook 方法**: `newDirectoryStream(Path)`

---

## 8. SSRF 检测 Hook

### 8.1 AbstractSSRFHook

**文件**: `hook/ssrf/AbstractSSRFHook.java`

**检测类型**: `ssrf`

**核心功能**:
- `checkHttpUrl(url, hostname, port, function)`: SSRF 检测统一入口
- `getIpList(hostname)`: 通过 DNS 解析获取 IPv4 地址列表
- `getSsrfParam(...)`: 构建检测参数，包含 URL、hostname、port、function、ip 列表

### 8.2 URLConnectionHook

**文件**: `hook/ssrf/URLConnectionHook.java`

**Hook 目标类**: `sun.net.www.protocol.http.HttpURLConnection`, `weblogic.net.http.HttpURLConnection`

**Hook 方法**: `getInputStream()`

**检测算法**:
1. 使用 ThreadLocal `isChecking` 防止重复检测
2. 在 `getInputStream()` 入口提取 URL 信息
3. 在方法出口检测 SSRF 重定向
4. 通过 `URLConnectionRedirectHook` 缓存重定向后的 URL，进行二次检测

### 8.3 HttpClientHook

**文件**: `hook/ssrf/HttpClientHook.java`

**Hook 目标类**:
- `org.apache.http.impl.client.CloseableHttpClient`
- `org.apache.http.impl.client.AutoRetryHttpClient`
- `org.apache.http.impl.client.DecompressingHttpClient`
- `org.apache.http.impl.client.AbstractHttpClient` (4.0 版本兼容)

**Hook 方法**: `execute()` 方法的各种重载

**检测算法**:
1. 区分 `HttpUriRequest` 和 `HttpHost` 两种请求类型
2. 通过反射获取 URI 和 Hostname
3. 在方法出口检测重定向

### 8.4 CommonHttpClientHook

**文件**: `hook/ssrf/CommonHttpClientHook.java`

**Hook 目标类**: `org.apache.commons.httpclient.URI` (Apache Commons HttpClient 3.x)

**Hook 方法**: `parseUriReference(String, boolean)`

**检测算法**: 在 URI 解析完成后，通过反射获取 host 和 port 信息。

### 8.5 OkHttpHook

**文件**: `hook/ssrf/OkHttpHook.java`

**Hook 目标类**:
- `com.squareup.okhttp.Call$ApplicationInterceptorChain` (OkHttp 2.x)
- `okhttp3.RealCall$ApplicationInterceptorChain` (OkHttp 3.x)
- `okhttp3.internal.http.RealInterceptorChain` (OkHttp 3.x 新版)

**Hook 方法**: `proceed(Request)`

### 8.6 WeblogicUDDIHook

**文件**: `hook/ssrf/WeblogicUDDIHook.java`

**Hook 目标类**: `weblogic.uddi.client.service.UDDIService`

**Hook 方法**: `setURL(String)`

**检测逻辑**: 检测通过 WebLogic UDDI 服务发起的 SSRF 攻击。

---

## 9. XXE 检测 Hook

### 9.1 XXEHook

**文件**: `hook/xxe/XXEHook.java`

**检测类型**: `xxe`

**Hook 目标类**:
- `com.sun.org.apache.xerces.internal.impl.XMLEntityManager` (JDK 内置)
- `org.apache.xerces.impl.XMLEntityManager` (独立 Xerces)
- `org.apache.xerces.util.XMLEntityDescriptionImpl`

**Hook 方法**:
- `expandSystemId(String, String, boolean)`: 展开系统 ID
- `setDescription(String, String, String, String, String, String)`: 设置实体描述

**检测算法**:
1. 使用 ThreadLocal `HashSet` 记录当前线程已检测的 expandedSystemIds，避免重复检测
2. 在方法入口提取 expandedSystemId 参数
3. 提交 XXE 检测

### 9.2 DisableXxeEntity 体系

**基类**: `hook/xxe/DisableXxeEntity.java`

**作用**: 提供配置化的 XXE 防护，可在检测到 XXE 时直接禁用外部实体解析。

**配置项**:
- `xxe_disable_entity.action`: `block`（阻断）或 `ignore`（仅告警）
- `xxe_disable_entity.clazz.java_dom4j`: 是否启用 Dom4j 防护
- `xxe_disable_entity.clazz.java_dom`: 是否启用 DOM 防护
- `xxe_disable_entity.clazz.java_sax`: 是否启用 SAX 防护
- `xxe_disable_entity.clazz.java_stax`: 是否启用 StAX 防护
- `xxe_disable_entity.clazz.java_jdom`: 是否启用 JDom 防护

**子类实现**:

| 子类 | Hook 目标类 | Hook 方法 | 禁用方式 |
|------|------------|----------|---------|
| DisableDom4jXxeEntity | `org.dom4j.io.SAXReader` | `read()` | `setFeature(disallow-doctype-decl, true)` |
| DisableDomXxeEntity | `com.sun.org.apache.xerces.internal.parsers.DOMParser` | `parse()` | `setFeature(disallow-doctype-decl, true)` |
| DisableSaxXxeEntity | `...SAXParserImpl$JAXPSAXParser` | `parse()` | `setFeature(disallow-doctype-decl, true)` |
| DisableStaxXxeEntity | `com.sun.xml.internal.stream.XMLInputFactoryImpl` | `createXMLStreamReader/createXMLEventReader` | `setProperty(SUPPORT_DTD, false)` |
| DisableJdomXxeEntity | `org.jdom.input.SAXBuilder` / `org.jdom2.input.SAXBuilder` | `build()` | `setFeature(disallow-doctype-decl, true)` |

### 9.3 IBMXmlHook

**文件**: `hook/xxe/IBMXmlHook.java`

**Hook 目标类**: `com.ibm.xml.xlxp2.api.util.SimpleParsedEntityFactory` (WebSphere 内置)

**Hook 方法**: `expandSystemID(String, String)`

**检测逻辑**: 委托给 `XXEHook.checkXXE()` 处理。

### 9.4 WoodStoxHook

**文件**: `hook/xxe/WoodStoxHook.java`

**Hook 目标类**: `com.ctc.wstx.sr.StreamScanner` (WoodStox StAX 实现)

**Hook 方法**: `expandEntity(EntityDecl, boolean)`

**检测逻辑**: 判断是否为外部实体（`isExternal()`），如果是则提取 systemId 进行 XXE 检测。

---

## 10. 反序列化检测 Hook

### 10.1 DeserializationHook

**文件**: `hook/DeserializationHook.java`

**检测类型**: `deserialization`

**Hook 目标类**: `java.io.ObjectInputStream`

**Hook 方法**: `resolveClass(ObjectStreamClass)`

**检测算法**:
1. 在反序列化解析类之前，提取 `ObjectStreamClass.getName()` 获取类名
2. 将类名提交给反序列化检测插件
3. 插件根据黑名单/白名单判断是否为危险类（如 Apache Commons Collections 等已知利用链）

---

## 11. 表达式注入检测 Hook

### 11.1 OgnlHook

**文件**: `hook/OgnlHook.java`

**检测类型**: `ognl`

**Hook 目标类**: `ognl.OgnlParser`

**Hook 方法**: `topLevelExpression()` (方法出口)

**检测算法**:
1. 在 OGNL 表达式解析完成后，获取返回的表达式对象
2. 将对象转为字符串，判断长度是否超过 `ognlMinLength` 配置值
3. 超过阈值则提交给 OGNL 检测插件（防止 Struts2 系列漏洞）

### 11.2 JNDIHook

**文件**: `hook/JNDIHook.java`

**检测类型**: `jndi`

**Hook 目标类**: `com.sun.jndi.toolkit.url.GenericURLContext`

**Hook 方法**: `lookup(String)`

**检测算法**:
1. 拦截 JNDI lookup 调用
2. 提取 JNDI 连接地址（如 `ldap://`, `rmi://` 等）
3. 提交 JNDI 注入检测（防止 Log4Shell 等 JNDI 注入漏洞）

---

## 12. 网络与 DNS 检测 Hook

### 12.1 DNSHook

**文件**: `hook/DNSHook.java`

**检测类型**: `dns`

**Hook 目标类**: `java.net.InetAddress`

**Hook 方法**: `getAllByName(String)`

**检测逻辑**: 拦截 DNS 查询，提取域名参数进行检测（检测 DNS Rebinding 等攻击）。

### 12.2 SocketHook

**文件**: `hook/SocketHook.java`

**检测类型**: `socket` (实际使用 SSRF 检测)

**Hook 目标类**: `java.net.Socket`

**Hook 方法**: `connect(SocketAddress, int)`

**检测逻辑**:
1. 判断 SocketAddress 是否为 InetSocketAddress
2. 提取 hostname
3. 提交给 SSRF 检测类型（复用 SSRF 检测规则）

---

## 13. JNDI 注入检测 Hook

已在第 11.2 节 `JNDIHook` 中说明。

---

## 14. 文件上传检测 Hook

### 14.1 FileUploadHook

**文件**: `hook/file/FileUploadHook.java`

**检测类型**: `fileUploadParam`

**Hook 目标类**: `org.apache.commons.fileupload.FileUploadBase`

**Hook 方法**: `parseRequest()` (方法出口)

**检测算法**: 在文件上传解析完成后，缓存表单项和文件参数到 ThreadLocal 中，供后续检测使用。

### 14.2 FileUploadItemHook

**文件**: `hook/file/FileUploadItemHook.java`

**检测类型**: `fileUpload`

**Hook 目标类**: `org.apache.commons.fileupload.disk.DiskFileItem`

**Hook 方法**: `get()`, `write(File)`, `getInputStream()`

**检测算法**:
1. 在 `get()` 方法出口获取文件内容（前 4KB），检测 WebShell 特征
2. 使用 ThreadLocal `enableFileUploadHook` 防止 `write()` 和 `getInputStream()` 内部调用 `get()` 时重复检测
3. 非表单字段（`isFormField=false`）才进行检测

### 14.3 FileUploadSpringframeworkHook

**文件**: `hook/file/FileUploadSpringframeworkHook.java`

**检测类型**: `fileUpload`

**Hook 目标类**: `org.springframework.web.multipart.support.StandardMultipartHttpServletRequest$StandardMultipartFile`

**Hook 方法**: `transferTo(File)`

**检测逻辑**: 在 Spring Boot 文件上传保存前，检测文件名。

### 14.4 JerseyMultipart

**文件**: `hook/file/JerseyMultipart.java`

**检测类型**: `fileUpload`

**Hook 目标类**: `org.glassfish.jersey.media.multipart.FormDataMultiPart`

**Hook 方法**: `getFields()` (方法出口)

**检测算法**: 遍历所有上传字段，获取文件名和文件内容（前 4KB）进行 WebShell 检测。

---

## 15. WebDAV 检测 Hook

### 15.1 WebDAVCopyResourceHook

**文件**: `hook/WebDAVCopyResourceHook.java`

**检测类型**: `webdav`

**Hook 目标类**: `org.apache.catalina.servlets.WebdavServlet`

**Hook 方法**: `copyResource(DirContext, Hashtable, String, String)`

**检测算法**:
1. 通过反射获取 ServletContext
2. 获取 Web 应用的真实路径（realPath）
3. 拼接源路径和目标路径的完整路径
4. 提交 WebDAV COPY/MOVE 操作检测

---

## 16. 日志注入检测 Hook

### 16.1 LogHook

**文件**: `hook/LogHook.java`

**检测类型**: `log`

**Hook 目标类**:
| 日志框架 | 目标类 |
|---------|--------|
| Log4j 1.x | `org.apache.log4j.Category` |
| Log4j 2.x | `org.apache.logging.log4j.spi.AbstractLogger` |
| Logback | `ch.qos.logback.classic.Logger` |

**Hook 方法**:
- Log4j: `forcedLog()`
- Log4j2: `logMessageSafely()`
- Logback: `buildLoggingEventAndAppend()`

**检测算法**:
1. 提取日志消息参数（不同框架参数位置不同）
2. 对 Log4j2 通过反射调用 `getFormattedMessage()` 获取格式化后的消息
3. 提交日志内容检测（防止日志注入攻击，如 CRLF 注入、敏感信息泄露）

---

## 17. Web Shell 检测 Hook

### 17.1 JspCompilationContextHook

**文件**: `hook/JspCompilationContextHook.java`

**检测类型**: `writeFile`

**Hook 目标类**: `org.apache.jasper.JspCompilationContext`

**Hook 方法**: `compile()`

**检测算法**: 在 JSP 编译前后调用 `preShieldHook()`/`postShieldHook()`，用于在 JSP 编译期间临时屏蔽其他检测点，防止误报。

---

## 18. 服务器框架 Hook

OpenRASP 为不同 Web 服务器实现了完整的请求生命周期 Hook。每个服务器通常包含以下 Hook 组件：

### 18.1 通用基类

| 基类 | 检测类型 | 作用 |
|------|---------|------|
| `ServerPreRequestHook` | `pre_request` | 请求预处理，用于清理上一个请求的缓存 |
| `ServerRequestHook` | `request` | 请求入口，初始化请求上下文 |
| `ServerParamHook` | `parameter` | 参数解析完成后触发 |
| `ServerInputHook` | `body` | 请求体读取（用于获取 POST body） |
| `ServerOutputCloseHook` | `http_output` | 响应输出关闭时，向 HTML 页面注入自定义脚本 |
| `ServerResponseBodyHook` | `xss` | XSS 和敏感信息检测 |
| `ServerRequestEndHook` | `requestEnd` | 请求结束时触发 |

### 18.2 Tomcat (Catalina) Hook

| Hook 类 | 目标类 | 说明 |
|---------|--------|------|
| `CoyoteAdapterHook` | `o.a.c.connector.CoyoteAdapter` | 请求入口（service 方法） |
| `ApplicationFilterHook` | `o.a.c.core.ApplicationFilterChain` | Filter 链入口（doFilter） |
| `CatalinaRequestHook` | `o.a.c.connector.Request` | 参数解析（parseParameters） |
| `CatalinaHttpInputHook` | `o.a.c.connector.InputBuffer` | 请求体读取 |
| `CatalinaOutputBufferHook` | `o.a.c.connector.OutputBuffer` | 响应输出关闭 |
| `CatalinaResponseBodyHook` | `o.a.c.connector.Response` | 响应体 XSS 检测 |
| `CatalinaRequestEndHook` | `o.a.c.core.ApplicationFilterChain` | 请求结束 |

### 18.3 Jetty Hook

| Hook 类 | 目标类 |
|---------|--------|
| `JettyServerHook` | `org.eclipse.jetty.server.Server` |
| `JettyServerHandleHook` | `org.eclipse.jetty.server.Server` |
| `JettyRequestHook` | `org.eclipse.jetty.server.Request` |
| `JettyHttpInputHook` | `org.eclipse.jetty.server.HttpInput` |
| `JettyHttpOutputHook` | `org.eclipse.jetty.server.HttpOutput` |
| `JettyBodyResponseHook` | `org.eclipse.jetty.server.Response` |
| `JettyRequestEndHook` | `org.eclipse.jetty.server.Server` |

### 18.4 WebLogic Hook

| Hook 类 | 目标类 |
|---------|--------|
| `WeblogicPreRequestHook` | `weblogic.servlet.internal.ServletStubImpl` |
| `WeblogicRequestHook` | `weblogic.servlet.internal.WebAppServletContext` |
| `WeblogicParseParamHook` | `weblogic.servlet.internal.ServletRequestImpl` |
| `WeblogicHttpInputHook` | `weblogic.servlet.internal.ServletInputStreamImpl` |
| `WeblogicHttpOutputHook` | `weblogic.servlet.internal.ServletOutputStreamImpl` |
| `WeblogicResponseBodyHook` | `weblogic.servlet.internal.ServletResponseImpl` |
| `WeblogicRequestEndHook` | `weblogic.servlet.internal.WebAppServletContext` |

### 18.5 WebSphere Hook

| Hook 类 | 目标类 |
|---------|--------|
| `WebspherePreRequestHook` | `com.ibm.ws.webcontainer.webapp.WebApp` |
| `WebsphereRequestHook` | `com.ibm.ws.webcontainer.webapp.WebApp` |
| `WebsphereParseParamHook` | `com.ibm.ws.webcontainer.srt.SRTServletRequest` |
| `WebsphereHttpInputHook` | `com.ibm.ws.webcontainer.srt.SRTInputStream` |
| `WebsphereHttpOutputHook` | `com.ibm.ws.webcontainer.srt.SRTServletResponse` |
| `WebsphereResponseBodyHook` | `com.ibm.ws.webcontainer.srt.SRTServletResponse` |
| `WebsphereRequestEndHook` | `com.ibm.ws.webcontainer.webapp.WebApp` |

### 18.6 Resin Hook

| Hook 类 | 目标类 |
|---------|--------|
| `ResinPreRequestHook` | `com.caucho.server.dispatch.ServletInvocation` |
| `ResinRequestHook` | `com.caucho.server.connection.HttpServletRequestImpl` |
| `ResinParseParamHook` | `com.caucho.server.connection.HttpServletRequestImpl` |
| `ResinHttpInputHook` | `com.caucho.server.http.HttpRequest` |
| `ResinOutputCloseHook` | `com.caucho.server.http.ResponseWriter` |
| `ResinResponseBodyHook` | `com.caucho.server.http.ResponseWriter` |
| `ResinRequestEndHook` | `com.caucho.server.dispatch.ServletInvocation` |

### 18.7 Undertow (WildFly) Hook

| Hook 类 | 目标类 |
|---------|--------|
| `UndertowPreRequestHook` | `io.undertow.servlet.handlers.ServletInitialHandler` |
| `UndertowRequestHook` | `io.undertow.servlet.handlers.ServletInitialHandler` |
| `UndertowParamHook` | `io.undertow.servlet.spec.HttpServletRequestImpl` |
| `UndertowInputHook` | `io.undertow.servlet.spec.ServletInputStreamImpl` |
| `UndertowOutputHook` | `io.undertow.servlet.spec.ServletOutputStreamImpl` |
| `UndertowResponseBodyHook` | `io.undertow.servlet.spec.HttpServletResponseImpl` |
| `UndertowRequestEndHook` | `io.undertow.servlet.handlers.ServletInitialHandler` |

### 18.8 BES (BES Application Server) Hook

| Hook 类 | 目标类 |
|---------|--------|
| `BESPreRequestHook` | BES 预请求处理 |
| `BESRequestHook` | BES 请求处理 |
| `BESInputBufferHook` | BES 输入缓冲 |
| `BESHttpResponseHook` | BES HTTP 响应 |
| `BESResponseBodyHook` | BES 响应体 |
| `BESwebFilterHook` | BES Filter 链 |
| `BESRequestEndHook` | BES 请求结束 |

### 18.9 Tongweb / Tongweb7 Hook

分别对应 TongWeb 6.x 和 7.x 版本，实现与 Tomcat 类似的完整请求生命周期 Hook。

### 18.10 PasWeb Hook

对应 PasWeb 应用服务器的完整请求生命周期 Hook。

### 18.11 Spring Boot 特殊处理

`SpringFormContentHook`: 处理 Spring 表单内容解析，确保在 Spring MVC 环境下参数能正确缓存。

---

## 19. Dubbo 框架 Hook

### 19.1 DubboPreRequestHook

**文件**: `hook/dubbo/DubboPreRequestHook.java`

**检测类型**: `dubbo_preRequest`

**Hook 目标类**:
- `com.alibaba.dubbo.rpc.filter.GenericFilter` (Dubbo 2.x)
- `org.apache.dubbo.rpc.filter.GenericFilter` (Dubbo 3.x)

**Hook 方法**: `invoke()` (方法入口)

**作用**: 清理上一个 RPC 请求的缓存数据。

### 19.2 DubboRequestHook

**文件**: `hook/dubbo/DubboRequestHook.java`

**检测类型**: `dubboRequest`

**Hook 目标类**:
- `com.alibaba.dubbo.rpc.filter.ContextFilter` (Dubbo 2.x)
- `org.apache.dubbo.rpc.filter.ContextFilter` (Dubbo 3.x)

**Hook 方法**: `invoke()` (方法入口和出口)

**检测算法**:
1. 入口处提取 RPC 调用参数（基本类型和字符串类型）
2. 将参数缓存到请求上下文中
3. 出口处触发请求结束检测

---

## 20. SSRF 重定向检测 Hook

### 20.1 AbstractRedirectHook

**文件**: `hook/ssrf/redirect/AbstractRedirectHook.java`

**检测类型**: `ssrfRedirect`

**作用**: 检测 SSRF 攻击中的重定向绕过。攻击者可能通过 302 重定向将请求从合法 URL 跳转到内网地址。

**检测参数**:
- `url2`: 重定向后的 URL
- `hostname2`: 重定向后的主机名
- `port2`: 重定向后的端口
- `ip2`: 重定向后的 IP 列表
- `http_status`: HTTP 状态码
- `http_message`: HTTP 状态消息

### 20.2 HttpClientRedirectHook

**文件**: `hook/ssrf/redirect/HttpClientRedirectHook.java`

**Hook 目标类**:
- `org.apache.http.impl.client.DefaultRedirectStrategy`
- `org.apache.http.impl.client.DefaultRedirectHandler`

**Hook 方法**: `getLocationURI()` (方法出口)

**检测算法**: 在重定向 URI 确定后缓存到 ThreadLocal，供 `HttpClientHook.exitCheck()` 使用。

### 20.3 URLConnectionRedirectHook

**文件**: `hook/ssrf/redirect/URLConnectionRedirectHook.java`

**Hook 目标类**:
- `sun.net.www.protocol.http.HttpURLConnection`
- `weblogic.net.http.HttpURLConnection`

**Hook 方法**: `followRedirect()` (方法出口)

**检测算法**: 在重定向成功后缓存重定向后的 URL，供 `URLConnectionHook.onExit()` 使用。

---

## 附录: 检测类型与 CheckParameter.Type 对应关系

| 检测类型 | CheckParameter.Type | 用途 |
|---------|-------------------|------|
| sql | `SQL` | SQL 语句检测 |
| sqlPrepared | `SQL` | Prepared SQL 检测 |
| sqlSlowQuery | `SQL_SLOW_QUERY` | 慢查询检测 |
| sqlException | `SQL_EXCEPTION` | SQL 异常检测 |
| hql | `SQL` | Hibernate HQL 检测 |
| mongodb | `MONGO` | MongoDB 操作检测 |
| command | `COMMAND` | 命令执行检测 |
| readFile | `READFILE` | 文件读取检测 |
| writeFile | `WRITEFILE` | 文件写入检测 |
| deleteFile | `DELETEFILE` | 文件删除检测 |
| directory | `DIRECTORY` | 目录遍历检测 |
| rename | `RENAME` | 文件重命名检测 |
| link | `LINK` | 文件链接检测 |
| ssrf | `SSRF` | SSRF 检测 |
| ssrfRedirect | `SSRF_REDIRECT` | SSRF 重定向检测 |
| xxe | `XXE` | XXE 检测 |
| deserialization | `DESERIALIZATION` | 反序列化检测 |
| ognl | `OGNL` | OGNL 表达式注入检测 |
| jndi | `JNDI` | JNDI 注入检测 |
| dns | `DNS` | DNS 查询检测 |
| socket | `SSRF` | Socket 连接检测（复用 SSRF） |
| log | `POLICY_LOG` | 日志注入检测 |
| fileUpload | `FILEUPLOAD` | 文件上传检测 |
| fileUploadParam | - | 文件上传参数缓存 |
| webdav | `WEBDAV` | WebDAV 操作检测 |
| loadLibrary | `LOADLIBRARY` | 系统库加载检测 |
| writeFile (JSP) | `WRITEFILE` | JSP 编译检测 |
| include | `INCLUDE` | 文件包含检测 |
| request | - | 请求上下文初始化 |
| pre_request | - | 请求预处理 |
| requestEnd | `REQUESTEND` | 请求结束检测 |
| xss | `XSS_USERINPUT` | XSS 检测 |
| response | `RESPONSE` | 敏感信息检测 |
| http_output | - | 响应脚本注入 |
| parameter | - | 参数解析记录 |
| body | - | 请求体缓存 |
| dubboRequest | - | Dubbo RPC 请求 |
| dubbo_preRequest | - | Dubbo RPC 预处理 |
