FROM openjdk:17-jdk-slim
WORKDIR /app
COPY mvnw .
COPY .mvn/ .mvn/
RUN ls -la .mvn/wrapper/