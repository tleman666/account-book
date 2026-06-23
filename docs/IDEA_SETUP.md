# IntelliJ IDEA 导入与运行说明

若 Java 文件提示 **「Java file is located outside of the module source root」**，或右侧 **找不到 Maven 面板**，说明项目尚未按 Maven 工程导入。

---

## 推荐做法：用 pom.xml 打开整个仓库

1. 关闭当前项目：**File → Close Project**
2. 欢迎页选 **Open**，选中：
   ```
   e:\webwork\pom.xml
   ```
   （选根目录的 `pom.xml`，不要只选文件夹当普通项目打开）
3. 弹出 **Trust Project** → Trust
4. 右下角出现 **Load Maven Project** / 依赖下载进度 → 等待完成
5. 左侧应出现 **Maven** 工具窗口；`account-book-server` 下 `src/main/java` 为蓝色（源码目录）

启动类：`account-book-server` → `src/main/java` → `com.example.accountbook` → **AccountBookApplication.java** → 绿色运行按钮。

---

## 备选：只打开后端模块

1. **File → Open** → 选择 `e:\webwork\account-book-server\pom.xml`
2. 以 Maven 项目打开，等待索引完成

---

## 已打开成「普通文件夹」时的修复

### 1. 添加为 Maven 项目

- 在项目树中找到 **`account-book-server/pom.xml`**
- 右键 → **Add as Maven Project**（或 **+** → **Unlink/Maven** 后再 Link）
- 若有根目录 **`e:\webwork\pom.xml`**，也右键 **Add as Maven Project**

### 2. 手动标记源码目录（临时）

- 右键 **`account-book-server/src/main/java`** → **Mark Directory as** → **Sources Root**（蓝色文件夹）
- 右键 **`account-book-server/src/main/resources`** → **Mark Directory as** → **Resources Root**

### 3. 打开 Maven 工具窗口

- 菜单 **View → Tool Windows → Maven**
- 或右侧边栏点 **Maven** 标签
- 若没有：**File → Settings → Plugins**，搜索 **Maven**，确保已勾选启用

### 4. 配置本机 Maven（若依赖无法下载）

**File → Settings → Build, Execution, Deployment → Build Tools → Maven**

- **Maven home path**：选本机 Maven 安装目录（或使用 Bundled Maven 3.x）
- **User settings file**：一般为 `用户目录\.m2\settings.xml`（没有可留空）
- 点击 **Apply** 后，Maven 窗口点 **Reload All Maven Projects**（刷新图标）

---

## 运行后端

| 方式 | 操作 |
|------|------|
| IDEA | 打开 `AccountBookApplication.java` → Run |
| Maven 窗口 | `account-book-server` → Plugins → spring-boot → spring-boot:run |
| 终端 | `cd account-book-server` 后执行 `mvn spring-boot:run` |

---

## 仍没有 Maven？

1. 确认安装的是 **IntelliJ IDEA Ultimate** 或 **Community**（均自带 Maven 插件）
2. **File → Invalidate Caches → Invalidate and Restart**
3. 不要用「Open Folder」打开 `webwork` 却不加载 `pom.xml`；务必打开 **`pom.xml`** 或执行 **Add as Maven Project**

前端 `account-book-web` 是 Node 项目，不用 Maven；在终端 `cd account-book-web` 后 `npm run dev` 即可。
