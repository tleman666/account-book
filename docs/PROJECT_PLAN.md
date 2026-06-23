# 在线记账本 — Web 大作业项目方案

> 技术栈：Java Spring Boot 3 + MyBatis-Plus + MySQL 8.0 + Lombok | Vue 3 + Vite + Element Plus + Axios  
> 选题：在线记账本（进阶版：前后端分离 + MySQL 持久化）

---

## 一、整体技术方案与功能清单

### 1.1 架构概览

```
┌─────────────────────────────────────────────────────────────┐
│  浏览器 (Vue3 + Element Plus)                              │
│  · 语义化页面 header/section/form                          │
│  · 表单校验 · 列表动态渲染 · Axios 调用 API                 │
└──────────────────────────┬──────────────────────────────────┘
                           │ HTTP/JSON (REST)
┌──────────────────────────▼──────────────────────────────────┐
│  Spring Boot 3 后端                                           │
│  Controller → Service → Mapper (MyBatis-Plus)                │
│  统一响应 · 全局异常 · 登录态(Session/JWT 二选一)             │
└──────────────────────────┬──────────────────────────────────┘
                           │ JDBC
┌──────────────────────────▼──────────────────────────────────┐
│  MySQL 8.0  (user / category / bill)                         │
└─────────────────────────────────────────────────────────────┘
```

### 1.2 课程规范对照（硬性要求落地方式）

| 课程要求 | 实现方式 |
|---------|---------|
| HTML 语义标签，≥2 页 | `Login.vue`（header+form）、`BillList.vue` / `Category.vue`（header+section+form） |
| CSS 布局与 hover | Element Plus 主题 + 自定义 `assets/styles`，按钮/输入框 `:hover` |
| 表单校验、动态列表、持久化 | Element Plus `rules` + `v-for` 渲染 + **后端 API + MySQL**（非 localStorage） |
| 账单 CRUD | `/api/bills` 增删改查接口全套 |

### 1.3 功能清单

#### 必做基础功能（对应评分主干）

| 模块 | 功能点 | 说明 |
|------|--------|------|
| 用户 | 注册 / 登录 / 退出 | 简易登录即可；密码加密存储 |
| 分类 | 分类列表、新增、修改、删除 | 区分收入/支出类型 |
| 账单 | 录入、修改、删除、列表查询 | 含金额、日期、分类、备注 |
| 账单 | 条件筛选 | 按日期范围、收支类型、分类筛选 |
| 统计 | 月度收支汇总 | 当月收入合计、支出合计、结余 |
| 前端 | 至少 2 个页面、表单校验、列表渲染 | 见课程规范 |

#### 加分拓展功能（可选）

| 模块 | 功能点 |
|------|--------|
| 统计 | 按分类饼图/柱状图（ECharts） |
| 账单 | 分页、导出 CSV |
| 用户 | 修改昵称/头像、记住登录 |
| 安全 | JWT 无状态认证、接口权限校验 |
| 体验 | 暗色主题、移动端适配 |

---

## 二、MySQL 数据表设计

### 2.1 ER 关系简述

- 一个 **用户** 拥有多条 **分类**、多条 **账单**（数据按 `user_id` 隔离）。
- **账单** 关联 **分类**（`category_id`），分类表冗余 `type`（income/expense）便于统计。

### 2.2 用户表 `user`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| username | VARCHAR(50) | NOT NULL, UNIQUE | 登录用户名 |
| password | VARCHAR(100) | NOT NULL | BCrypt 加密后的密码 |
| nickname | VARCHAR(50) | NULL | 显示昵称 |
| create_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 注册时间 |
| update_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

### 2.3 分类表 `category`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| user_id | BIGINT | NOT NULL, INDEX | 所属用户 |
| name | VARCHAR(50) | NOT NULL | 分类名称，如「餐饮」「工资」 |
| type | VARCHAR(10) | NOT NULL | `income` 收入 / `expense` 支出 |
| sort_order | INT | DEFAULT 0 | 排序权重 |
| create_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |

### 2.4 账单表 `bill`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| user_id | BIGINT | NOT NULL, INDEX | 所属用户 |
| category_id | BIGINT | NOT NULL, INDEX | 关联分类 |
| amount | DECIMAL(12,2) | NOT NULL | 金额，正数 |
| type | VARCHAR(10) | NOT NULL | 冗余收支类型，与分类一致 |
| bill_date | DATE | NOT NULL | 账单日期 |
| remark | VARCHAR(200) | NULL | 备注 |
| create_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

---

## 三、分阶段开发技术路线

### 阶段 0：环境准备（0.5 天）

- 安装 JDK 17+、Maven、Node 18+、MySQL 8.0、IDEA、VS Code/Cursor
- 创建数据库 `account_book`，执行 `sql/init.sql`
- 初始化 Git 仓库（前后端可 monorepo 或双仓库）

### 阶段 1：后端骨架（1 天）

- Spring Boot 3 工程、统一响应 `Result<T>`、全局异常处理
- 集成 MyBatis-Plus、Lombok、MySQL 驱动
- 配置 `application.yml`（数据源、驼峰映射、日志）

### 阶段 2：用户模块（1 天）

- 实体 / Mapper / Service / Controller
- 注册、登录（Session 或 JWT）、登出
- 密码 BCrypt；登录后前端保存 token 或 cookie

### 阶段 3：分类模块（0.5 天）

- 分类 CRUD，接口带 `user_id` 校验
- 预置默认分类（餐饮、交通、工资等）可在注册时初始化

### 阶段 4：账单模块（1.5 天）

- 账单 CRUD + 多条件查询
- 录入时校验分类归属与 type 一致
- 列表按 `bill_date` 倒序

### 阶段 5：统计模块（0.5 天）

- 接口：`GET /api/stats/monthly?year=2026&month=6`
- 返回：incomeTotal、expenseTotal、balance

### 阶段 6：前端基础（1 天）

- Vite + Vue3 + Element Plus + Axios 封装
- 路由：登录页、首页（账单列表）、分类管理页
- 路由守卫：未登录跳转登录

### 阶段 7：前端业务页（2 天）

- 登录/注册表单校验
- 账单列表动态渲染、筛选、弹窗新增/编辑
- 分类管理页
- 首页展示月度统计卡片

### 阶段 8：联调与文档（1 天）

- 前后端联调、跨域配置
- 编写 `README` 部署说明、截图、演示数据

**建议总工期：约 8～10 天**

---

## 四、前后端项目目录结构

### 4.1 后端 `account-book-server/`

```
account-book-server/
├── pom.xml
├── src/main/java/com/example/accountbook/
│   ├── AccountBookApplication.java
│   ├── common/
│   │   ├── Result.java                 # 统一响应
│   │   ├── ResultCode.java
│   │   └── exception/
│   │       ├── BusinessException.java
│   │       └── GlobalExceptionHandler.java
│   ├── config/
│   │   ├── MybatisPlusConfig.java
│   │   ├── WebMvcConfig.java           # 跨域、拦截器
│   │   └── MetaObjectHandler.java      # 自动填充时间
│   ├── entity/
│   │   ├── User.java
│   │   ├── Category.java
│   │   └── Bill.java
│   ├── mapper/
│   │   ├── UserMapper.java
│   │   ├── CategoryMapper.java
│   │   └── BillMapper.java
│   ├── service/
│   │   ├── UserService.java
│   │   ├── CategoryService.java
│   │   ├── BillService.java
│   │   └── StatsService.java
│   ├── service/impl/
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── CategoryController.java
│   │   ├── BillController.java
│   │   └── StatsController.java
│   ├── dto/                            # 请求/响应对象
│   └── interceptor/                    # 登录拦截（可选）
├── src/main/resources/
│   ├── application.yml
│   └── application-dev.yml
└── src/test/java/                      # 单元测试（可选）
```

### 4.2 前端 `account-book-web/`

```
account-book-web/
├── index.html
├── package.json
├── vite.config.js
├── public/
└── src/
    ├── main.js
    ├── App.vue
    ├── api/
    │   ├── request.js                  # Axios 实例、拦截器
    │   ├── auth.js
    │   ├── category.js
    │   ├── bill.js
    │   └── stats.js
    ├── router/
    │   └── index.js
    ├── views/
    │   ├── Login.vue                   # 登录/注册（header+form）
    │   ├── Layout.vue                  # 布局壳（header+section）
    │   ├── BillList.vue                # 账单列表+CRUD
    │   └── Category.vue                # 分类管理
    ├── components/
    │   ├── BillForm.vue
    │   └── MonthStats.vue
    ├── assets/styles/
    │   └── global.css                  # 布局、hover、配色
    └── utils/
        └── validate.js                 # 校验规则
```

### 4.3 仓库根目录（推荐 monorepo）

```
e:\webwork\
├── docs/
│   ├── PROJECT_PLAN.md                 # 本文档
│   ├── BACKEND_PROMPT.md               # 后端 AI 开发提示词
│   └── FRONTEND_PROMPT.md              # 前端 AI 开发提示词
├── sql/
│   └── init.sql
├── account-book-server/
└── account-book-web/
```

---

## 五、项目部署运行步骤

### 5.1 数据库

```bash
# 登录 MySQL 后执行
mysql -u root -p < sql/init.sql
```

或手动创建库后导入 `sql/init.sql`。

### 5.2 后端

1. 修改 `account-book-server/src/main/resources/application-dev.yml`：
   - `spring.datasource.url`、`username`、`password`
2. 在项目根目录执行：

```bash
cd account-book-server
mvn spring-boot:run
```

默认端口：`8080`。健康检查：浏览器访问 `http://localhost:8080/api/categories`（需登录后）。

### 5.3 前端

```bash
cd account-book-web
npm install
npm run dev
```

默认端口：`5173`。`vite.config.js` 中配置代理：

```js
proxy: { '/api': { target: 'http://localhost:8080', changeOrigin: true } }
```

### 5.4 生产构建（可选）

```bash
# 前端
cd account-book-web && npm run build
# 将 dist 交由 Nginx 静态托管，/api 反向代理到 8080

# 后端
cd account-book-server && mvn clean package -DskipTests
java -jar target/account-book-server-1.0.0.jar
```

### 5.5 演示账号

- 注册新用户后使用；或执行 `init.sql` 中的测试数据（密码见 SQL 注释）。

---

## 六、API 接口一览（供联调）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/register | 注册 |
| POST | /api/auth/login | 登录 |
| POST | /api/auth/logout | 退出 |
| GET | /api/categories | 分类列表 |
| POST | /api/categories | 新增分类 |
| PUT | /api/categories/{id} | 修改分类 |
| DELETE | /api/categories/{id} | 删除分类 |
| GET | /api/bills | 账单列表（query: startDate,endDate,type,categoryId） |
| POST | /api/bills | 新增账单 |
| PUT | /api/bills/{id} | 修改账单 |
| DELETE | /api/bills/{id} | 删除账单 |
| GET | /api/stats/monthly | 月度统计 year, month |

统一响应格式：

```json
{ "code": 200, "message": "success", "data": {} }
```

---

## 七、课程提交检查清单

- [ ] 至少 2 个 Vue 页面，含 header/section/form
- [ ] CSS：布局合理、配色统一、按钮/输入框 hover
- [ ] 表单校验（必填、金额格式、日期）
- [ ] 列表 `v-for` 动态渲染
- [ ] 数据持久化在 MySQL（非 localStorage）
- [ ] 账单完整 CRUD
- [ ] README 含运行步骤与截图
