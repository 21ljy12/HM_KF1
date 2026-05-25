# 校园智慧服务 Web 端门户

校园智慧服务 Web 端门户包含前端页面、后端服务和容器化运行配置。

## 功能说明

- 用户登录 / 注册：学号、手机号、邮箱、密码表单校验。
- 校园通知公告：展示最新公告，并提供滚动提醒。
- 课表查询：按学号和班级动态请求后端课程列表。
- 校园地图导航：移动端适配的校园地图示意容器，支持地点切换和路线提示。
- 失物招领：发布失物信息，支持图片上传即时预览，并提交到后端文件上传接口。

## 后端接口

- `POST /api/auth/login`
- `GET /api/notice?campus=主校区`
- `GET /api/timetable?studentId=20230101`
- `GET /api/timetable?className=软件工程 2301`
- `GET /api/lost-item`
- `POST /api/lost-item`，`multipart/form-data`，含图片上传

## 运行方式

### Docker 方式

```bash
cd docker
docker compose up --build
```

访问：

```text
前端：http://127.0.0.1:8080/
后端：http://127.0.0.1:8081
接口文档：http://127.0.0.1:8081/swagger-ui.html
```

### 本地方式

先启动后端：

```bash
cd backend
mvn spring-boot:run
```

后端地址：

```text
http://127.0.0.1:8081
```

接口文档：

```text
http://127.0.0.1:8081/swagger-ui.html
```

默认账号：

```text
学号：20230101
密码：123456
```

初始化测试数据：

```text
账号：
- 20230101 / 123456

班级：
- 软件工程 2301
- 物联网 2302
- 数字媒体 2303

课表查询：
- 学号：20230101，班级：软件工程 2301
- 学号：20230201，班级：物联网 2302
- 学号：20230301，班级：数字媒体 2303

通知数据：
- 关于 2026 年春季学期期末考试安排的通知
- 图书馆延长开放时间
- 校园网络维护公告
- 毕业生离校手续线上办理提醒

失物招领：
- 黑色雨伞，二号食堂门口
- 蓝色校园卡套，图书馆三楼自习区
```

再启动前端：

```bash
cd frontend
python3 -m http.server 8080
```

访问：

```bash
http://127.0.0.1:8080/
```

如果需要切换 MySQL，创建数据库 `campus_portal` 后使用：

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

## 目录结构

```text
.
├── frontend/
│   ├── index.html
│   ├── css/
│   │   └── styles.css
│   ├── js/
│   │   └── app.js
│   └── assets/
│       └── lost-placeholder.svg
├── backend/
│   ├── pom.xml
│   └── src/main/
│       └── resources/
│           └── init.sql
├── docker/
│   ├── docker-compose.yml
│   └── nginx.conf
```
