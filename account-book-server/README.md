# 在线记账本 — 后端服务

Spring Boot 3.2 + MyBatis-Plus 3.5 + MySQL 8.0，Session 登录态。

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0

IDEA 提示 **Java file outside of source root** 或找不到 Maven 面板时，见 [docs/IDEA_SETUP.md](../docs/IDEA_SETUP.md)。

## 数据库准备

1. 在项目根目录执行 `sql/account_book_full.sql`（完整建库 + 测试数据）
2. 测试账号（密码均为 `123456`）：`admin`（管理员）、`demo` / `alice` / `bob`（普通用户）、`locked`（已禁用）
3. 旧库仅升级字段时执行 `sql/migrate_admin.sql`，全新安装勿执行迁移脚本

## 修改数据库连接

编辑 `src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/account_book?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root    # 改成你的用户名
    password: root    # 改成你的密码
```

## 启动类

主类路径（IDEA / Eclipse 运行入口）：

```
src/main/java/com/example/accountbook/AccountBookApplication.java
```

完整类名：`com.example.accountbook.AccountBookApplication`

## 启动

**方式一：Maven（推荐）**

```bash
cd account-book-server
mvn spring-boot:run
```

**方式二：IDEA**

1. 用 IDEA 打开 **`account-book-server`** 目录（或根目录下对该模块执行 Maven Reload）
2. 找到 `AccountBookApplication.java`，点击类旁绿色运行按钮，或右键 → Run

**方式三：打包后运行**

```bash
mvn clean package -DskipTests
java -jar target/account-book-server-1.0.0.jar
```

服务地址：`http://localhost:8080`

## 接口说明

| 方法 | 路径 | 说明 | 需登录 |
|------|------|------|--------|
| POST | /api/auth/register | 注册 | 否 |
| POST | /api/auth/login | 登录（Session 存 userId） | 否 |
| POST | /api/auth/logout | 退出 | 是 |
| GET | /api/categories | 分类列表，可选 `type` | 是 |
| POST | /api/categories | 新增分类 | 是 |
| PUT | /api/categories/{id} | 修改分类 | 是 |
| DELETE | /api/categories/{id} | 删除分类 | 是 |
| GET | /api/bills | 账单列表（支持筛选、分页） | 是 |
| GET | /api/bills/{id} | 账单详情 | 是 |
| POST | /api/bills | 新增账单 | 是 |
| PUT | /api/bills/{id} | 修改账单 | 是 |
| DELETE | /api/bills/{id} | 删除账单 | 是 |
| GET | /api/stats/monthly | 月度统计 `year`、`month` | 是 |
| GET | /api/stats/by-category | 分类占比 `year`、`month`、`type`(默认 expense) | 是 |
| GET | /api/stats/trend | 近 N 月趋势 `months`(默认 6)，可选 `year`、`month` 作为结束月 | 是 |
| GET | /api/stats/daily | 月内每日汇总 `year`、`month`、`type`(默认 expense) | 是 |
| GET | /api/admin/overview | 平台概览（用户数、账单数等） | 管理员 |
| GET | /api/admin/users | 用户分页列表 | 管理员 |
| GET | /api/admin/users/{id} | 用户详情（含账单/分类计数） | 管理员 |
| POST | /api/admin/users | 创建普通用户 | 管理员 |
| PUT | /api/admin/users/{id} | 更新昵称、角色、状态 | 管理员 |
| PUT | /api/admin/users/{id}/password | 重置密码 | 管理员 |
| DELETE | /api/admin/users/{id} | 删除用户（级联账单与分类） | 管理员 |

管理员接口需登录且 Session 中 `role=ADMIN`，否则返回 403。

统一响应：`{ "code": 200, "message": "success", "data": ... }`

## 前端联调

- 跨域已配置：`http://localhost:*`、`http://127.0.0.1:*`（开发环境任意 Vite 端口）
- Axios 需设置：`withCredentials: true`

## 打包

```bash
mvn clean package -DskipTests
java -jar target/account-book-server-1.0.0.jar
```
