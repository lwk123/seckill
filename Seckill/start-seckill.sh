#!/bin/bash

# 秒杀系统启动脚本
set -e

echo "🚀 启动秒杀系统..."

# 检查 Docker 环境
if ! command -v docker &> /dev/null; then
    echo "❌ Docker 未安装，请先安装 Docker"
    echo "参考: INSTALL_DOCKER.md"
    exit 1
fi

# 检查 Docker Compose
if ! command -v docker-compose &> /dev/null && ! command -v docker compose &> /dev/null; then
    echo "❌ Docker Compose 未安装，请先安装 Docker Compose"
    echo "参考: INSTALL_DOCKER.md"
    exit 1
fi

# 检查环境配置文件
if [ ! -f .env ]; then
    echo "📝 创建环境配置文件..."
    cp .env.example .env
    echo "✅ 环境配置文件已创建，请根据需要修改 .env 文件"
fi

# 启动服务
echo "🐳 启动 Docker 服务..."
if command -v docker-compose &> /dev/null; then
    docker-compose up -d
elif command -v docker compose &> /dev/null; then
    docker compose up -d
fi

echo "⏳ 等待服务启动..."
sleep 10

# 检查服务状态
echo "🔍 检查服务状态..."
services=("mysql" "redis" "eureka-server" "gateway" "product-service" "order-service" "user-service" "frontend")

for service in "${services[@]}"; do
    if docker ps | grep -q "$service.*Up" || docker ps | grep -q "$service.*running"; then
        echo "✅ $service 运行正常"
    else
        echo "❌ $service 启动异常"
    fi
done

echo ""
echo "🎉 秒杀系统启动完成！"
echo ""
echo "📱 访问地址:"
echo "  前端界面: http://localhost:3000"
echo "  API网关: http://localhost:8080"
echo "  注册中心: http://localhost:8761"
echo ""
echo "🔧 管理命令:"
echo "  查看日志: docker-compose logs -f"
echo "  停止服务: docker-compose down"
echo "  重启服务: docker-compose restart"
echo ""
echo "👤 测试账号:"
echo "  用户名: testuser"
echo "  密码: test123"
echo ""
echo "💡 提示: 首次启动可能需要等待1-2分钟让所有服务完全启动"