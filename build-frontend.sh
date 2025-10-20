#!/bin/bash

# 获取当前时间戳作为版本号
VERSION=$(date +"%Y%m%d-%H%M%S")

echo "Building frontend with version: $VERSION"

# 构建前端镜像
echo "Building frontend image..."
docker build \
  -t dati-frontend:$VERSION \
  -t dati-frontend:latest \
  ./frontend

if [ $? -ne 0 ]; then
  echo "Frontend build failed!"
  exit 1
fi

echo "Frontend build completed!"
echo "Frontend image: dati-frontend:$VERSION"

# 显示新构建的镜像
echo ""
echo "Newly built frontend image:"
docker images | grep dati-frontend | grep $VERSION