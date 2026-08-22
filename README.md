# Campus Club Registration System｜校园社团活动报名管理系统

一款基于 Java Swing 与 MySQL 的校园社团活动报名管理系统。系统区分管理员与学生角色，覆盖活动发布、查询、报名、取消报名和统计等完整业务流程，适合作为 Java 桌面开发、JDBC 数据持久化与分层架构实践项目。

> 本仓库用于个人作品展示与招聘评估。源代码可阅读和运行，但未授予复制、修改、再发布或商业使用许可，详见 [COPYRIGHT.md](COPYRIGHT.md)。

## 功能概览

### 管理员

- 登录并查看活动、报名人数和剩余名额统计。
- 按关键词检索，按时间、报名人数或剩余名额排序。
- 发布、修改和删除活动。
- 删除活动时同步清理关联报名记录。

### 学生

- 注册、登录并浏览全部活动。
- 报名尚有名额的活动，避免重复报名和超额报名。
- 查看“我的报名”并取消报名。
- 通过搜索和排序快速定位活动。

## 运行预览

| 登录 | 管理员工作台 |
| --- | --- |
| ![登录界面](docs/images/login.png) | ![管理员工作台](docs/images/admin-dashboard.png) |

| 学生工作台 | 活动编辑 |
| --- | --- |
| ![学生工作台](docs/images/student-dashboard.png) | ![活动编辑](docs/images/activity-dialog.png) |

## 技术栈

- Java 17
- Java Swing / Nimbus Look and Feel
- MySQL 8
- JDBC / MySQL Connector/J
- Maven / Maven Wrapper
- BCrypt 密码哈希
- JUnit 5 / Mockito

## 项目结构

```text
campus-club-registration-system/
├─ .github/workflows/ci.yml       # GitHub Actions 编译与测试
├─ docs/
│  ├─ architecture.md             # 架构与业务说明
│  └─ images/                     # 脱敏后的运行截图
├─ scripts/verify-public-repo.ps1 # 公开仓库安全检查
├─ sql/campus_club_system.sql     # 建库、建表与演示数据
├─ src/main/java/com/campusclub/
│  ├─ dao/                        # JDBC 数据访问
│  ├─ entity/                     # 领域实体
│  ├─ exception/                  # 业务异常
│  ├─ service/                    # 验证与业务规则
│  ├─ ui/                         # Swing 界面
│  └─ utils/                      # 数据库、日志与密码工具
├─ src/main/resources/
├─ db.properties.example          # 数据库配置模板
└─ src/test/java/                 # 单元测试
```

## 本地运行

### 1. 环境要求

- JDK 17 或更高版本
- MySQL 8.x
- Windows、macOS 或 Linux 桌面环境

项目自带 Maven Wrapper，无需预先安装 Maven。

### 2. 初始化数据库

在 MySQL Workbench 或命令行中执行：

```sql
source sql/campus_club_system.sql;
```

也可以直接打开 `sql/campus_club_system.sql` 并运行全部语句。

> 注意：初始化脚本会删除并重建名为 `campus_club_system` 的数据库，请勿在其中保存正式数据。

### 3. 配置数据库连接

复制配置模板：

```powershell
Copy-Item db.properties.example db.properties
```

然后修改项目根目录的本地 `db.properties`：

```properties
db.url=jdbc:mysql://localhost:3306/campus_club_system?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
db.user=root
db.password=你的本机MySQL密码
```

`db.properties` 已被 `.gitignore` 排除，不会进入公开仓库。也可以改用环境变量 `DB_URL`、`DB_USER`、`DB_PASSWORD`。

### 4. 构建与测试

Windows：

```powershell
.\mvnw.cmd clean verify
```

macOS / Linux：

```bash
./mvnw clean verify
```

### 5. 启动应用

```powershell
java -jar target/campus-club-registration-system-1.0.0-all.jar
```

## 演示账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 学生 | `student` | `student123` |

初始化 SQL 仅保存以上密码的 BCrypt 哈希，不保存明文密码。

## 安全与可靠性

- 使用 BCrypt 对注册密码进行单向哈希。
- 使用 `PreparedStatement` 防止 SQL 注入。
- 数据库密码仅保存在本地配置或环境变量中。
- 报名流程通过数据库事务和行锁避免并发超额报名。
- 用户、活动与报名关系由主键、唯一约束和外键约束保证。
- 活动容量不能低于当前已报名人数。
- 运行异常写入本地 `logs/error.log`，日志目录不进入仓库。

## 自动化验证

- `mvn verify`：运行密码、登录注册和报名规则单元测试。
- `scripts/verify-public-repo.ps1`：检查必需文件、敏感配置、编译产物和明文密码风险。
- GitHub Actions：每次推送自动使用 JDK 17 执行 Maven 测试。

## 设计说明与局限

系统采用 Entity → DAO → Service → UI 的分层结构，详细流程见 [docs/architecture.md](docs/architecture.md)。

当前版本定位为课程与求职展示项目：

- 使用 Swing 桌面界面，不提供浏览器或移动端入口。
- 使用单机 MySQL，不包含云端部署和多租户能力。
- 权限分为管理员和学生两类，未实现更细粒度授权。

## 作者

862OvO｜数据科学与大数据技术
