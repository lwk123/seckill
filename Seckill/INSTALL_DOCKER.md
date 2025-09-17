# Docker 和 Docker Compose 安装指南

## 系统要求
- **Windows**: Windows 10 64位或更高版本（专业版、企业版或教育版）
- **macOS**: macOS 10.15 Catalina 或更高版本
- **Linux**: Ubuntu 18.04+、CentOS 7+、Debian 10+

## Windows 系统安装

### 方法一：Docker Desktop（推荐）
1. 访问 [Docker 官网](https://www.docker.com/products/docker-desktop)
2. 下载 Docker Desktop for Windows
3. 双击安装文件，按照向导完成安装
4. 安装完成后重启电脑
5. 打开 Docker Desktop，等待启动完成

### 方法二：WSL 2 + Docker
```bash
# 1. 启用 WSL 2
dism.exe /online /enable-feature /featurename:Microsoft-Windows-Subsystem-Linux /all /norestart
dism.exe /online /enable-feature /featurename:VirtualMachinePlatform /all /norestart

# 2. 下载并安装 WSL 2 内核
# 从 https://aka.ms/wsl2kernel 下载安装

# 3. 设置 WSL 2 为默认版本
wsl --set-default-version 2

# 4. 安装 Ubuntu
wsl --install -d Ubuntu

# 5. 安装 Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh
sudo usermod -aG docker $USER
```

## macOS 系统安装

### Docker Desktop（推荐）
1. 访问 [Docker 官网](https://www.docker.com/products/docker-desktop)
2. 下载 Docker Desktop for Mac
3. 双击 .dmg 文件，将 Docker 拖到 Applications 文件夹
4. 打开 Applications 文件夹，双击 Docker.app
5. 等待启动完成，在菜单栏可以看到 Docker 图标

### 命令行安装
```bash
# 使用 Homebrew 安装
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
brew install --cask docker

# 或者手动下载安装
```

## Linux 系统安装

### Ubuntu/Debian
```bash
# 1. 卸载旧版本
sudo apt-get remove docker docker-engine docker.io containerd runc

# 2. 安装依赖
sudo apt-get update
sudo apt-get install \
    apt-transport-https \
    ca-certificates \
    curl \
    gnupg \
    lsb-release

# 3. 添加 Docker 官方 GPG 密钥
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /usr/share/keyrings/docker-archive-keyring.gpg

# 4. 设置稳定版仓库
echo \
  "deb [arch=amd64 signed-by=/usr/share/keyrings/docker-archive-keyring.gpg] https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# 5. 安装 Docker Engine
sudo apt-get update
sudo apt-get install docker-ce docker-ce-cli containerd.io

# 6. 安装 Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/download/v2.23.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

### CentOS/RHEL
```bash
# 1. 卸载旧版本
sudo yum remove docker \
                  docker-client \
                  docker-client-latest \
                  docker-common \
                  docker-latest \
                  docker-latest-logrotate \
                  docker-logrotate \
                  docker-engine

# 2. 安装依赖
sudo yum install -y yum-utils

# 3. 设置仓库
sudo yum-config-manager \
    --add-repo \
    https://download.docker.com/linux/centos/docker-ce.repo

# 4. 安装 Docker Engine
sudo yum install docker-ce docker-ce-cli containerd.io

# 5. 启动 Docker
sudo systemctl start docker
sudo systemctl enable docker

# 6. 安装 Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/download/v2.23.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

## Git 安装指南

### Windows 系统
```bash
# 1. 下载 Git for Windows
# 访问 https://git-scm.com/download/win
# 2. 运行安装程序，按照默认选项安装
# 3. 验证安装
git --version
```

### macOS 系统
```bash
# 使用 Homebrew 安装
brew install git

# 或者使用 Xcode 命令行工具
xcode-select --install

# 验证安装
git --version
```

### Linux 系统 (Ubuntu/Debian)
```bash
# 安装 Git
sudo apt-get update
sudo apt-get install git

# 验证安装
git --version
```

### Linux 系统 (CentOS/RHEL)
```bash
# 安装 Git
sudo yum install git

# 或者
sudo dnf install git

# 验证安装
git --version
```

## 验证安装

```bash
# 检查 Docker 版本
docker --version

# 检查 Docker Compose 版本  
docker-compose --version

# 检查 Git 版本
git --version

# 运行测试容器
docker run hello-world

# 查看 Docker 信息
docker info
```

## 常见问题解决

### 权限问题（Linux）
```bash
# 将当前用户添加到 docker 组
sudo usermod -aG docker $USER

# 退出当前会话重新登录
newgrp docker

# 验证权限
docker run hello-world
```

### 启动问题
```bash
# 检查 Docker 服务状态
sudo systemctl status docker

# 启动 Docker 服务
sudo systemctl start docker

# 设置开机自启
sudo systemctl enable docker
```

### 网络问题
```bash
# 检查网络配置
docker network ls

# 重启 Docker 服务
sudo systemctl restart docker
```

## 配置镜像加速（国内用户）

### Docker Desktop
在设置中配置镜像加速器：
```json
{
  "registry-mirrors": [
    "https://hub-mirror.c.163.com",
    "https://mirror.baidubce.com"
  ]
}
```

### Linux 系统
编辑 `/etc/docker/daemon.json`：
```json
{
  "registry-mirrors": [
    "https://hub-mirror.c.163.com",
    "https://mirror.baidubce.com"
  ]
}
```

然后重启 Docker：
```bash
sudo systemctl daemon-reload
sudo systemctl restart docker
```

## 下一步
安装完成后，您可以：
1. 运行 `docker --version` 验证安装
2. 运行 `docker-compose --version` 验证 Compose
3. 运行测试容器：`docker run hello-world`
4. 开始使用秒杀系统项目

如果遇到任何问题，请查看 Docker 官方文档或提交 Issue。