# macOS Docker 安装和配置指南

## 🍎 系统要求
- macOS 10.15 Catalina 或更高版本
- 至少 4GB RAM
- 至少 10GB 可用磁盘空间

## 📥 安装 Docker Desktop

### 方法一：直接下载（推荐）
1. 访问 [Docker 官网](https://www.docker.com/products/docker-desktop)
2. 下载 Docker Desktop for Mac
3. 双击下载的 .dmg 文件
4. 将 Docker 图标拖到 Applications 文件夹
5. 打开 Applications 文件夹，双击 Docker.app

### 方法二：使用 Homebrew
```bash
# 安装 Homebrew（如果未安装）
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"

# 安装 Docker Desktop
brew install --cask docker
```

## ⚙️ 初始配置

### 1. 首次启动
1. 打开 Docker Desktop
2. 接受服务条款
3. 输入系统密码授权安装
4. 等待Docker启动完成（约1-2分钟）

### 2. 重要设置
在 Docker Desktop 设置中：
- **General**: 勾选 "Start Docker Desktop when you log in"
- **Resources**: 分配至少 2CPU 和 4GB 内存
- **Docker Engine**: 配置镜像加速（国内用户）

### 3. 镜像加速（国内用户）
编辑 `~/.docker/daemon.json`：
```json
{
  "registry-mirrors": [
    "https://hub-mirror.c.163.com",
    "https://mirror.baidubce.com"
  ]
}
```

## 🔧 权限问题解决

### 常见问题
```bash
# 错误: Cannot connect to the Docker daemon
./fix-docker-macos.sh

# 错误: Permission denied
sudo chmod 666 /var/run/docker.sock

# Docker Desktop 无法启动
rm -rf ~/Library/Containers/com.docker.docker
rm -rf ~/.docker
```

### 重置 Docker
```bash
# 完全卸载 Docker
brew uninstall --cask docker
rm -rf ~/Library/Containers/com.docker.*
rm -rf ~/.docker
sudo rm -rf /Applications/Docker.app

# 然后重新安装
```

## 🚀 验证安装

```bash
# 检查版本
docker --version
docker-compose --version

# 运行测试
./docker-check.sh

# 如果测试失败
./fix-docker-macos.sh
```

## 📊 性能优化

### 1. 资源分配
在 Docker Desktop 设置中：
- CPUs: 分配给Docker的CPU核心数（推荐50%）
- Memory: 至少4GB（8GB更佳）
- Swap: 1GB
- Disk: 至少64GB

### 2. 文件共享
在 Settings → Resources → File Sharing 中添加项目目录：
```
/Users/你的用户名/CodeBuddy/20250911101629
```

### 3. 网络配置
如果遇到网络问题：
```bash
# 重置Docker网络
docker network prune

# 检查网络
docker network ls
```

## 🐛 常见问题

### Q: Docker Desktop 无法启动
A: 尝试重启计算机或重新安装Docker

### Q: 端口被占用
A: 修改 docker-compose.yml 中的端口映射

### Q: 磁盘空间不足
A: 清理Docker镜像：`docker system prune -a`

### Q: 网络连接问题
A: 检查防火墙设置或配置代理

## 📞 技术支持

如果问题仍然存在：
1. 查看Docker日志: `~/Library/Containers/com.docker.docker/Data/log/host/`
2. 访问Docker文档: https://docs.docker.com/desktop/mac/
3. 提交Issue到Docker GitHub