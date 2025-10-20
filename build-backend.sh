#!/bin/bash

# 获取当前时间戳作为版本号
VERSION=$(date +"%Y%m%d-%H%M%S")

echo "Building backend with version: $VERSION"

# 构建后端镜像
echo "Building backend image..."
docker build \
  --build-arg JAR_FILE=target/backend-0.0.1-SNAPSHOT.jar \
  -t dati-backend:$VERSION \
  -t dati-backend:latest \
  ./backend

if [ $? -ne 0 ]; then
  echo "Backend build failed!"
  exit 1
fi

echo "Backend build completed!"
echo "Backend image: dati-backend:$VERSION"

# 显示新构建的镜像
echo ""
echo "Newly built backend image:"
docker images | grep dati-backend | grep $VERSION