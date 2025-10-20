# 答题系统 (Dati System)

一个基于Spring Boot的答题系统，提供题目管理、答题练习、成绩记录等功能。

## 技术栈

- **后端框架**: Spring Boot 3.5.6
- **安全框架**: Spring Security
- **持久层框架**: MyBatis-Plus 3.5.5
- **数据库**: MySQL
- **API文档**: SpringDoc OpenAPI (Swagger UI)
- **构建工具**: Maven
- **Java版本**: Java 17

## 项目结构

```
src/
├── main/
│   ├── java/com/question/dati/
│   │   ├── config/           # 配置类
│   │   ├── controller/       # 控制器层
│   │   ├── entity/           # 实体类
│   │   ├── mapper/           # 数据访问层
│   │   ├── response/         # 统一响应封装
│   │   ├── service/          # 业务逻辑层
│   │   └── DatiApplication.java  # 启动类
│   └── resources/            # 资源文件
└── test/                     # 测试代码
```

## 数据库设计

系统包含以下四张主要数据表：

1. **用户表 (user)** - 存储用户信息
2. **学科分类表 (subject)** - 存储学科信息
3. **题目表 (question)** - 存储题目信息
4. **答题记录表 (answer_record)** - 存储用户答题记录

详细的表结构请参考 [ddl.sql](src/ddl.sql) 文件。

## 功能模块

### 1. 用户管理
- 用户登录认证
- 管理员权限控制

### 2. 题目管理
- 随机抽题
- 按学科筛选题目
- 按难度筛选题目
- 题目增删改查

### 3. 学科管理
- 学科分类管理

### 4. 答题记录
- 记录用户答题情况
- 成绩统计

## API文档

项目集成了Swagger UI，启动项目后可通过以下地址访问API文档：

```
http://localhost:8082/swagger-ui.html
```

## 快速开始

### 环境要求

- Java 17+
- Maven 3.6+
- MySQL 8.0+

### 构建和运行

1. 克隆项目到本地
```bash
git clone <项目地址>
```

2. 创建数据库并执行 [ddl.sql](src/ddl.sql) 中的建表语句

3. 修改 `application.yaml` 配置文件中的数据库连接信息

4. 编译项目
```bash
mvn clean compile
```

5. 运行项目
```bash
mvn spring-boot:run
```

6. 访问API文档
```
http://localhost:8082/swagger-ui.html
```

## 安全配置

- 使用Spring Security进行安全控制
- 管理员接口需要ADMIN角色才能访问
- 普通用户接口需要认证后访问

## 开发规范

- 使用Lombok简化Java代码
- 使用MyBatis-Plus提高数据访问效率
- 使用统一的响应格式封装API返回结果
- 遵循RESTful API设计规范

## 许可证

本项目仅供学习和参考使用。