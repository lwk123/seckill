#!/bin/bash

# 秒杀系统部署脚本
set -e

echo "开始部署秒杀系统..."

# 加载环境变量
if [ -f .env ]; then
    export $(cat .env | xargs)
fi

# 构建Docker镜像
echo "构建Docker镜像..."
docker-compose -f docker-compose.prod.yml build

# 启动服务
echo "启动服务..."
docker-compose -f docker-compose.prod.yml up -d

echo "部署完成！"
echo "访问地址: http://localhost:3000"
echo "API网关: http://localhost:8080"
echo "Eureka监控: http://localhost:8761"

# 等待服务启动
echo "等待服务启动..."
sleep 30

# 检查服务状态
echo "服务状态检查:"
docker-compose -f docker-compose.prod.yml ps

echo "部署脚本执行完毕"