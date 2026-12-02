# tlias 智能学习辅助系统

一个基于 Vue 3 与 Spring Boot 的前后端分离教育培训管理系统，主要用于管理部门、员工、班级、学员以及相关统计数据。项目包含前端管理界面、Spring Boot REST API、JWT 登录认证、MySQL 数据持久化、阿里云 OSS 文件上传和操作日志记录。

## 功能模块

| 模块 | 主要功能 |
|---|---|
| 登录认证 | 用户登录、JWT 签发、登录状态保存、退出登录 |
| 首页概览 | 部门、员工、班级和学员数据概览 |
| 部门管理 | 部门列表、新增、修改、删除 |
| 员工管理 | 分页查询、条件筛选、新增、修改、删除、批量删除 |
| 员工工作经历 | 新增和修改员工时维护多条工作经历 |
| 头像上传 | 将员工头像上传至阿里云 OSS |
| 班级管理 | 班级列表、新增、修改、删除、班主任关联 |
| 学员管理 | 分页查询、条件筛选、新增、修改、删除、批量删除 |
| 数据统计 | 员工职位、员工性别、班级人数和学员学历统计 |
| 操作日志 | 通过 AOP 记录新增、修改、删除等操作 |
| 权限校验 | 使用 JWT 拦截器保护业务接口 |

## 技术栈

### 前端

| 技术 | 用途 |
|---|---|
| Vue 3 | 页面与应用状态 |
| Vue Router | 页面路由和登录拦截 |
| Pinia | 登录用户状态管理 |
| Vite | 开发服务器和项目构建 |
| Fetch API | HTTP 请求封装 |
| CSS | 管理后台页面样式与布局 |
| 自定义 Vue 组件 | 柱状图、环形图、弹窗、分页、消息提示 |

项目要求 Node.js `^22.18.0` 或 `>=24.12.0`。

### 后端

| 技术 | 用途 |
|---|---|
| Java 17 | 后端开发语言 |
| Spring Boot 4.0.8 | Web 应用基础框架 |
| Spring MVC | REST API |
| MyBatis | SQL 映射与数据访问 |
| MySQL | 业务数据存储 |
| PageHelper | 分页查询 |
| Lombok | 简化实体类代码 |
| Spring AOP | 操作日志记录 |
| JJWT 0.12.7 | JWT 生成与校验 |
| 阿里云 OSS SDK V2 | 文件对象存储 |
| Maven | 构建与依赖管理 |

## 项目结构

```text
tlias-learning-assistant/
├── README.md
├── .gitignore
├── vue-tlias-management/                   # Vue 3 前端
│   ├── public/
│   ├── src/
│   │   ├── api/                            # HTTP 请求和接口封装
│   │   ├── components/                     # 图表、弹窗、分页等组件
│   │   ├── layouts/                        # 后台整体布局
│   │   ├── router/                         # 前端路由
│   │   ├── stores/                         # Pinia 状态
│   │   ├── utils/                          # 格式化和本地存储工具
│   │   └── views/                          # 业务页面
│   ├── package.json
│   └── vite.config.js
└── web-ai-project02/
    └── tlias-web-management/               # Spring Boot 后端
        ├── src/main/java/org/example/
        │   ├── anno/                       # 自定义注解
        │   ├── aspect/                     # AOP 操作日志
        │   ├── config/                     # Web 配置
        │   ├── controller/                 # REST 控制器
        │   ├── exception/                  # 全局异常处理
        │   ├── interceptor/                # JWT 拦截器
        │   ├── mapper/                     # MyBatis Mapper
        │   ├── pojo/                       # 请求与响应实体
        │   ├── service/                    # 业务接口与实现
        │   └── utils/                      # OSS 和 JWT 工具
        ├── src/main/resources/
        └── pom.xml
```

## 系统架构

```text
浏览器
  │
  ▼
Vue 3 前端（默认 5173 端口）
  │  /api/** 反向代理
  ▼
Spring Boot 后端（默认 8080 端口）
  ├── JWT 登录认证
  ├── 部门、员工、班级、学员业务
  ├── 数据统计
  ├── 操作日志
  ├── MySQL
  └── 阿里云 OSS
```

前端默认将 `/api/**` 转发到 `http://localhost:8080/**`，并在代理过程中移除 `/api` 前缀。

## 本地运行

### 1. 环境要求

请先安装：

- JDK 17
- Maven 3.9 或兼容版本
- Node.js 22.18+ 或 24.12+
- MySQL 8.x
- Git
- 阿里云 OSS 账号，仅头像上传功能需要使用

### 2. 数据库准备

后端使用 MyBatis 直接访问 MySQL，项目中未包含自动建库和初始化数据脚本。

根据现有代码，数据库至少需要以下业务表：

```text
dept             部门
emp              员工
emp_expr         员工工作经历
clazz            班级
student          学员
operate_log      操作日志
```

执行后端前，请先创建数据库和表，并准备测试数据。

### 3. 配置后端

后端实际配置文件位置：

```text
web-ai-project02/tlias-web-management/src/main/resources/application.yml
```

该文件可能包含数据库密码和 OSS 密钥，默认不应提交到 GitHub。

本地配置可参考：

```yaml
server:
  port: 8080

spring:
  application:
    name: tlias-web-management

  datasource:
    url: jdbc:mysql://localhost:3306/<database_name>?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 100MB

mybatis:
  configuration:
    map-underscore-to-camel-case: true

aliyun:
  oss:
    endpoint: ${OSS_ENDPOINT}
    region: ${OSS_REGION}
    bucket-name: ${OSS_BUCKET_NAME}
    access-key-id: ${OSS_ACCESS_KEY_ID}
    access-key-secret: ${OSS_ACCESS_KEY_SECRET}
```

请不要把真实的数据库密码、AccessKey ID 或 AccessKey Secret 提交到公开仓库。

### 4. 安装自定义 OSS Starter

后端 `pom.xml` 依赖以下本地自定义模块：

```text
com.aliyun.oss:aliyun-oss-spring-boot-autoconfigure:0.0.1-SNAPSHOT
com.aliyun.oss:aliyun-oss-spring-boot-starter:0.0.1-SNAPSHOT
```

如果本地 Maven 仓库尚未安装它们，需要在完整开发目录中依次构建：

```bash
cd web-ai-project02/aliyun-oss-spring-boot-autoconfigure
mvn clean install

cd ../aliyun-oss-spring-boot-starter
mvn clean install
```

如果在 GitHub 上只发布 `tlias-web-management`，其他开发者克隆仓库后将无法直接构建后端。正式发布时应同时上传这两个自定义模块，或将其发布到 Maven 仓库。

### 5. 启动后端

```bash
cd web-ai-project02/tlias-web-management
mvn spring-boot:run
```

后端默认地址：

```text
http://localhost:8080
```

### 6. 启动前端

```bash
cd vue-tlias-management
npm install
npm run dev
```

浏览器打开：

```text
http://127.0.0.1:5173
```

前端启动前需要确保后端已经在 `8080` 端口运行。

## 前端构建与检查

```bash
cd vue-tlias-management

# 代码检查
npm run lint

# 生产构建
npm run build

# 本地预览构建结果
npm run preview
```

生产构建结果默认输出到 `dist/`。

## 后端构建

```bash
cd web-ai-project02/tlias-web-management
mvn clean package
```

构建成功后在 `target/` 中生成可执行 JAR。

## API 约定

### 统一响应格式

```json
{
  "code": 1,
  "msg": "success",
  "data": {}
}
```

- `code = 1`：请求成功
- `code = 0`：业务处理失败
- `msg`：提示信息
- `data`：业务数据

### 登录认证

登录接口：

```http
POST /login
Content-Type: application/json
```

登录成功后返回 JWT。除登录接口和允许公开的静态资源外，其他业务接口需要携带：

```http
Authorization: Bearer <token>
```

JWT 默认有效期为 12 小时。令牌无效或过期时，后端返回 HTTP 401。

## 主要接口

| 模块 | 方法与路径 | 功能 |
|---|---|---|
| 登录 | `POST /login` | 用户登录并返回 JWT |
| 部门 | `GET /depts` | 查询部门列表 |
| 部门 | `GET /depts/{id}` | 查询单个部门 |
| 部门 | `POST /depts` | 新增部门 |
| 部门 | `PUT /depts` | 修改部门 |
| 部门 | `DELETE /depts?id=1` | 删除部门 |
| 员工 | `GET /emps` | 分页和条件查询员工 |
| 员工 | `GET /emps/{id}` | 查询员工详情和工作经历 |
| 员工 | `POST /emps` | 新增员工 |
| 员工 | `PUT /emps` | 修改员工 |
| 员工 | `DELETE /emps?ids=1,2` | 单个或批量删除员工 |
| 班级 | `GET /clazzs` | 查询班级列表 |
| 班级 | `GET /clazzs/{id}` | 查询班级详情 |
| 班级 | `POST /clazzs` | 新增班级 |
| 班级 | `PUT /clazzs` | 修改班级 |
| 班级 | `DELETE /clazzs?id=1` | 删除班级 |
| 学员 | `GET /students` | 分页和条件查询学员 |
| 学员 | `GET /students/{id}` | 查询学员详情 |
| 学员 | `POST /students` | 新增学员 |
| 学员 | `PUT /students` | 修改学员 |
| 学员 | `DELETE /students?ids=1,2` | 单个或批量删除学员 |
| 文件 | `POST /upload` | 上传头像到阿里云 OSS |
| 统计 | `GET /report/empJobData` | 统计员工职位人数 |
| 统计 | `GET /report/empGenderData` | 统计员工性别 |
| 统计 | `GET /report/studentCountData` | 统计各班级学员人数 |
| 统计 | `GET /report/studentDegreeData` | 统计学员学历 |

员工和学员分页接口支持 `page`、`pageSize` 等参数。员工查询还支持姓名、性别和入职日期范围；学员查询支持姓名、性别、班级和毕业日期范围。

## 关键实现

### 登录与权限控制

1. 用户提交用户名和密码。
2. 后端查询员工信息并生成 JWT。
3. 前端把 JWT 保存到本地并添加到请求头。
4. `TokenInterceptor` 校验 JWT 签名和有效期。
5. 认证失败时统一返回 HTTP 401。

### 员工与工作经历

员工和工作经历分别存放在 `emp` 和 `emp_expr` 表中。新增、修改和删除员工时，后端使用事务维护两张表的数据一致性。

### 文件上传

前端以 `multipart/form-data` 上传文件，字段名为 `file`。后端通过阿里云 OSS SDK V2 上传文件，并按年月和随机文件名生成对象路径。

单个文件大小限制为 10 MB，单次请求大小限制为 100 MB。

### 操作日志

业务方法使用自定义 `@Log` 注解标记，`OperateLogAspect` 自动记录：

- 操作员工 ID
- 操作时间
- 类名和方法名
- 请求参数
- 返回结果
- 执行耗时

### 数据统计

统计功能通过 MyBatis 聚合查询完成，前端使用自定义柱状图和环形图组件展示结果。

## 当前限制

1. 项目未提供数据库建表 SQL 和初始数据脚本。
2. 修改密码页面目前只有前端交互，后端没有对应的修改密码接口。
3. 前端已预留学员违纪处理请求，但后端尚未实现 `/students/violation` 接口。
4. 当前 JWT 签名密钥直接写在源码中，正式部署前应改为环境变量或安全配置中心，并更换现有密钥。
5. 当前系统只有登录认证，没有角色和细粒度权限控制。
6. OSS 上传返回对象 URL；如果 Bucket 为私有读，需要改用临时签名 URL。
7. 后端依赖本地自定义 OSS Starter，单独上传 `tlias-web-management` 不能保证在全新环境中直接构建。

## 开发注意事项

以下文件不应提交到 Git：

```text
AccessKey.txt
application.yml
.env
.env.*
node_modules/
dist/
target/
logs/
.idea/
.vscode/
```

提交前建议执行：

```bash
git status
git diff --cached --name-only
```

确认数据库密码、OSS AccessKey、JWT 密钥和本地日志没有出现在提交列表中。

## 许可证

本项目暂未声明开源许可证。
