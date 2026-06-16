# OpenRASP Vue 前端管理界面 -- 代码分析文档

> 基于 Vue 2 + Vuex + Vue Router + Bootstrap-Vue 构建的 RASP (实时应用自我保护) 安全管理后台。
> 分析范围: `/Users/cuizhy/IdeaProjects/openrasp/rasp-vue/src/`

---

## 一、前端架构总览

### 1.1 技术栈

| 技术 | 用途 |
|------|------|
| Vue 2 | 核心框架 |
| Vue Router | 单页路由 |
| Vuex | 全局状态管理 |
| Axios | HTTP 请求 |
| Bootstrap-Vue | UI 组件库 |
| jQuery + Bootstrap | 模态框、下拉菜单等交互 |
| vue-c3 / C3.js | 图表绘制 (攻击趋势、饼图等) |
| moment.js | 日期格式化 |
| daterangepicker | 日期范围选择 |
| js-cookie | Cookie 读写 (用于登录态判断) |
| vue-clipboard2 | 剪贴板复制 |
| bootbox | 弹窗提示 |
| lodash.defaultsdeep | 深度合并配置对象 |

### 1.2 项目结构

```
src/
  main.js                    -- 应用入口，注册插件、挂载根实例
  App.vue                    -- 根组件，仅包含 <RouterView />
  router/
    index.js                 -- 路由配置，含鉴权守卫
  store/
    index.js                 -- Vuex 状态管理 (应用列表/当前应用)
  util/
    index.js                 -- 工具函数、常量定义、Axios 实例封装
    version.js               -- 前端版本信息
  mixins/
    index.js                 -- 全局混入 (request 实例、moment、VueLoading)
  views/
    layout/index.vue         -- 主布局 (Navigation + RouterView + Footer)
  components/
    Login.vue                -- 登录页
    Index.vue                -- 404 占位页
    Navigation.vue           -- 顶部导航栏 (应用切换、菜单、警告提示)
    Footer.vue               -- 页脚 (版本信息)
    FileUpload.vue           -- 文件上传组件
    DatePicker.vue           -- 日期范围选择器
    EventTypePicker.vue      -- 攻击类型多选筛选器
    checkbox.vue             -- 简单开关复选框
    pages/
      dashboard.vue          -- 安全总览 (图表仪表盘)
      events.vue             -- 攻击事件列表
      vulns.vue              -- 漏洞列表 (按URL聚合)
      plugins.vue            -- 插件管理
      hosts.vue              -- 主机(Agent)管理
      baseline.vue           -- 安全基线检查
      crash.vue              -- 崩溃信息
      exceptions.vue         -- 异常日志
      audit.vue              -- 操作审计
      dependency.vue         -- 类库信息
      iast.vue               -- IAST 扫描任务
      settings.vue           -- 系统设置 (Tab 容器)
      attack_params.vue      -- 攻击参数详情展示 (被弹窗引用)
      baseline_params.vue    -- 基线参数详情展示 (被弹窗引用)
      fix_solutions.vue      -- 修复建议展示 (被弹窗引用)
      settings/
        general.vue          -- 通用设置
        alarm.vue            -- 报警设置 (邮件/钉钉/HTTP/Kafka/Syslog)
        whitelist.vue        -- 黑白名单设置
        algorithm.vue        -- 防护/扫描算法设置
        hardening.vue        -- 应用加固 (安全Header注入)
        auth.vue             -- 登录认证 (密码修改/Token管理)
        apps.vue             -- 应用管理 (增删改)
        panel.vue            -- 后台设置 (面板URL/清空日志)
      charts/
        event_trend.vue      -- 攻击趋势面积图
        top_attack_ua.vue    -- TOP10 攻击UA 环形图
        top_attack_type.vue  -- TOP10 攻击类型 饼图
    modals/
      eventDetailModal.vue   -- 攻击事件详情弹窗
      hostDetailModal.vue    -- 主机详情弹窗
      addHostModal.vue       -- 添加主机弹窗 (安装指引)
      appEditModal.vue       -- 添加/编辑应用弹窗
      algorithmConfig.vue    -- 算法高级配置弹窗
      baselineDetailModal.vue-- 基线详情弹窗
      crashDetailModal.vue   -- 崩溃详情弹窗
      exceptionDetailModal.vue -- 异常详情弹窗
      dependencyDetailModal.vue-- 类库详情弹窗
      iastConfigModal.vue    -- IAST 扫描配置弹窗
```

### 1.3 应用启动流程

```
main.js
  1. 注册全局插件: VueClipboard, BootstrapVue
  2. 导入全局 CSS: bootstrap, dashboard.css, daterangepicker.css, custom.css
  3. 导入 jQuery, bootbox (全局暴露)
  4. 导入全局 mixins (注入 request, moment, VueLoading 到所有组件)
  5. 将 axios 挂载到 Vue.prototype.$http
  6. 创建 Vue 实例，注入 router + store，渲染 App.vue
```

---

## 二、路由和页面结构

### 2.1 路由配置 (`router/index.js`)

```
/login                    -> Login.vue (登录页)
/                         -> Layout.vue (主布局，带鉴权守卫)
  /dashboard/:app_id      -> dashboard.vue (安全总览)
  /vulns/:app_id          -> vulns.vue (漏洞列表)
  /events/:app_id         -> events.vue (攻击事件)
  /baseline/:app_id       -> baseline.vue (安全基线)
  /hosts/:app_id          -> hosts.vue (主机管理)
  /iast/:app_id           -> iast.vue (扫描任务)
  /plugins/:app_id        -> plugins.vue (插件管理)
  /dependency/:app_id     -> dependency.vue (类库信息)
  /settings/:setting_tab/:app_id -> settings.vue (系统设置)
  /audit/:app_id          -> audit.vue (操作审计)
  /exceptions/:app_id     -> exceptions.vue (异常日志)
  /crash/:app_id          -> crash.vue (崩溃信息)
  *                       -> redirect to dashboard
```

### 2.2 路由鉴权机制

根路由 `/` 配置了 `beforeEnter` 导航守卫:

```javascript
// 检查 Cookie 中的 RASP_AUTH_ID
// 未登录 -> 跳转 /login (携带 redirect 回调地址)
// 已登录 -> dispatch('loadAppList') 加载应用列表后放行
```

- 生产环境下通过 `RASP_AUTH_ID` Cookie 判断登录态
- 开发环境下跳过鉴权检查
- `loadAppList` action 会从后端获取应用列表并设置当前应用

### 2.3 页面与 URL 参数关系

所有业务页面都以 `/:app_id` 为参数，标识当前操作的应用。切换应用时，Navigation 组件通过 `$router.push` 更新 URL 中的 `app_id`，各页面通过 `watch current_app` 监听变化并重新加载数据。

---

## 三、组件树说明

### 3.1 根组件层次

```
App.vue
  <RouterView>
    |
    +-- Login.vue (路由: /login)
    |
    +-- Layout.vue (路由: /)
        |-- Navigation.vue (顶部导航 + 应用选择器 + 警告横幅)
        |   |-- AddHostModal.vue (添加主机弹窗)
        |
        |-- <RouterView> (子路由页面)
        |   |-- dashboard.vue
        |   |   |-- EventTrend.vue (攻击趋势图)
        |   |   |-- TopAttackUa.vue (TOP UA 图)
        |   |   |-- TopAttackType.vue (TOP 类型图)
        |   |
        |   |-- events.vue
        |   |   |-- DatePicker.vue
        |   |   |-- EventDetailModal.vue
        |   |       |-- attack_params.vue
        |   |       |-- fix_solutions.vue
        |   |
        |   |-- vulns.vue
        |   |   |-- DatePicker.vue
        |   |   |-- EventDetailModal.vue (复用)
        |   |
        |   |-- baseline.vue
        |   |   |-- DatePicker.vue
        |   |   |-- baselineDetailModal.vue
        |   |       |-- baseline_params.vue
        |   |
        |   |-- hosts.vue
        |   |   |-- HostDetailModal.vue
        |   |
        |   |-- plugins.vue
        |   |   |-- FileUpload.vue
        |   |
        |   |-- crash.vue
        |   |   |-- DatePicker.vue
        |   |   |-- CrashDetailModal.vue
        |   |
        |   |-- exceptions.vue
        |   |   |-- DatePicker.vue
        |   |   |-- ExceptionDetailModal.vue
        |   |
        |   |-- audit.vue
        |   |   |-- DatePicker.vue
        |   |
        |   |-- dependency.vue
        |   |   |-- DependencyDetailModal.vue
        |   |
        |   |-- iast.vue
        |   |   |-- IastConfigModal.vue
        |   |
        |   |-- settings.vue (Tab 容器)
        |       |-- GeneralSettings.vue
        |       |-- AlarmSettings.vue
        |       |-- WhitelistSettings.vue
        |       |-- AlgorithmSettings.vue
        |       |   |-- AlgorithmConfigModal.vue
        |       |-- HardeningSettings.vue
        |       |-- AuthSettings.vue
        |       |-- AppSettings.vue
        |       |   |-- AppEditModal.vue
        |       |-- PanelSettings.vue
        |
        |-- Footer.vue (页脚版本信息)
```

### 3.2 全局混入 (`mixins/index.js`)

通过 `Vue.mixin()` 注入到**所有组件**:

- **`request`**: Axios 实例 (data 属性)，所有组件通过 `this.request` 发起 API 调用
- **`moment()`**: 日期格式化方法
- **`VueLoading`**: 加载动画组件 (全局注册)
- **`capitalize` filter**: 首字母大写过滤器
- **mounted 钩子**: 阻止下拉菜单点击关闭 (`.keep-open-on-click`)

---

## 四、核心文件详细分析

### 4.1 `main.js` -- 应用入口

```javascript
// 功能: 初始化 Vue 应用，注册所有全局插件和样式
// 1. 注册 vue-clipboard2 (剪贴板操作)
// 2. 注册 bootstrap-vue (UI 组件)
// 3. 导入 Bootstrap CSS 和自定义样式
// 4. 全局暴露 jQuery 和 bootbox
// 5. 导入全局 mixins 和 Vuex store
// 6. 将 axios 挂载到 Vue.prototype.$http (备用)
// 7. 创建根实例，挂载到 #app 元素
```

### 4.2 `util/index.js` -- 工具与常量模块

这是整个前端最重要的配置文件，包含:

**常量定义:**
- `rasp_version`: RASP 版本号 ('1.3.7')
- `audit_types`: 审计操作类型映射 (1002-1015，共14种操作)
- `browser_headers`: 浏览器安全头配置 (X-Frame-Options, X-Content-Type-Options 等)
- `baseline_types`: 安全基线检查类型 (3001-3009, 4001-4004)
- `attack_types`: 攻击类型映射 (sql, command, xss, ssrf 等约30种)
- `status_types`: 拦截状态类型 (block/log)

**工具函数:**
- `trimSplit(data, sep)`: 按分隔符拆分并过滤空值
- `convertToInt(data)`: 字符串数组转整数数组
- `getDefaultConfig()`: 获取默认配置模板
- `validateRegex(value)`: 正则表达式语法验证
- `block_status2name(status)`: 拦截状态码转中文名
- `attack_type2name(id)`: 攻击类型ID转中文名
- `download_file(name, data)`: 浏览器端文件下载

**Axios 实例 (`request`):**
```javascript
// 基础URL: 生产环境为 '/'，开发环境为 'http://10.14.117.55:8080/'
// 超时: 8000ms
// 请求拦截器: 开发环境自动添加 X-OpenRASP-Token 头
// 响应拦截器:
//   - status === 0  -> 返回 res.data (成功)
//   - status === 401 -> 清除 Cookie，跳转登录页
//   - 其他 status    -> alert 错误信息，reject
//   - HTTP 错误      -> alert 响应码，reject
```

### 4.3 `store/index.js` -- Vuex 状态管理

```javascript
// State:
//   app_list: []         -- 应用列表 (最多50个)
//   current_app: {}      -- 当前选中的应用对象
//   app_count: 0         -- 应用总数
//   sticky: true         -- 底部操作栏是否固定定位

// Mutations:
//   setCurrentApp(data)  -- 设置当前应用
//   setAppList(data)     -- 设置应用列表
//   setAppListCount(data)-- 设置应用总数
//   setSticky(data)      -- 设置底部栏定位模式

// Actions:
//   loadAppList(appId)   -- 加载应用列表并设置当前应用
//     POST v1/api/app/get { page: 1, perpage: 50 }
//     如果指定 appId，在列表中查找; 找不到则单独请求

// Getters:
//   app_list, app_count, current_app, sticky
```

### 4.4 `router/index.js` -- 路由配置

```javascript
// 关键设计:
// 1. 根路由 '/' 使用 beforeEnter 守卫做鉴权
// 2. 鉴权通过后 dispatch('loadAppList') 预加载应用数据
// 3. 所有业务路由作为 children 嵌套在 Layout 下
// 4. 所有路由都带 :app_id 参数 (除 login)
// 5. settings 路由额外带 :setting_tab 参数
// 6. linkExactActiveClass: 'active' (导航高亮)
// 7. 通配路由重定向到 dashboard
```

### 4.5 `App.vue` -- 根组件

极简组件，仅渲染 `<RouterView />`，所有实际布局由 `Layout.vue` 负责。

### 4.6 `views/layout/index.vue` -- 主布局

```javascript
// 结构:
// <div id="main" class="page">
//   <Navigation />         -- 顶部导航
//   <RouterView />         -- 子路由页面 (内容区)
//   <Footer />             -- 页脚
// </div>
//
// 最小高度计算: 内容区 = 100vh - 67px (导航+页脚高度)
```

---

## 五、API 调用分析

### 5.1 API 调用汇总表

| API 端点 | 方法 | 调用位置 | 功能说明 |
|----------|------|----------|----------|
| `v1/user/login` | POST | Login.vue | 用户登录 |
| `v1/user/logout` | POST | Navigation.vue | 用户登出 |
| `v1/user/update` | POST | auth.vue | 修改密码 |
| `v1/user/default` | POST | Navigation.vue | 检查是否默认密码 |
| `v1/version` | POST | Footer.vue | 获取后端版本信息 |
| `v1/api/app/get` | POST | store, settings, apps, Navigation | 获取应用列表/详情 |
| `v1/api/app` | POST | apps.vue | 创建应用 |
| `v1/api/app/config` | POST | apps.vue | 更新应用信息 |
| `v1/api/app/delete` | POST | apps.vue | 删除应用 |
| `v1/api/app/export` | GET | apps.vue | 导出应用配置 |
| `v1/api/app/general/config` | POST | general, hardening, alarm | 保存通用/加固/syslog配置 |
| `v1/api/app/whitelist/config` | POST | whitelist.vue | 保存白名单配置 |
| `v1/api/app/alarm/config` | POST | alarm.vue | 保存报警配置 |
| `v1/api/app/email/test` | POST | alarm.vue | 测试邮件报警 |
| `v1/api/app/ding/test` | POST | alarm.vue | 测试钉钉报警 |
| `v1/api/app/http/test` | POST | alarm.vue | 测试HTTP推送 |
| `v1/api/app/kafka/test` | POST | alarm.vue | 测试Kafka推送 |
| `v1/api/plugin` | POST | plugins.vue | 上传插件 |
| `v1/api/plugin/get` | POST | algorithm.vue | 获取插件配置 |
| `v1/api/plugin/delete` | POST | plugins.vue | 删除插件 |
| `v1/api/plugin/download` | GET | plugins.vue | 下载插件 |
| `v1/api/plugin/algorithm/config` | POST | algorithm.vue | 保存算法配置 |
| `v1/api/plugin/algorithm/restore` | POST | algorithm.vue | 重置算法配置 |
| `v1/api/app/plugin/get` | POST | plugins.vue | 获取应用的插件列表 |
| `v1/api/app/plugin/select` | POST | plugins.vue | 推送(选择)插件 |
| `v1/api/log/attack/search` | POST | events.vue | 搜索攻击事件 |
| `v1/api/log/attack/aggr/vuln` | POST | vulns.vue | 漏洞聚合查询 |
| `v1/api/log/attack/aggr/type` | POST | dashboard.vue | 攻击类型聚合 |
| `v1/api/log/attack/aggr/ua` | POST | dashboard.vue | 攻击UA聚合 |
| `v1/api/log/attack/aggr/time` | POST | dashboard.vue | 攻击时间趋势 |
| `v1/api/log/policy/search` | POST | baseline.vue | 搜索基线报警 |
| `v1/api/log/crash/search` | POST | crash.vue | 搜索崩溃信息 |
| `v1/api/log/error/search` | POST | exceptions.vue | 搜索异常日志 |
| `v1/api/rasp/search` | POST | hosts.vue | 搜索Agent列表 |
| `v1/api/rasp/search/version` | POST | hosts.vue | Agent版本聚合 |
| `v1/api/rasp/csv` | GET | hosts.vue | 导出Agent列表CSV |
| `v1/api/rasp/describe` | POST | hosts.vue | 设置Agent备注 |
| `v1/api/rasp/delete` | POST | hosts.vue | 删除Agent |
| `v1/api/operation/search` | POST | audit.vue | 搜索操作审计 |
| `v1/api/dependency/aggr` | POST | dependency.vue | 类库聚合查询 |
| `v1/api/dependency/search` | POST | dependencyDetailModal.vue | 类库详情查询 |
| `v1/api/dependency/delete` | POST | dependency.vue | 清理过期类库数据 |
| `v1/api/token` | POST | auth.vue | 创建/编辑Token |
| `v1/api/token/get` | POST | auth.vue | 获取Token列表 |
| `v1/api/token/delete` | POST | auth.vue | 删除Token |
| `v1/api/server/url` | POST | panel, Navigation | 保存后台URL配置 |
| `v1/api/server/url/get` | POST | panel, Navigation, addHostModal | 获取后台URL配置 |
| `v1/api/server/clear_logs` | POST | panel.vue | 清空当前应用日志 |
| `v1/iast` | POST | iast.vue | IAST 扫描器操作 (order字段区分) |
| `static/frontend.json` | GET | Login.vue | 获取前端自定义配置(标题/Logo) |

### 5.2 API 请求统一封装

所有 API 通过 `util/index.js` 中的 `request` (Axios 实例) 发起:

```javascript
// 请求格式: POST JSON
// 响应格式: { status: 0, data: {...}, description: "..." }
//   status=0 表示成功，返回 data
//   status=401 跳转登录
//   其他 status 弹窗报错

// 分页请求通用格式:
{
  page: 1,
  perpage: 10,
  data: { /* 查询条件 */ }
}

// 分页响应通用格式:
{
  data: [],    // 数据列表
  total: 100   // 总条数
}
```

### 5.3 认证机制

- **Cookie 认证**: 登录成功后后端设置 `RASP_AUTH_ID` Cookie
- **Token 认证**: 用于 Agent 与后台通信，前端在开发环境通过 `X-OpenRASP-Token` 请求头传递
- **会话超时**: 响应 status=401 时自动清除 Cookie 并跳转登录页

---

## 六、状态管理设计

### 6.1 Vuex Store 设计

```
Store
  state:
    app_list: []           // 应用列表数组
    current_app: {}        // 当前应用对象 (包含 id, name, language, secret, selected_plugin_id, algorithm_config 等)
    app_count: 0           // 应用总数
    sticky: true           // 底部操作栏是否固定

  mutations:
    setCurrentApp          // 切换当前应用
    setAppList             // 更新应用列表
    setAppListCount        // 更新应用计数
    setSticky              // 控制底部栏定位

  actions:
    loadAppList(appId)     // 异步加载应用列表，自动设置当前应用

  getters:
    app_list               // 应用列表
    app_count              // 应用计数
    current_app            // 当前应用
    sticky                 // 底部栏定位状态
```

### 6.2 数据流向

```
1. 用户访问任意页面
   -> router.beforeEnter
   -> store.dispatch('loadAppList', app_id)
   -> POST v1/api/app/get
   -> commit('setAppList') + commit('setCurrentApp')

2. 用户在 Navigation 切换应用
   -> click -> commit('setCurrentApp', app)
   -> watch current_app -> $router.push 更新 URL
   -> 各页面 watch current_app -> 重新请求数据

3. sticky 状态控制
   -> 弹窗打开时 setSticky(false) -> 底部按钮取消固定
   -> 弹窗关闭时 setSticky(true)  -> 底部按钮恢复固定
   -> 影响 general.vue, algorithm.vue, whitelist.vue 的保存按钮
```

### 6.3 组件间通信模式

| 模式 | 使用场景 |
|------|----------|
| Vuex (mapGetters) | 所有页面获取 `current_app` |
| Vuex (mapMutations) | Navigation 切换应用、设置 sticky |
| Vuex (mapActions) | 页面初始化加载应用列表 |
| `$refs` + `showModal()` | 父组件调用弹窗子组件的显示方法 |
| `$emit` | 弹窗子组件向父组件传递数据 (如 appEditModal 的 save 事件) |
| `props` | settings.vue 向 alarm.vue 传递配置数据 |
| `watch` | 监听 current_app 变化触发数据重载 |

---

## 七、各页面功能说明

### 7.1 登录页 (`Login.vue`)

- 默认用户名: `openrasp`
- 调用 `v1/user/login` 接口登录
- 登录成功后跳转到之前的目标页面 (通过 query.redirect)
- 安全校验: `validateRedirect` 确保重定向地址与当前站点同源
- 支持自定义: 从 `static/frontend.json` 加载自定义标题和 Logo

### 7.2 导航栏 (`Navigation.vue`)

- **应用选择器**: 下拉列表，支持关键字搜索过滤，最多显示50个应用
- **菜单项**: 安全总览、漏洞列表、攻击事件、安全基线、主机管理、扫描器、插件管理、类库信息、系统设置
- **警告横幅**:
  - 默认密码未修改提示
  - 当前应用无检测插件提示
  - 全部算法为"记录日志"模式提示
- **用户菜单**: 异常日志、崩溃信息、操作审计、帮助文档、技术支持、退出登录
- **添加主机按钮**: 打开 AddHostModal
- **初始化**: 检查 panel_url 配置，检查默认密码状态

### 7.3 安全总览 (`dashboard.vue`)

- 3个图表组件:
  - `EventTrend`: 攻击趋势面积图 (拦截/日志两条线，最近一个月按天)
  - `TopAttackUa`: TOP 10 攻击 UA 环形图
  - `TopAttackType`: TOP 10 攻击类型饼图
- 数据来源: 3个聚合 API (aggr/type, aggr/ua, aggr/time)
- 默认查询时间范围: 最近一个月

### 7.4 攻击事件 (`events.vue`)

- **筛选条件**: 拦截状态、攻击类型、日期范围、请求来源IP、目标URL、报警消息、请求ID、检测算法、资产IP/主机名/RASP ID、堆栈MD5
- **列表字段**: 请求时间、URL、请求来源、拦截状态、攻击类型、报警消息
- **交互**: 点击"查看详情"打开 EventDetailModal
- **分页**: 每页10条
- **请求来源链接**: 点击IP可跳转 VirusTotal 查询

### 7.5 漏洞列表 (`vulns.vue`)

- 与攻击事件类似，但使用聚合接口 `aggr/vuln`
- 额外显示"利用次数"字段
- 同一URL+攻击类型只显示一条记录

### 7.6 主机管理 (`hosts.vue`)

- **筛选**: 版本、在线/离线状态、语言(Java/PHP)、主机名搜索
- **列表字段**: 主机名(可点击查看详情)、注册IP、RASP版本/插件版本、RASP目录、上次通信时间、状态
- **操作**: 备注、删除(仅离线主机)
- **功能**: 导出CSV、清理离线超7天主机
- **版本聚合**: 每次搜索同时触发版本枚举 (enumAgentVersion)
- **状态记忆**: 筛选条件保存到 localStorage

### 7.7 插件管理 (`plugins.vue`)

- 上传插件 (通过 FileUpload 组件)
- 插件列表: 上传时间、版本、是否当前版本
- 操作: 推送(下发到Agent)、下载、删除、配置(跳转到算法设置)

### 7.8 安全基线 (`baseline.vue`)

- 基线类型筛选 (13种检查类型)
- 报警时间、应用信息、主机信息、报警内容
- 详情弹窗显示基线参数和资产信息

### 7.9 系统设置 (`settings.vue`)

8个 Tab 子页面:

1. **通用设置** (general): 真实IP Header、拦截状态码/跳转/响应内容、body大小限制、请求编码、调试开关、离线主机清理、LRU配置、弱口令列表、敏感文件扫描、插件超时/堆栈、日志限速/备份、熔断保护、类库采集间隔、响应检测采样
2. **报警设置** (alarm): 报警类型配置(按攻击类型选择邮件/钉钉/HTTP)、通用配置、邮件报警、HTTP推送、钉钉集成、Syslog、Kafka
3. **黑白名单** (whitelist): URL前缀白名单，可指定关闭的检测点
4. **防护设置** (algorithm): 每个检测算法可选"拦截/记录日志/完全忽略"，支持高级选项
5. **应用加固** (hardening): 安全HTTP头注入 (X-Frame-Options, X-Content-Type-Options, X-XSS-Protection, X-Download-Options)
6. **登录认证** (auth): 修改密码、Token管理(创建/编辑/删除)
7. **应用管理** (apps): 应用CRUD、切换、导出
8. **后台设置** (panel): 面板URL、Agent服务器列表、清空日志

---

## 八、弹窗组件说明

### 8.1 EventDetailModal (攻击事件详情)

- 4个Tab: 漏洞详情、请求信息、资产信息、修复建议
- 漏洞详情: 时间、消息、攻击参数(通过 attack_params 组件)、堆栈MD5、堆栈、源代码(反编译)
- 请求信息: 请求ID、URL、来源IP(含地理位置)、UA、Referer、Header、Multipart/JSON参数、BODY
- 资产信息: 主机名、服务器IP、RASP版本、RASP ID、应用版本
- 导出功能: JSON 格式导出

### 8.2 AddHostModal (添加主机)

- 6个Tab: 手动安装、批量部署、Docker部署、Java服务器、PHP服务器、Fuzz工具安装
- 根据当前应用的 app_id/secret 和配置的 agent_url 动态生成安装命令
- 如果未配置 agent_urls，提示前往后台设置

### 8.3 AlgorithmConfigModal (算法高级配置)

支持以下算法的高级配置:
- `sql_userinput`: 关键词过滤、允许完整SQL查询
- `sql_policy`: 8个SQL策略开关 (多语句、16进制、版本注释、黑名单函数等)
- `command_error`: 3个命令检测开关 (引号检查、敏感命令、恶意TOKEN)
- `xxe_disable_entity`: 5个XML解析器的实体加载开关
- `*_protocol`: 协议黑名单 (include/ssrf/xxe)
- `eval_regex`: EVAL语句正则
- `sql_regex`: SQL语句正则
- `sql_exception`: SQL异常错误码
- `webshell_ld_preload`: 环境变量黑名单
- `deserialization_blacklist`: 反序列化类黑名单
- `ognl_blacklist`: OGNL表达式黑名单
- `command_common`: 渗透命令探针正则
- `response_dataLeak`: 数据泄露检测类型 (手机号/身份证/银行卡)

### 8.4 IastConfigModal (IAST扫描配置)

- 插件选择 (scan_plugin_status)
- URL白名单正则
- 最大并发请求数
- 请求间隔范围 (最小/最大)
- HTTP代理设置

---

## 九、图表组件说明

三个图表组件均使用 `vue-c3` (C3.js 的 Vue 封装):

### 9.1 EventTrend (攻击趋势)

- 类型: 面积图 (area)
- 数据: 两条线 -- 拦截请求(蓝色)、记录日志(绿色)
- 时间轴: 按天，Tooltip 显示日期
- 图例: 左上角内嵌

### 9.2 TopAttackUa (TOP 攻击UA)

- 类型: 环形图 (donut)
- 数据: TOP 10 UA 字符串
- 无图例，Tooltip 截断超长名称(70字符)

### 9.3 TopAttackType (TOP 攻击类型)

- 类型: 饼图 (pie)
- 数据: TOP 10 攻击类型
- 使用 attack_types 常量做名称映射

---

## 十、安全与鉴权设计

### 10.1 前端鉴权

- 基于 Cookie (`RASP_AUTH_ID`) 的登录态管理
- 路由守卫拦截未登录请求
- 401 响应自动清除 Cookie 并跳转登录
- 登录页重定向校验 (防止开放重定向漏洞, `validateRedirect`)

### 10.2 API Token 机制

- 支持创建多个 API Token (用于 Agent 通信和第三方集成)
- Token 可设置备注，支持编辑和删除
- Token 列表通过 `v1/api/token/get` 分页获取

### 10.3 默认密码检测

- 导航栏挂载时检查 `v1/user/default` 接口
- 如果使用默认密码，在页面顶部显示警告横幅
- 引导用户前往"登录认证"页面修改密码

---

## 十一、攻击类型与基线检查完整映射

### 11.1 攻击类型 (`attack_types`)

| Key | 中文名 |
|-----|--------|
| sql | SQL 注入 |
| sql_exception | SQL 语句异常 |
| eval | EVAL 代码执行 |
| loadLibrary | 类库加载 |
| command | 命令执行 |
| xxe | XXE 外部实体加载 |
| directory | 目录遍历 |
| rename | 文件重命名 |
| readFile | 任意文件读取 |
| deleteFile | 任意文件删除 |
| include | 任意文件包含 |
| writeFile | 任意文件写入 |
| ssrf | SSRF 请求伪造 |
| ssrfRedirect | SSRF 请求伪造(重定向后) |
| ognl | OGNL 代码执行 |
| webdav | 任意文件上传 (PUT) |
| fileUpload | 任意文件上传 |
| deserialization | 反序列化攻击 |
| xss_echo | Echo XSS 跨站脚本攻击 |
| xss_userinput | BODY XSS 跨站脚本攻击 |
| webshell_callable | WebShell - 变形后门 |
| webshell_eval | WebShell - 中国菜刀 |
| webshell_command | WebShell - 命令执行 |
| webshell_file_put_contents | WebShell - 后门上传 |
| webshell_ld_preload | WebShell - 环境变量方式 |
| response | HTTP 响应采样检测 |
| request | 请求开始 |
| link | 文件链接 |
| jndi | JNDI请求 |
| dns | DNS请求 |

### 11.2 安全基线类型 (`baseline_types`)

| Key | 中文名 |
|-----|--------|
| 3001 | Cookie httpOnly 检查 |
| 3002 | 进程启动账号检查 |
| 3003 | 后台弱口令检查 |
| 3004 | 不安全的默认应用检查 |
| 3005 | 开放目录检查 |
| 3006 | 数据库连接账号审计 |
| 3007 | JBoss 后台无认证检查 |
| 3009 | Web 根目录敏感文件泄露 |
| 4001 | allow_url_include 配置审计 (PHP) |
| 4002 | expose_php 配置审计 (PHP) |
| 4003 | display_errors 配置审计 (PHP) |
| 4004 | yaml.decode_php 配置审计 (PHP) |

### 11.3 审计操作类型 (`audit_types`)

| Key | 中文名 |
|-----|--------|
| 1002 | Agent 注册 |
| 1003 | Agent 删除 |
| 1004 | 重置 AppSecret |
| 1005 | 下发通用配置 |
| 1006 | 下发白名单配置 |
| 1007 | 下发算法配置 |
| 1008 | 下发报警配置 |
| 1009 | 下发检测插件 |
| 1010 | 上传插件 |
| 1011 | 删除插件 |
| 1012 | 创建应用 |
| 1013 | 删除应用 |
| 1014 | 更新应用信息 |
| 1015 | 重置插件配置 |

---

## 十二、设计特点与注意事项

### 12.1 设计特点

1. **多应用管理**: 所有功能围绕"应用"展开，通过 Vuex current_app 实现全局应用切换
2. **Agent-后台架构**: 前端是管理后台，Agent 部署在被保护的服务器上，通过心跳通信
3. **配置下发**: 算法配置、白名单、报警配置等通过后台下发到 Agent，一个心跳周期后生效
4. **多语言支持**: 同时支持 Java 和 PHP 两种语言的 Agent
5. **IAST 集成**: 内置交互式安全测试扫描器管理功能

### 12.2 已知限制

1. 弹窗使用 jQuery (`$('#id').modal()`) 而非 Vue 方式，混合了两种范式
2. `Vue.mixin` 全局注入 `request` 等属性，影响所有组件
3. 开发环境硬编码了后端地址和 Token (`10.14.117.55:8080`)
4. store mutations 中使用 `this.state` 而非参数 `state` (非标准写法)
5. 部分组件数据直接挂载到 `this` 而非 `data()` 返回的对象上

### 12.3 依赖的全局对象

- `window.$` / `window.jQuery`: 用于模态框、下拉菜单、daterangepicker
- `bootbox`: 弹窗库 (通过 expose-loader 全局暴露)
- `moment`: 日期处理 (通过全局混入注入)
