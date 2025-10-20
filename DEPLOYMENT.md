# 应用部署指南

## 部署方式选择

本项目支持两种部署方式：

### 1. 开发环境部署（本地构建）
使用 [docker-compose.yml](file:///Users/huaihe/Desktop/code/java/dati/docker-compose.yml) 文件，会在部署时本地构建镜像。

```bash
docker-compose up -d
```

### 2. 生产环境部署（使用预构建镜像）
使用 [docker-compose.prod.yml](file:///Users/huaihe/Desktop/code/java/dati/docker-compose.prod.yml) 文件，直接拉取预构建的镜像。

```bash
docker-compose -f docker-compose.prod.yml up -d
```

## 镜像构建与推送流程

### 1. 构建镜像
```bash
# 构建带版本号的镜像
./build-with-version.sh
```

### 2. 推送镜像到仓库
```bash
# 修改 push-to-registry.sh 中的仓库地址
vim push-to-registry.sh

# 推送镜像
./push-to-registry.sh
```

## 生产环境部署步骤

### 1. 准备文件
将以下文件上传到生产服务器：
```
- docker-compose.prod.yml
- mysql-config.cnf
- init-scripts/
  - 01-create-database.sql
  - 02-create-tables.sql
  - 03-insert-sample-data.sql
```

### 2. 部署应用
```bash
# 启动所有服务
docker-compose -f docker-compose.prod.yml up -d

# 查看服务状态
docker-compose -f docker-compose.prod.yml ps

# 查看日志
docker-compose -f docker-compose.prod.yml logs -f
```

### 3. 更新应用
```bash
# 拉取最新镜像
docker-compose -f docker-compose.prod.yml pull

# 重启服务
docker-compose -f docker-compose.prod.yml up -d
```

## 注意事项

1. 首次部署时，MySQL 会自动执行初始化脚本创建数据库和表结构
2. 生产环境建议使用具体的版本号而不是 latest 标签
3. 可以通过修改 docker-compose.prod.yml 中的 image 字段来指定特定版本
4. 数据库数据存储在 Docker 卷中，不会因容器删除而丢失