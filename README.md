# 学生管理系统

这是一个可以在本地运行的学生管理系统，适合作为课程练习或实习简历项目。系统包含登录、学生信息的增加 / 查询 / 修改 / 删除、分页、按条件搜索，以及按班级统计人数。

本仓库中的代码和文档由开发辅助工具生成，便于你对照学习。面试时请按自己的理解讲解，不要说成是独立从零完成的全部内容。

## 功能说明

- 登录后才能进入学生页面和调用学生接口。未登录访问会被拦截。
- 学生信息支持新增、查看、修改、删除。
- 列表支持分页。
- 支持按学号、姓名、班级进行模糊搜索，三个条件可以单独使用，也可以组合使用。
- 管理员 `admin` 可以删除学生；普通用户 `user` 可以查看、新增、修改，但不能删除。
- 新增和修改时会校验必填项、学号唯一、手机号格式。
- 页面顶部显示各班级人数。

## 技术栈

| 部分 | 技术 |
| --- | --- |
| 后端 | Java 21、Spring Boot 3.4、Spring Security、Spring Data JPA、JWT |
| 前端 | Vue 3、Vite、Vue Router、Axios、Element Plus |
| 数据库 | MySQL 8 |
| 构建 | 后端使用 Maven Wrapper（`mvnw` / `mvnw.cmd`），前端使用 npm |

不需要在电脑上额外全局安装 Maven。需要提前安装：

- JDK 21
- Node.js（建议 18 或更高版本，自带 npm）
- MySQL 8

## 目录结构

```
.
├── README.md                 本说明
├── 项目讲解.md               面试前学习用的讲解文档
├── sql/init.sql              创建数据库、数据表和示例数据
├── backend/                  Spring Boot 后端
│   ├── mvnw.cmd              Windows 下启动后端
│   ├── pom.xml
│   └── src/main/resources/application.yml
└── frontend/                 Vue 3 前端
    ├── package.json
    └── src/
```

## 1. 创建数据库

先确认 MySQL 服务已经启动。然后在项目根目录执行下面的命令。`-p` 后面不要加空格以外的内容，回车后再输入 MySQL 密码。

Windows 命令提示符或 PowerShell：

```bat
mysql -u root -p < sql\init.sql
```

如果提示 `mysql` 不是内部或外部命令，说明 MySQL 的 `bin` 目录还没有加入 PATH。可以改用完整路径，例如：

```bat
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p < sql\init.sql
```

脚本会创建数据库 `student_db`，创建 `sys_user` 和 `student` 两张表，并写入默认账号和 15 条示例学生数据。

也可以打开 MySQL Workbench 或 Navicat，执行 `sql/init.sql` 里的全部 SQL。

## 2. 配置 MySQL 用户名和密码

打开 `backend/src/main/resources/application.yml`，找到下面两行，改成你自己的 MySQL 账号：

```yaml
username: root
password: 123456
```

例如你的密码是 `abc123`，就把 `password` 改成 `abc123`。改完后保存。

默认连接地址是 `localhost:3306`，数据库名是 `student_db`。如果你的 MySQL 端口不是 3306，需要同时修改 `url` 里的端口。

## 3. 启动后端

打开一个新的终端，进入后端目录后执行：

```bat
cd backend
mvnw.cmd spring-boot:run
```

第一次运行会自动下载 Maven 和依赖，需要能访问网络，可能要等几分钟。看到类似 `Started StudentManagementApplication` 就表示后端已经在 `http://localhost:8080` 启动成功。

这个窗口不要关闭。

## 4. 启动前端

再打开一个新的终端，进入前端目录后执行：

```bat
cd frontend
npm install
npm run dev
```

看到本地地址后，用浏览器打开：

```
http://localhost:5173
```

前端会把 `/api` 开头的请求转发到后端的 8080 端口，所以后端必须先启动。

## 默认登录账号

| 用户名 | 密码 | 角色 | 权限 |
| --- | --- | --- | --- |
| admin | admin123 | 管理员 | 可以新增、查询、修改、删除学生 |
| user | user123 | 普通用户 | 可以新增、查询、修改学生，不能删除 |

密码在数据库中保存的是 BCrypt 哈希，不是明文。

## 常见问题

- 后端启动失败，日志里有 `Access denied for user`：`application.yml` 里的用户名或密码和 MySQL 不一致。
- 后端启动失败，日志里有 `Unknown database 'student_db'`：还没有执行 `sql/init.sql`。
- 前端能打开但登录失败或列表空白：后端没有启动，或 8080 端口被占用。
- `mvnw.cmd` 无法运行：先在终端执行 `java -version`，确认 JDK 21 已安装并且 `JAVA_HOME` 配置正确。
- `npm install` 失败：确认已安装 Node.js，并且当前网络可以访问 npm 仓库。

更完整的运行问题和排查步骤见 `项目讲解.md`。
