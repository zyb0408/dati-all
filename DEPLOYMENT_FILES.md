# Docker 部署所需文件清单

## 根目录文件
1. docker-compose.yml                 # Docker 服务编排配置
2. mysql-config.cnf                  # MySQL 字符集配置
3. build-quick.sh                    # 快速构建脚本（可选）

## backend/ 目录
1. Dockerfile                        # 后端 Docker 构建配置
2. .dockerignore                     # 后端 Docker 忽略文件配置
3. pom.xml                           # Maven 项目配置
4. mvnw                              # Maven 包装器脚本
5. mvnw.cmd                          # Maven 包装器脚本（Windows）
6. settings.xml                      # Maven 阿里云镜像配置
7. .mvn/ 目录                        # Maven 包装器配置
   - wrapper/
     - maven-wrapper.properties     # Maven 包装器属性
8. src/ 目录                         # 源代码目录
   - main/
     - java/                        # Java 源代码
     - resources/                   # 资源文件

## frontend/ 目录
1. Dockerfile                        # 前端 Docker 构建配置
2. nginx.conf                        # Nginx 配置文件
3. package.json                      # Node.js 依赖配置
4. package-lock.json                 # Node.js 依赖锁定文件
5. index.html                        # HTML 入口文件
6. vite.config.js                    # Vite 构建配置
7. src/ 目录                         # 前端源代码目录
   - components/                    # Vue 组件
   - views/                         # 页面视图
   - router/                        # 路由配置
   - services/                      # API 服务
   - store/                         # 状态管理
   - utils/                         # 工具函数
   - App.vue                        # 根组件
   - main.js                        # 入口文件
   - style.css                      # 全局样式

## init-scripts/ 目录
1. 01-create-database.sql            # 创建数据库脚本
2. 02-create-tables.sql              # 创建表结构脚本
3. 03-insert-sample-data.sql         # 插入示例数据脚本