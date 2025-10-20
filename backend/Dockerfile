# 使用官方 OpenJDK 镜像作为基础镜像
FROM openjdk:17-jdk-slim

# 设置参数
ARG JAR_FILE=target/backend-0.0.1-SNAPSHOT.jar

# 设置工作目录
WORKDIR /app

# 复制 Maven 配置文件和包装器
COPY settings.xml /root/.m2/settings.xml
COPY mvnw .
COPY .mvn/ .mvn/
COPY pom.xml .

# 复制源代码
COPY src src

# 构建应用
RUN ./mvnw clean package -DskipTests

# 暴露端口
EXPOSE 8082

# 运行应用
ENTRYPOINT ["java", "-jar", "${JAR_FILE}"]