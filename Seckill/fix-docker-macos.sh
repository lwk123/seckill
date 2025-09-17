#!/bin/bash

# macOS Docker权限修复脚本
echo "🍎 macOS Docker权限修复..."

# 检查是否在Docker组中
echo "🔍 检查用户权限..."
if docker info 2>/dev/null | grep -q "Cannot connect"; then
    echo "❌ Docker权限错误: 无法连接到Docker守护进程"
    
    # 检查Docker Desktop是否运行
    if ! ps aux | grep -q "[D]ocker.app"; then
        echo "⚠️  Docker Desktop未运行，请打开Docker Desktop应用"
        open -a Docker
        echo "⏳ 等待Docker Desktop启动..."
        sleep 30
    fi
    
    # 重置Docker权限
    echo "🔄 重置Docker权限..."
    sudo chmod 666 /var/run/docker.sock 2>/dev/null || true
    
    # 将用户添加到docker组（如果存在）
    if dscl . -list /Groups | grep -q docker; then
        if ! dscl . -read /Groups/docker GroupMembership | grep -q "$USER"; then
            echo "👥 将用户添加到docker组..."
            sudo dscl . -append /Groups/docker GroupMembership "$USER"
        fi
    fi
    
    # 重启Docker服务
    echo "🔄 重启Docker服务..."
    osascript -e 'quit app "Docker"'
    sleep 5
    open -a Docker
    echo "⏳ 等待Docker重启完成..."
    sleep 20
fi

# 再次检查连接
echo "🔍 重新检查Docker连接..."
if docker info >/dev/null 2>&1; then
    echo "✅ Docker连接正常"
else
    echo "❌ 仍然无法连接到Docker"
    echo ""
    echo "📋 手动解决方案:"
    echo "1. 完全退出Docker Desktop"
    echo "2. 打开终端，运行: sudo chmod 666 /var/run/docker.sock"
    echo "3. 重新启动Docker Desktop"
    echo "4. 等待Docker完全启动（约30秒）"
    echo ""
    echo "💡 或者尝试重启计算机"
    exit 1
fi

# 运行测试容器
echo "🚀 运行Docker测试..."
if docker run --rm hello-world >/dev/null 2>&1; then
    echo "🎉 Docker测试成功！"
    echo "✅ macOS Docker环境已修复"
else
    echo "❌ Docker测试仍然失败"
    echo ""
    echo "📋 最终解决方案:"
    echo "1. 完全卸载Docker Desktop"
    echo "2. 重新安装最新版Docker Desktop"
    echo "3. 确保在安装时勾选'Add to PATH'选项"
    echo ""
    echo "🌐 下载地址: https://www.docker.com/products/docker-desktop"
    exit 1
fi

echo ""
echo "💡 提示: 如果使用公司网络，可能需要配置代理"
echo "📖 参考: https://docs.docker.com/network/proxy/"