# 在线记账本（Web 大作业）

Java Spring Boot 3 + MyBatis-Plus + MySQL | Vue 3 + Vite + Element Plus

## 文档

| 文档 | 说明 |
|------|------|
| [docs/PROJECT_PLAN.md](docs/PROJECT_PLAN.md) | 技术方案、功能清单、表设计、开发路线、目录结构、部署步骤 |
| [docs/BACKEND_PROMPT.md](docs/BACKEND_PROMPT.md) | **改进版后端 AI 开发提示词**（可直接复制给 Cursor） |
| [docs/IDEA_SETUP.md](docs/IDEA_SETUP.md) | **IDEA 导入 Maven、修复「outside source root」** |
| [sql/account_book_full.sql](sql/account_book_full.sql) | **推荐** 建库建表 + 完整测试数据 |
| [sql/init.sql](sql/init.sql) | 入口说明（指向 full 脚本） |
| [sql/migrate_admin.sql](sql/migrate_admin.sql) | 旧库升级 role/status（不重建数据） |

## 快速运行

1. 执行 `sql/account_book_full.sql` 创建数据库 `account_book`（含测试数据）
2. 修改 `account-book-server/src/main/resources/application-dev.yml` 数据库账号密码
3. 后端：`cd account-book-server` → `mvn spring-boot:run`（端口 8080）
4. 前端：`cd account-book-web && npm install && npm run dev`（端口 5173）
5. 测试账号（密码均为 `123456`）：
   - `admin` 管理员 · `demo` / `alice` / `bob` 普通用户 · `locked` 已禁用（测登录拦截）
6. **旧库**仅缺 role/status 时：执行 `sql/migrate_admin.sql`（勿与 full 脚本混用）

后端详细说明见 [account-book-server/README.md](account-book-server/README.md)。

详细步骤见 [docs/PROJECT_PLAN.md#五项目部署运行步骤](docs/PROJECT_PLAN.md)。
