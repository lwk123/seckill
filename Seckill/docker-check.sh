#!/bin/bash

# Docker 环境检查脚本
echo "🔍 检查 Docker 和 Docker Compose 安装情况..."

# 检查 Docker
if command -v docker &> /dev/null; then
    echo "✅ Docker 已安装: $(docker --version)"
else
    echo "❌ Docker 未安装"
    echo "请参考 INSTALL_DOCKER.md 文件进行安装"
    exit 1
fi

# 检查 Docker Compose
if command -v docker-compose &> /dev/null; then
    echo "✅ Docker Compose 已安装: $(docker-compose --version)"
elif command -v docker compose &> /dev/null; then
    echo "✅ Docker Compose (插件版) 已安装: $(docker compose version)"
else
    echo "❌ Docker Compose 未安装"
    echo "请参考 INSTALL_DOCKER.md 文件进行安装"
    exit 1
fi

# 检查 Docker 服务状态
if docker info &> /dev/null; then
    echo "✅ Docker 服务运行正常"
else
    echo "❌ Docker 服务未运行"
    echo "请启动 Docker 服务:"
    echo "  - Windows/macOS: 打开 Docker Desktop"
    echo "  - Linux: sudo systemctl start docker"
    exit 1
fi

# 运行测试容器
echo "🚀 运行测试容器..."
if docker run --rm hello-world &> /dev/null; then
    echo "✅ Docker 测试通过"
else
    echo "❌ Docker 测试失败"
    echo "请检查 Docker 安装和权限设置"
    exit 1
fi

echo ""
echo "🎉 所有检查通过！Docker 环境准备就绪"
echo "现在可以运行秒杀系统了："
echo "  docker-compose up -d"