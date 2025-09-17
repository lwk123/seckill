#!/bin/bash

# Docker权限修复脚本
echo "🔧 修复Docker权限问题..."

# 检查当前用户是否在docker组
if groups | grep -q '\bdocker\b'; then
    echo "✅ 当前用户已在docker组中"
else
    echo "⚠️  当前用户不在docker组中，正在添加..."
    sudo usermod -aG docker $USER
    echo "✅ 用户已添加到docker组，请重新登录或运行: newgrp docker"
fi

# 检查Docker服务状态
echo "🔍 检查Docker服务状态..."
if sudo systemctl is-active docker > /dev/null 2>&1; then
    echo "✅ Docker服务正在运行"
else
    echo "⚠️  Docker服务未运行，正在启动..."
    sudo systemctl start docker
    sudo systemctl enable docker
fi

# 检查Docker socket权限
echo "🔍 检查Docker socket权限..."
DOCKER_SOCK="/var/run/docker.sock"
if [ -S "$DOCKER_SOCK" ]; then
    if [ "$(stat -c '%a' $DOCKER_SOCK)" != "666" ]; then
        echo "⚠️  Docker socket权限需要调整..."
        sudo chmod 666 /var/run/docker.sock
    fi
    echo "✅ Docker socket权限正常"
else
    echo "❌ Docker socket不存在"
fi

# 重新运行测试
echo "🚀 重新运行Docker测试..."
if docker run --rm hello-world > /dev/null 2>&1; then
    echo "🎉 Docker测试成功！"
    echo "✅ Docker环境已修复并正常工作"
else
    echo "❌ Docker测试仍然失败"
    echo "请尝试以下操作："
    echo "1. 重启Docker服务: sudo systemctl restart docker"
    echo "2. 重新登录终端会话"
    echo "3. 检查Docker Desktop是否运行（macOS/Windows）"
    exit 1
fi

echo ""
echo "💡 提示: 如果问题仍然存在，请尝试重启计算机"