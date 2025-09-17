#!/bin/bash

# Docker故障排除脚本（macOS专用）
echo "🔧 macOS Docker深度故障排除..."

# 检查Docker Desktop状态
echo "🔍 检查Docker Desktop状态..."
if ! ps aux | grep -q "[D]ocker.app"; then
    echo "⚠️  Docker Desktop未运行"
    echo "🚀 启动Docker Desktop..."
    open -a Docker
    echo "⏳ 等待30秒让Docker完全启动..."
    sleep 30
else
    echo "✅ Docker Desktop正在运行"
fi

# 检查Docker socket
echo "🔍 检查Docker socket权限..."
DOCKER_SOCK="/var/run/docker.sock"
if [ -S "$DOCKER_SOCK" ]; then
    echo "✅ Docker socket存在"
    PERMISSIONS=$(stat -f "%Sp %u:%g" "$DOCKER_SOCK")
    echo "📊 Socket权限: $PERMISSIONS"
    
    # 检查权限
    if [ "$(stat -f "%Sp" "$DOCKER_SOCK")" != "srw-rw-rw-" ]; then
        echo "⚠️  Socket权限需要修复..."
        sudo chmod 666 "$DOCKER_SOCK"
        echo "✅ Socket权限已修复"
    fi
else
    echo "❌ Docker socket不存在"
    echo "这可能意味着Docker Desktop没有正确安装或运行"
fi

# 检查用户组
echo "🔍 检查用户组..."
if groups | grep -q '\bdocker\b'; then
    echo "✅ 用户在docker组中"
else
    echo "⚠️  用户不在docker组中"
    # 检查docker组是否存在
    if dscl . -list /Groups | grep -q docker; then
        echo "👥 将用户添加到docker组..."
        sudo dscl . -append /Groups/docker GroupMembership "$USER"
        echo "✅ 用户已添加到docker组"
        echo "💡 需要重新登录或运行: newgrp docker"
    else
        echo "ℹ️  docker组不存在（在macOS上这是正常的）"
    fi
fi

# 检查Docker CLI配置
echo "🔍 检查Docker CLI配置..."
if [ -f ~/.docker/config.json ]; then
    echo "✅ Docker配置存在"
else
    echo "ℹ️  Docker配置不存在，将创建默认配置"
    mkdir -p ~/.docker
    echo '{}' > ~/.docker/config.json
fi

# 测试Docker连接
echo "🚀 测试Docker连接..."
if docker info >/dev/null 2>&1; then
    echo "✅ Docker连接正常"
    
    # 运行测试容器
    echo "🚀 运行测试容器..."
    if docker run --rm hello-world >/dev/null 2>&1; then
        echo "🎉 Docker测试成功！"
        echo "✅ macOS Docker环境正常"
    else
        echo "❌ Docker测试失败"
        echo "可能的问题:"
        echo "1. 网络连接问题"
        echo "2. 镜像下载失败"
        echo "3. 容器运行时问题"
    fi
else
    echo "❌ 无法连接到Docker"
    echo ""
    echo "📋 解决方案尝试:"
    echo "1. 完全退出Docker Desktop (右键点击菜单栏图标 → Quit)"
    echo "2. 重新启动Docker Desktop"
    echo "3. 等待1-2分钟让Docker完全启动"
    echo "4. 运行: sudo chmod 666 /var/run/docker.sock"
    echo ""
    echo "🔄 如果仍然失败，尝试重置Docker:"
    echo "   rm -rf ~/.docker"
    echo "   然后重新启动Docker Desktop"
fi

echo ""
echo "💡 提示: 如果使用公司网络或代理，可能需要额外配置"
echo "📖 参考: https://docs.docker.com/network/proxy/"