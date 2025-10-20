# 答题系统

这是一个基于Spring Boot和Vue.js的答题系统，支持多租户模式，每个用户可以创建和管理自己的学科和题目。

## 项目结构

- `backend/` - 后端Spring Boot项目
- `frontend/` - 前端Vue.js项目
- `init-scripts/` - 数据库初始化脚本
- `backup.sh` - 数据库备份和恢复脚本

## 技术栈

### 后端
- Spring Boot 2.7+
- MyBatis Plus
- MySQL 8.0
- Spring Security
- Maven

### 前端
- Vue 3
- Vite
- Axios
- Element Plus

## 快速开始

### 开发环境

1. 确保已安装以下软件：
   - JDK 17+
   - Node.js 16+
   - MySQL 8.0+
   - Maven 3.8+

2. 导入数据库结构：
   ```sql
   CREATE DATABASE answer_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

3. 修改后端配置文件 `backend/src/main/resources/application.yaml` 中的数据库连接信息

4. 启动后端服务：
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```

5. 安装前端依赖并启动：
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

### Docker部署

1. 构建并启动所有服务：
   ```bash
   docker-compose up -d
   ```

2. 访问应用：
   - 前端: http://localhost
   - 后端API: http://localhost:8082
   - 数据库: mysql://localhost:3306

## 数据库初始化

数据库初始化脚本位于 `init-scripts/` 目录中：
- `01-create-database.sql` - 创建数据库
- `02-create-tables.sql` - 创建表结构
- `03-insert-sample-data.sql` - 插入示例数据

## 数据库备份和恢复

项目提供了一个便捷的备份脚本 `backup.sh`：

### 备份数据库
```bash
# 创建数据库备份
./backup.sh backup
```

### 恢复数据库
```bash
# 恢复数据库（需要指定备份文件）
./backup.sh restore ./backups/dati_backup_20231011_120000.sql
```

### 查看备份文件
```bash
# 列出所有备份文件
./backup.sh list
```

## 用户说明

系统包含以下默认用户：
- 管理员: admin / admin_password
- 普通用户: user1 / user1_password, user2 / user2_password

## 许可证

本项目仅供学习和参考使用。