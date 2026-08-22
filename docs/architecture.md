# 架构与业务流程

## 分层结构

```text
Swing UI
  │  接收输入、显示列表与提示
  ▼
Service
  │  参数校验、角色权限与业务规则
  ▼
DAO
  │  PreparedStatement、事务与结果映射
  ▼
MySQL
```

- `entity`：承载用户和活动数据。
- `dao`：封装 JDBC 查询、写入与事务。
- `service`：处理登录注册、权限、容量和报名规则。
- `ui`：管理员和学生使用的 Swing 界面。
- `utils`：数据库配置、BCrypt 密码和本地日志。

## 登录流程

1. 根据用户名查询用户及其 `password_hash`。
2. 使用 BCrypt 校验输入密码，不在 SQL 中比较明文密码。
3. 登录成功后根据 `role` 展示管理员或学生功能。

## 报名流程

1. Service 确认当前用户为学生。
2. DAO 开启事务并使用 `SELECT ... FOR UPDATE` 锁定活动记录。
3. 在同一事务内检查活动是否存在、是否重复报名以及剩余名额。
4. 通过检查后写入报名记录并提交事务；异常时回滚。

该流程避免多个学生同时报名最后一个名额时产生超额记录。

## 数据模型

- `users`：账号、BCrypt 密码哈希、姓名和角色。
- `activities`：活动内容、时间、容量和创建者。
- `registrations`：学生与活动之间的唯一报名关系。

`registrations` 对 `(user_id, activity_id)` 设置唯一约束；用户或活动删除时，关联报名通过外键级联清理。
