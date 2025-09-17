#!/bin/bash

# 等待依赖服务就绪
echo "Waiting for dependencies to be ready..."
/wait-for-it.sh mysql:3306 --timeout=60
/wait-for-it.sh redis:6379 --timeout=30
/wait-for-it.sh kafka:9092 --timeout=30
/wait-for-it.sh eureka-server:8761 --timeout=30

# 启动应用
echo "Starting application..."
exec java $JAVA_OPTS -jar /app/app.jar