SET NAMES utf8mb4;

DROP DATABASE IF EXISTS campus_club_system;

CREATE DATABASE campus_club_system
DEFAULT CHARACTER SET utf8mb4
DEFAULT COLLATE utf8mb4_unicode_ci;

USE campus_club_system;

CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(60) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    role ENUM('admin', 'student') NOT NULL DEFAULT 'student',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS activities (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    club_name VARCHAR(100) NOT NULL,
    activity_time DATETIME NOT NULL,
    location VARCHAR(100) NOT NULL,
    max_count INT UNSIGNED NOT NULL,
    description VARCHAR(500),
    create_user_id INT,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_activity_max_count CHECK (max_count > 0),
    CONSTRAINT fk_activity_creator FOREIGN KEY (create_user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS registrations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    activity_id INT NOT NULL,
    register_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT '已报名',
    CONSTRAINT fk_registration_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_registration_activity FOREIGN KEY (activity_id) REFERENCES activities(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_activity (user_id, activity_id)
);

INSERT INTO users (username, password_hash, real_name, role)
VALUES
('admin', '$2a$10$hZbQ/yV/jcs6NUGv2H8.R.NwjfBKb1v/qB3pDo7VwzM.DyCYVPlnq', '演示管理员', 'admin'),
('student', '$2a$10$52JfTw9820iVvg..bWYeLeSxtIhUOt1EKgVXA9VXVb80EE0uIXx6.', '演示学生', 'student');

INSERT INTO activities (title, club_name, activity_time, location, max_count, description, create_user_id)
SELECT '校园篮球友谊赛', '篮球社', DATE_ADD(CURRENT_DATE, INTERVAL 14 DAY) + INTERVAL 19 HOUR,
       '东区篮球场', 20, '面向全校学生开放，欢迎组队报名。', u.id
FROM users u
WHERE u.username = 'admin';

INSERT INTO activities (title, club_name, activity_time, location, max_count, description, create_user_id)
SELECT '摄影基础工作坊', '摄影协会', DATE_ADD(CURRENT_DATE, INTERVAL 21 DAY) + INTERVAL 14 HOUR,
       '大学生活动中心 203', 30, '从构图与用光入门，需自备手机或相机。', u.id
FROM users u
WHERE u.username = 'admin';

INSERT INTO activities (title, club_name, activity_time, location, max_count, description, create_user_id)
SELECT '程序设计交流夜', '计算机协会', DATE_ADD(CURRENT_DATE, INTERVAL 28 DAY) + INTERVAL 18 HOUR,
       '信息楼 305', 40, '分享课程项目与开发经验，面向全校学生。', u.id
FROM users u
WHERE u.username = 'admin';
