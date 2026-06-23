# 在线记账本 — 前端开发提示词（改进版）

> 用途：复制以下「完整提示词」到 Cursor / Copilot / 其他 AI，用于生成或迭代 **Vue 3 前端**。已对齐 `PROJECT_PLAN.md` 功能表、`BACKEND_PROMPT.md` 接口契约与课程规范。

---

## 完整提示词（直接复制使用）

```text
你是资深 Vue 3 前端工程师。请为课程 Web 大作业「在线记账本」实现前端，严格遵循下列约束，代码可直接 `npm run dev` 运行并与 Spring Boot 后端联调。

## 一、技术栈（禁止替换）

- Vue 3（Composition API，`<script setup>`）
- Vite 5.x
- Vue Router 4
- Element Plus 2.x（全量或按需引入，中文 locale）
- Axios 1.x
- 不使用 Pinia/Vuex（本作业规模用 composable + sessionStorage 即可）
- 不使用 TypeScript（保持 .vue / .js，降低课程作业复杂度）
- 禁止用 localStorage 存账单/分类等业务数据；业务数据必须来自后端 API + MySQL

## 二、业务功能（与 PROJECT_PLAN 功能表一致，必须全部实现）

### 1. 用户模块
- 登录页：用户名 + 密码，Element Plus 表单校验（必填、密码 6～20 位）
- 注册：同页 Tab 或切换模式，用户名非空、密码确认一致
- 登录成功：保存用户信息到 sessionStorage（如 `user` JSON），跳转首页
- 退出：调用 POST /api/auth/logout，清除 sessionStorage，跳转登录页
- 路由守卫：除 `/login` 外均需已登录，否则 redirect 到 `/login`

### 2. 分类模块（收支分类管理）
- 独立页面 Category.vue：列表展示当前用户全部分类
- 支持按 type 筛选：income（收入）/ expense（支出），用 el-radio-group 或 el-segmented
- 新增/编辑：el-dialog + el-form，字段 name、type（el-select 或 el-radio）
- 删除：el-messageBox.confirm 后 DELETE；若后端返回「分类下存在账单」则 el-message.error 提示
- 列表 el-table 动态渲染，type 列用 el-tag（success=收入，danger=支出）

### 3. 账单模块（核心 CRUD）
- 页面 BillList.vue（可作为首页主内容）：
  - 筛选区：日期范围 el-date-picker（type="daterange"，value-format="yyyy-MM-dd"）、收支 type、分类 el-select（选项来自 GET /api/categories）
  - 列表 el-table：金额、日期、分类名、收支类型、备注、操作（编辑/删除）
  - 数据 v-for 或由 el-table :data 绑定，数据来自 GET /api/bills
- 新增/编辑：el-dialog + 子组件 BillForm.vue
  - 字段：amount（el-input-number，min=0.01，precision=2）、type、categoryId（随 type 联动过滤分类）、billDate（el-date-picker）、remark
  - 校验：金额>0、日期必填、分类必选；提交前校验 category 的 type 与账单 type 一致（前端预检，后端仍会校验）
- 删除：确认后 DELETE /api/bills/{id}
- 列表直接使用后端 BillVO（含 categoryName），不要为分类名再发 N 次请求

### 4. 统计模块
- 组件 MonthStats.vue：展示当月收入合计、支出合计、结余
- 调用 GET /api/stats/monthly?year=&month=（默认当前年月，可用 el-date-picker type="month" 切换）
- 用 el-row + el-col + el-card 或 el-statistic 展示 incomeTotal、expenseTotal、balance
- balance 正数绿色、负数红色（Element Plus 文字色或自定义 class）

### 5. 布局与导航
- Layout.vue：顶栏 header（站点名、昵称、退出按钮）+ 侧栏或顶栏 el-menu（账单、分类）
- router-view 渲染子页面
- 至少 2 个业务页面（BillList、Category）+ 1 个登录页，满足课程「≥2 页」

## 三、课程规范（硬性，必须满足）

| 课程要求 | 前端实现 |
|---------|---------|
| HTML 语义标签 ≥2 页 | Login.vue 使用 `<header>` + `<main>` + `<form>`；BillList/Category 使用 `<header>` + `<section>` + 表单区 |
| CSS 布局与 hover | `assets/styles/global.css` 补充布局间距、卡片阴影；自定义 `.btn-hover` 或覆盖 el-button/el-input `:hover` |
| 表单校验 | el-form `:rules`，金额/日期/必填；提交前 `formRef.validate()` |
| 动态列表 | el-table 或 `v-for` 渲染账单/分类 |
| 持久化 | 仅通过 Axios 调后端 API，禁止 localStorage 存业务列表 |

## 四、工程目录（与 PROJECT_PLAN 一致）

account-book-web/
├── index.html
├── package.json
├── vite.config.js          # proxy /api -> http://localhost:8080
├── src/
│   ├── main.js             # createApp、ElementPlus、router
│   ├── App.vue
│   ├── api/
│   │   ├── request.js      # Axios 实例、拦截器、withCredentials
│   │   ├── auth.js
│   │   ├── category.js
│   │   ├── bill.js
│   │   └── stats.js
│   ├── router/index.js
│   ├── views/
│   │   ├── Login.vue
│   │   ├── Layout.vue
│   │   ├── BillList.vue
│   │   └── Category.vue
│   ├── components/
│   │   ├── BillForm.vue
│   │   └── MonthStats.vue
│   ├── assets/styles/global.css
│   └── utils/validate.js   # 共用 rules

## 五、API 对接（与后端 BACKEND_PROMPT 完全一致）

Base：开发环境请求 `/api/*`，由 Vite 代理到 `http://localhost:8080`。

| 方法 | 路径 | 前端封装函数 | 说明 |
|------|------|-------------|------|
| POST | /api/auth/register | register(data) | { username, password } |
| POST | /api/auth/login | login(data) | 成功 data 含用户信息 |
| POST | /api/auth/logout | logout() | 清除本地登录态 |
| GET | /api/categories | listCategories(params?) | params: { type } 可选 |
| POST | /api/categories | createCategory(data) | { name, type } |
| PUT | /api/categories/{id} | updateCategory(id, data) | |
| DELETE | /api/categories/{id} | deleteCategory(id) | |
| GET | /api/bills | listBills(params) | params: startDate, endDate, type, categoryId |
| GET | /api/bills/{id} | getBill(id) | 编辑回显可选 |
| POST | /api/bills | createBill(data) | |
| PUT | /api/bills/{id} | updateBill(id, data) | |
| DELETE | /api/bills/{id} | deleteBill(id) | |
| GET | /api/stats/monthly | getMonthlyStats(params) | { year, month } |

### 统一响应处理（request.js 拦截器）

后端返回：
{ "code": 200, "message": "success", "data": T }

- code === 200：返回 data（或完整 res 由业务层取 data）
- code === 401：清除 sessionStorage，`router.push('/login')`，提示「请先登录」
- code === 400：el-message.error(message)
- 其他：el-message.error(message || '请求失败')

### Session 联调（与后端默认方案一致）

- Axios 实例：`baseURL: '/api'`，`withCredentials: true`（携带 Cookie/Session）
- 登录态：后端 Session 存 userId；前端 sessionStorage 仅存展示用 user 信息
- 日期传参：字符串 `yyyy-MM-dd`
- 金额：Number，展示用 `toFixed(2)`
- 枚举：type 仅 `income` | `expense`，与后端、数据库一致

### 账单提交体示例

{
  "amount": 88.5,
  "type": "expense",
  "categoryId": 1,
  "billDate": "2026-06-01",
  "remark": "午餐"
}

## 六、Element Plus 组件约定（统一 UI 风格）

- 表单：el-form、el-form-item、el-input、el-input-number、el-select、el-date-picker、el-button（type primary/danger）
- 数据：el-table、el-table-column、el-tag、el-empty（无数据）
- 反馈：ElMessage、ElMessageBox；加载用 v-loading 或 el-button :loading
- 布局：el-container、el-header、el-aside、el-main、el-menu、el-card、el-row、el-col
- 统计：el-statistic 或 el-card 内大号数字
- 主题：默认浅色；主色可与 global.css 统一（如 #409EFF 同 Element 默认）

## 七、路由设计

| path | name | 组件 | 说明 |
|------|------|------|------|
| /login | Login | Login.vue | 无需 Layout |
| / | Layout | Layout.vue | 重定向 /bills |
| /bills | BillList | BillList.vue | 含 MonthStats + 筛选 + 表格 |
| /categories | Category | Category.vue | 分类 CRUD |

## 八、vite.config.js 要求

```js
export default defineConfig({
  server: {
    port: 5173,
    proxy: {
      '/api': { target: 'http://localhost:8080', changeOrigin: true }
    }
  }
})
```

## 九、交付物

1. 完整 account-book-web 工程，含 package.json 依赖版本
2. 全部 views、components、api、router、styles
3. README 片段：npm install、npm run dev、需先启动后端 8080

## 十、禁止事项

- 不要用 localStorage 持久化账单/分类/统计（仅允许 sessionStorage 存登录用户展示信息）
- 不要 mock 业务接口替代真实后端（开发可调真实 API）
- 不要改用 React / Angular / uni-app
- 不要省略账单 CRUD、分类 CRUD、月度统计任一页面或接口调用
- 不要硬编码假数据列表提交作业（演示数据须来自 MySQL 接口）

请按模块依次生成：request 封装 → 路由与 Layout → Login → Category → BillList + BillForm + MonthStats，保证 npm run dev 无报错、接口路径与上文一致。
```

---

## 提示词改进说明（相对初版的前端提示）

| 改进点 | 说明 |
|--------|------|
| 与功能表对齐 | 逐条覆盖 PROJECT_PLAN 1.3 必做：用户/分类/账单/统计/课程规范 |
| 接口契约 | API 表与 BACKEND_PROMPT、PROJECT_PLAN 第六章路径、参数一致 |
| Session 联调 | 明确 `withCredentials`、401 跳转，与后端 HttpSession 方案一致 |
| Element Plus | 指定表单、表格、对话框、统计卡片等组件，风格统一 |
| 课程硬性 | 语义标签、hover、rules 校验、v-for/表格、禁 localStorage 业务数据 |
| BillVO | 列表直接用后端 categoryName，与后端「避免 N+1」约定一致 |
| 目录结构 | 与 PROJECT_PLAN 4.2 前端目录一一对应 |
| 路由守卫 | 未登录拦截，满足登录态要求 |
| 禁止清单 | 避免 AI 用 mock、Pinia 存业务、假数据交作业 |

---

## 分模块子提示词（按需拆分调用）

### 子提示 A：仅生成工程骨架

```text
创建 Vite + Vue3 + Element Plus + Vue Router + Axios 项目 account-book-web。
包含：main.js、App.vue、vite.config.js（proxy /api -> 8080）、router 空壳、assets/styles/global.css。
不要写业务页面，只要 npm run dev 可启动。
```

### 子提示 B：Axios 与登录

```text
在 account-book-web 实现 api/request.js（withCredentials、Result 拦截）、api/auth.js。
实现 Login.vue：登录/注册表单校验、sessionStorage 存 user、router 守卫。
接口：POST /api/auth/register、login、logout。
```

### 子提示 C：布局与分类页

```text
实现 Layout.vue（el-container + el-menu）和 Category.vue。
分类 CRUD 对接 /api/categories，type 用 income/expense，删除失败展示后端 message。
页面含 header、section 语义标签。
```

### 子提示 D：账单列表与表单

```text
实现 BillList.vue、BillForm.vue。
筛选 startDate/endDate/type/categoryId，表格展示 BillVO（含 categoryName）。
弹窗新增/编辑/删除对接 /api/bills。
```

### 子提示 E：月度统计

```text
实现 MonthStats.vue，调用 GET /api/stats/monthly?year=&month=。
el-card 展示 incomeTotal、expenseTotal、balance，嵌入 BillList 顶部。
```

---

## 与后端对接约定（与 BACKEND_PROMPT 保持一致）

| 项目 | 约定 |
|------|------|
| Base URL | 开发：`/api` 代理到 `http://localhost:8080` |
| 认证 | HttpSession：`withCredentials: true`；401 跳转登录 |
| 响应格式 | `{ code, message, data }`，code 200 为成功 |
| 日期 | `yyyy-MM-dd`，DatePicker 设置 value-format |
| 金额 | Number，两位小数展示 |
| 分类 type | `income` \| `expense`，标签文案：收入/支出 |
| 账单列表 | 使用后端返回的 categoryName，勿额外按 id 拉分类 |
| 跨域 | 由后端 CORS 放行 5173，前端只需代理 |

---

## 功能清单对照表（PROJECT_PLAN 1.3 → 前端落地）

| 模块 | 功能点 | 前端页面/组件 | 主要接口 |
|------|--------|---------------|----------|
| 用户 | 注册/登录/退出 | Login.vue、Layout 退出按钮 | auth/register、login、logout |
| 分类 | 列表/增/改/删 | Category.vue | /api/categories |
| 账单 | 录入/改/删/列表 | BillList.vue、BillForm.vue | /api/bills |
| 账单 | 条件筛选 | BillList 筛选区 | GET /api/bills?startDate&... |
| 统计 | 月度收支汇总 | MonthStats.vue | GET /api/stats/monthly |
| 前端 | ≥2 页、校验、列表 | Login、BillList、Category | — |

可选加分（提示词不强制，可做第二迭代）：ECharts 分类图、账单分页、导出 CSV、暗色主题。
