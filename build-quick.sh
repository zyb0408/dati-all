#!/bin/bash

# 使用简短的时间戳作为版本号
VERSION=$(date +"%m%d-%H%M")

echo "Quick building with version: $VERSION"

# 为已存在的镜像打标签
docker tag dati-backend:latest dati-backend:$VERSION
docker tag dati-frontend:latest dati-frontend:$VERSION

echo "Quick build completed!"
echo "Backend image: dati-backend:$VERSION"
echo "Frontend image: dati-frontend:$VERSION"

# 显示新构建的镜像
echo ""
echo "Tagged images:"
docker images | grep $VERSION