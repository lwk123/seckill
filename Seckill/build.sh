#!/bin/bash

# 秒杀系统构建脚本
set -e

echo "开始构建秒杀系统..."

# 构建后端服务
echo "构建后端服务..."
cd backend

# 构建所有服务
mvn clean package -DskipTests

echo "后端服务构建完成！"

# 构建前端
echo "构建前端应用..."
cd ../frontend
npm install
npm run build

echo "前端应用构建完成！"

echo "所有服务构建成功！"
echo "可以使用 docker-compose up -d 启动服务"