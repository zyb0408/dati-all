#!/bin/bash

# 镜像仓库地址（请根据实际情况修改）
REGISTRY="z6566103"

# 获取当前时间戳作为版本号
VERSION=$(date +"%Y%m%d-%H%M%S")

echo "Tagging and pushing images with version: $VERSION"

# 为本地镜像打标签
echo "Tagging images..."
docker tag dati-backend:$VERSION $REGISTRY/dati-backend:$VERSION
docker tag dati-backend:latest $REGISTRY/dati-backend:latest
docker tag dati-frontend:$VERSION $REGISTRY/dati-frontend:$VERSION
docker tag dati-frontend:latest $REGISTRY/dati-frontend:latest

# 推送带版本号的镜像
echo "Pushing versioned images..."
docker push $REGISTRY/dati-backend:$VERSION
docker push $REGISTRY/dati-frontend:$VERSION

# 推送 latest 标签的镜像
echo "Pushing latest images..."
docker push $REGISTRY/dati-backend:latest
docker push $REGISTRY/dati-frontend:latest

echo "Images pushed to registry!"
echo "Backend: $REGISTRY/dati-backend:$VERSION"
echo "Frontend: $REGISTRY/dati-frontend:$VERSION"