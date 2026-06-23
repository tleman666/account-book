# 在线记账本 — 前端

Vue 3 + Vite + Element Plus + Axios，对接 Spring Boot 后端。

## 环境要求

- Node.js 18+
- 后端已启动在 `http://localhost:8080`

## 运行

```bash
cd account-book-web
npm install
npm run dev
```

浏览器访问终端提示的地址（默认 http://localhost:5173；若端口被占用，Vite 会自动改用 5174、5175 等）

## 功能

- 登录 / 注册 / 退出（Session + `withCredentials`）
- 账单 CRUD、日期/类型/分类筛选
- 分类 CRUD、按收支类型筛选
- 月度收入/支出/结余统计（账单页）
- **财务分析**（`/stats`）：分类占比、近 6 月趋势、收支对比、每日支出图表（ECharts）
- **管理员后台**（`admin` 账号）：系统概览、用户管理（启用/禁用、重置密码、删除用户等）

## 构建

```bash
npm run build
```

产物在 `dist/` 目录。
