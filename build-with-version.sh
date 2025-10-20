#!/bin/bash

# 获取当前时间戳作为版本号
VERSION=$(date +"%Y%m%d-%H%M%S")

echo "Building with version: $VERSION"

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

echo "Build completed!"
echo "Backend image: dati-backend:$VERSION"
echo "Frontend image: dati-frontend:$VERSION"

# 显示新构建的镜像
echo ""
echo "Newly built images:"
docker images | grep $VERSION

# 推送镜像到仓库（取消注释以下行并替换为您的仓库地址）
# echo "Pushing images to registry..."
# docker tag dati-backend:$VERSION your-registry.com/dati-backend:$VERSION
# docker tag dati-frontend:$VERSION your-registry.com/dati-frontend:$VERSION
# docker tag dati-backend:latest your-registry.com/dati-backend:latest
# docker tag dati-frontend:latest your-registry.com/dati-frontend:latest
# docker push your-registry.com/dati-backend:$VERSION
# docker push your-registry.com/dati-frontend:$VERSION
# docker push your-registry.com/dati-backend:latest
# docker push your-registry.com/dati-frontend:latest
# echo "Images pushed to registry!"