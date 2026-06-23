# 在线记账本 — 后端开发提示词（改进版）

> 用途：复制以下「完整提示词」到 Cursor / Copilot / 其他 AI，用于生成或迭代 **Spring Boot 3 后端**。已对齐课程要求、技术栈与接口契约。

---

## 完整提示词（直接复制使用）

```text
你是资深 Java 后端工程师。请为课程 Web 大作业「在线记账本」实现后端，严格遵循下列约束，代码可直接运行。

## 一、技术栈（禁止替换）

- Java 17+
- Spring Boot 3.2.x（spring-boot-starter-web、validation、security 可选）
- MyBatis-Plus 3.5.x（不要用 JPA）
- MySQL 8.0，驱动 com.mysql.cj.jdbc.Driver
- Lombok（@Data、@Builder、@RequiredArgsConstructor）
- 密码加密：spring-security-crypto 的 BCryptPasswordEncoder（可不引入完整 Security 过滤器链）
- 构建：Maven，打包 jar

## 二、业务域与功能（必须全部实现）

### 1. 用户模块
- POST /api/auth/register：用户名唯一、密码 6～20 位，BCrypt 入库
- POST /api/auth/login：校验成功返回用户信息；采用 HttpSession 存 userId（或 JWT，二选一，文档说明即可）
- POST /api/auth/logout：清除会话
- 所有业务接口必须校验登录态，且只能操作当前 userId 的数据

### 2. 分类模块（收支分类管理）
- GET /api/categories：当前用户全部分类，可按 type=income|expense 筛选
- POST /api/categories：name 非空，type 只能是 income 或 expense
- PUT /api/categories/{id}：修改名称/排序，校验归属
- DELETE /api/categories/{id}：若该分类下仍有账单则返回业务错误，禁止删除

### 3. 账单模块（核心 CRUD）
- GET /api/bills：分页可选；支持 startDate、endDate、type、categoryId 查询；按 bill_date DESC
- GET /api/bills/{id}：详情，校验归属
- POST /api/bills：amount>0，billDate 必填，categoryId 必须属于当前用户且 type 与账单 type 一致
- PUT /api/bills/{id}：同上校验
- DELETE /api/bills/{id}：物理删除，校验归属
- 列表返回时关联分类名称（VO 组装，避免前端二次请求）

### 4. 统计模块
- GET /api/stats/monthly?year=2026&month=6
- 返回：incomeTotal（当月收入合计）、expenseTotal（当月支出合计）、balance（收入-支出）
- SQL 使用 bill 表按 user_id、YEAR(bill_date)、MONTH(bill_date)、type 聚合

### 5. 注册初始化（推荐）
- 用户注册成功后，自动插入默认分类：支出-餐饮/交通/购物/其他；收入-工资/奖金/其他

## 三、数据库表（与 sql/init.sql 一致）

- user(id, username, password, nickname, create_time, update_time)
- category(id, user_id, name, type, sort_order, create_time)
- bill(id, user_id, category_id, amount, type, bill_date, remark, create_time, update_time)

实体字段与表驼峰映射；主键自增；金额 DECIMAL(12,2)。

## 四、工程规范

### 分层
Controller → Service(接口+impl) → Mapper extends BaseMapper<Entity>
- 禁止在 Controller 写 SQL
- 业务异常抛 BusinessException，由 GlobalExceptionHandler 转 Result

### 统一响应 Result<T>
{
  "code": 200,           // 200 成功，400 参数错误，401 未登录，500 服务器错误
  "message": "success",
  "data": T
}

### 配置 application.yml
- server.port=8080
- spring.datasource + mybatis-plus.configuration.map-underscore-to-camel-case=true
- mybatis-plus.global-config.db-config.logic-delete-field 不使用逻辑删除（物理删除即可）

### 跨域
- 允许 http://localhost:5173，methods GET,POST,PUT,DELETE，credentials true

### 登录拦截
- 放行：/api/auth/register、/api/auth/login
- 其余 /api/** 需 session 中有 userId，否则 401

## 五、DTO 与校验

使用 jakarta.validation：
- RegisterDTO：username @NotBlank，password @Size(min=6,max=20)
- BillDTO：amount @DecimalMin("0.01")，billDate @NotNull，categoryId @NotNull，type @Pattern
- CategoryDTO：name @NotBlank，type @Pattern

Controller 方法加 @Valid，校验失败返回 400 与 message。

## 六、MyBatis-Plus 要求

- @TableName、@TableId(type = IdType.AUTO)
- 复杂统计用 @Select 或 XML（mapper/BillMapper.xml）
- MetaObjectHandler 自动填充 createTime、updateTime（仅 bill、user）

## 七、交付物

1. 完整 Maven 工程目录与 pom.xml 依赖版本
2. application.yml、application-dev.yml 示例
3. 全部 Entity、Mapper、Service、Controller、common、config、interceptor
4. 简要 README：如何改数据库连接、如何 mvn spring-boot:run

## 八、禁止事项

- 不要使用 localStorage、前端存储；这是纯后端
- 不要使用 Spring Data JPA
- 不要硬编码 userId；必须从 Session/JWT 获取
- 不要省略账单 CRUD 任一接口

请按模块依次生成代码，保证编译通过、接口路径与上文一致。
```

---

## 提示词改进说明（相对初版的后端提示）

| 改进点 | 说明 |
|--------|------|
| 版本锁定 | 明确 Spring Boot 3.2、MyBatis-Plus 3.5、Java 17，避免 AI 生成 Boot 2 或 JPA |
| 接口契约 | 列出完整 REST 路径、查询参数、统一 Result 结构，减少前后端不一致 |
| 权限与隔离 | 强调 session/JWT、userId 数据隔离、401 处理，避免越权漏洞 |
| 业务规则 | 分类删除前检查账单、账单与分类 type 一致、金额正数等写清 |
| 关联查询 | 要求账单列表 VO 带分类名，减少前端 N+1 |
| 统计 SQL | 明确按月聚合字段，避免 AI 用错列名 |
| 默认分类 | 注册初始化，提升演示体验 |
| 跨域与拦截 | 与 Vue 5173 联调必备配置写死 |
| 校验注解 | jakarta.validation 细项，符合课程「表单校验」在后端也有体现 |
| 禁止清单 | 明确禁止 JPA、localStorage、硬编码 userId |

---

## 分模块子提示词（按需拆分调用）

### 子提示 A：仅生成工程骨架

```text
创建 Spring Boot 3 + MyBatis-Plus + Lombok + MySQL 的 Maven 项目 account-book-server。
包含：AccountBookApplication、Result、GlobalExceptionHandler、MybatisPlusConfig、WebMvcConfig（CORS 5173）、application.yml。
不要写业务 Controller，只要可启动。
```

### 子提示 B：用户与登录

```text
在已有 account-book-server 上实现 User 实体、UserMapper、UserService、AuthController。
接口：register、login、logout。BCrypt 密码。HttpSession 存 userId。
LoginInterceptor 拦截 /api/**，放行 register/login。
注册后插入默认分类数据。
```

### 子提示 C：分类 CRUD

```text
实现 Category 全套 CRUD，路径 /api/categories。
删除时若 bill 表存在 category_id 记录则抛 BusinessException("分类下存在账单，无法删除")。
```

### 子提示 D：账单 CRUD + 列表 VO

```text
实现 Bill 模块：多条件查询、增删改查。
BillVO 含 categoryName。录入时校验 category 归属与 type 一致。
```

### 子提示 E：月度统计

```text
实现 StatsController GET /api/stats/monthly。
StatsService 用 MyBatis @Select 或 XML 按 user_id、年、月汇总 income/expense。
```

---

## 与前端对接约定（写入提示词时可附带）

- Base URL：`http://localhost:8080`，前端 dev 代理 `/api`
- 登录后 Axios `withCredentials: true`（Session 方案）
- 日期格式：`yyyy-MM-dd`；金额 Number，保留两位小数
- 分类 type 枚举：`income` | `expense`
