CREATE TABLE IF NOT EXISTS user_account (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  student_id VARCHAR(32) NOT NULL UNIQUE,
  phone VARCHAR(20),
  email VARCHAR(120),
  password_hash VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS notice (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  campus VARCHAR(80),
  category VARCHAR(40),
  title VARCHAR(255),
  content VARCHAR(1000),
  date DATE
);

CREATE TABLE IF NOT EXISTS timetable_entry (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  student_id VARCHAR(32),
  class_name VARCHAR(80),
  week_day VARCHAR(20),
  course_time VARCHAR(40),
  course VARCHAR(120),
  room VARCHAR(120),
  teacher VARCHAR(80)
);

CREATE TABLE IF NOT EXISTS lost_item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(120),
  location VARCHAR(180),
  description VARCHAR(1000),
  image_url VARCHAR(255),
  created_at TIMESTAMP
);

INSERT IGNORE INTO user_account (id, student_id, phone, email, password_hash)
VALUES (1, '20230101', '13800138000', 'student@example.com', '$2a$10$vgBv75UXDsTSLYzQx/.4QOqEF3O2uiQ2iqIi3/iu/kHrHC/q/j99G');

INSERT IGNORE INTO notice (id, campus, category, title, content, date)
VALUES
  (1, '主校区', '教务', '关于 2026 年春季学期期末考试安排的通知', '请各学院按教务系统安排完成考试确认，学生可在个人中心查看具体考场。', '2026-05-20'),
  (2, '主校区', '服务', '图书馆延长开放时间', '期末复习周期间，图书馆主馆开放时间延长至 23:00。', '2026-05-18'),
  (3, '主校区', '信息化', '校园网络维护公告', '5 月 26 日 00:00 至 02:00 校园网将进行维护，期间可能短暂中断。', '2026-05-16'),
  (4, '主校区', '学工', '毕业生离校手续线上办理提醒', '毕业生可通过校园服务门户提交离校审核材料，实时查看办理进度。', '2026-05-12');

INSERT IGNORE INTO timetable_entry (id, student_id, class_name, week_day, course_time, course, room, teacher)
VALUES
  (1, '20230101', '软件工程 2301', '周一', '08:20 - 10:00', 'Web 前端开发', '教学楼 B201', '陈老师'),
  (2, '20230101', '软件工程 2301', '周二', '10:10 - 11:50', '移动应用开发', '教学楼 A302', '刘老师'),
  (3, '20230101', '软件工程 2301', '周三', '14:00 - 15:40', '数据库原理', '实验楼 502', '王老师'),
  (4, '20230101', '软件工程 2301', '周五', '15:50 - 17:30', '软件工程实践', '创新中心 203', '李老师'),
  (5, '20230201', '物联网 2302', '周一', '10:10 - 11:50', '传感器技术', '实验楼 301', '赵老师'),
  (6, '20230301', '数字媒体 2303', '周四', '14:00 - 15:40', '交互设计', '艺术楼 204', '孙老师');

INSERT IGNORE INTO lost_item (id, title, location, description, image_url, created_at)
VALUES
  (1, '黑色雨伞', '二号食堂门口', '伞柄处有银色挂绳，5 月 22 日中午拾到。', '', '2026-05-22 12:30:00'),
  (2, '蓝色校园卡套', '图书馆三楼自习区', '内有校园卡和一张公交卡，请凭学号后四位认领。', '', '2026-05-21 16:20:00');
