# 🚀 Docker快速修复指南（macOS）

## 🔧 立即修复步骤

### 1. 基本权限修复
```bash
# 重置Docker socket权限
sudo chmod 666 /var/run/docker.sock

# 重启Docker Desktop
osascript -e 'quit app "Docker"'
open -a Docker

# 等待30秒
sleep 30

# 测试
docker run hello-world
```

### 2. 使用修复脚本
```bash
# 运行自动修复脚本
./fix-docker-macos.sh

# 或者运行深度排查脚本
./docker-troubleshoot.sh
```

### 3. 完全重置Docker
```bash
# 完全退出Docker
osascript -e 'quit app "Docker"'

# 清理Docker数据
rm -rf ~/.docker
rm -rf ~/Library/Containers/com.docker.docker
rm -rf ~/Library/Group\ Containers/group.com.docker

# 重新启动Docker
open -a Docker
sleep 60  # 等待完全启动
```

## 🐛 常见问题及解决方案

### ❌ 错误: Cannot connect to the Docker daemon
**原因**: Docker Desktop未运行或权限问题
**解决**:
```bash
# 方法1: 重启Docker Desktop
osascript -e 'quit app "Docker"'
open -a Docker
sleep 30

# 方法2: 修复权限
sudo chmod 666 /var/run/docker.sock
```

### ❌ 错误: Permission denied
**原因**: 用户没有访问Docker的权限
**解决**:
```bash
# 检查用户组
groups | grep docker

# 如果没有输出，尝试:
sudo dscl . -append /Groups/docker GroupMembership $USER
```

### ❌ 错误: network error
**原因**: 网络配置问题
**解决**:
```bash
# 重置Docker网络
docker network prune

# 检查网络设置
docker network ls
```

### ❌ Docker Desktop无法启动
**解决**:
1. 重启计算机
2. 如果仍然失败，重新安装Docker Desktop

## 📊 状态检查命令

```bash
# 检查Docker版本
docker --version
docker-compose --version

# 检查Docker状态
docker info

# 检查运行容器
docker ps

# 检查网络
docker network ls

# 检查镜像
docker images
```

## 🆘 紧急救援

如果所有方法都失败：

1. **完全卸载Docker**:
   ```bash
   # 卸载Docker Desktop
   sudo rm -rf /Applications/Docker.app
   rm -rf ~/.docker
   rm -rf ~/Library/Containers/com.docker.*
   rm -rf ~/Library/Group\ Containers/group.com.docker
   ```

2. **重新安装**:
   - 下载最新版 Docker Desktop: https://docker.com/products/docker-desktop
   - 安装时确保勾选所有权限选项

3. **验证安装**:
   ```bash
   ./docker-check.sh
   ```

## 📞 技术支持

如果问题仍然存在：
1. 查看Docker日志: `~/Library/Containers/com.docker.docker/Data/log/host/`
2. 访问官方文档: https://docs.docker.com/desktop/mac/troubleshoot/
3. 在Docker社区寻求帮助