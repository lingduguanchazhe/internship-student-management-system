-- 学生管理系统初始化脚本
-- 用法（Windows 命令提示符或 PowerShell）：
--   mysql -u root -p < sql/init.sql
-- 如果提示找不到 mysql，请把 MySQL 的 bin 目录加入 PATH，或使用完整路径。

CREATE DATABASE IF NOT EXISTS student_db
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE student_db;

DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS sys_user;

-- 系统用户表：登录账号。密码只保存 BCrypt 哈希，不保存明文。
CREATE TABLE sys_user (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  username    VARCHAR(50)  NOT NULL COMMENT '登录名',
  password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
  role        VARCHAR(20)  NOT NULL COMMENT '角色：ADMIN 或 USER',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_sys_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户';

-- 学生表：学号唯一，便于按学号精确查找，也避免重复录入。
CREATE TABLE student (
  id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  student_no  VARCHAR(20)  NOT NULL COMMENT '学号',
  name        VARCHAR(50)  NOT NULL COMMENT '姓名',
  gender      VARCHAR(10)  NOT NULL COMMENT '性别：男或女',
  class_name  VARCHAR(50)  NOT NULL COMMENT '班级',
  phone       VARCHAR(20)           DEFAULT NULL COMMENT '手机号',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_student_student_no (student_no),
  KEY idx_student_name (name),
  KEY idx_student_class_name (class_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生';

-- 默认账号（密码均为 BCrypt 哈希）：
--   admin / admin123   管理员，可以增删改查
--   user  / user123    普通用户，可以查看、新增、修改，不能删除
INSERT INTO sys_user (username, password, role) VALUES
('admin', '$2y$10$iUeB.r2ugWzHxcVp.ijBU.15IZsLSH2snRZXjZw/hH5cuUItsCzyi', 'ADMIN'),
('user',  '$2y$10$wgSTtjO/GgMXTiA3iDKM2OVCDVMFP983s/Cy603cTUT9QbQSISDI6', 'USER');

-- 示例学生数据，方便演示分页和按班级统计。共 15 条，默认每页 10 条时会出现第 2 页。
INSERT INTO student (student_no, name, gender, class_name, phone) VALUES
('20230001', '张三', '男', '计科2301', '13800000001'),
('20230002', '李四', '女', '计科2301', '13800000002'),
('20230003', '王五', '男', '计科2301', '13800000003'),
('20230004', '赵六', '女', '计科2301', '13800000004'),
('20230005', '钱七', '男', '计科2302', '13800000005'),
('20230006', '孙八', '女', '计科2302', '13800000006'),
('20230007', '周九', '男', '计科2302', '13800000007'),
('20230008', '吴十', '女', '计科2302', '13800000008'),
('20230009', '郑十一', '男', '软件2301', '13800000009'),
('20230010', '王小明', '男', '软件2301', '13800000010'),
('20230011', '陈小红', '女', '软件2301', '13800000011'),
('20230012', '刘洋', '男', '软件2301', '13800000012'),
('20230013', '黄丽', '女', '计科2301', '13800000013'),
('20230014', '林峰', '男', '计科2302', '13800000014'),
('20230015', '何静', '女', '软件2301', '13800000015');
