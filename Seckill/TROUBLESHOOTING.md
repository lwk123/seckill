# Docker 问题排查指南

## 🔍 常见问题及解决方案

### 1. Docker权限问题
```bash
# 解决方案：运行修复脚本
./fix-docker-permissions.sh

# 或者手动修复
sudo usermod -aG docker $USER
newgrp docker
sudo systemctl restart docker
```

### 2. Docker服务未启动
```bash
# 检查服务状态
sudo systemctl status docker

# 启动Docker服务
sudo systemctl start docker
sudo systemctl enable docker
```

### 3. 端口冲突
如果端口被占用，修改 `docker-compose.yml` 中的端口映射：
```yaml
ports:
  - "3307:3306"   # 将外部端口改为3307
```

### 4. 内存不足
Docker需要至少2GB内存：
```bash
# 查看Docker资源使用
docker stats

# 清理无用资源
docker system prune
```

### 5. 镜像下载慢（国内用户）
配置镜像加速器：
```json
// /etc/docker/daemon.json
{
  "registry-mirrors": [
    "https://hub-mirror.c.163.com",
    "https://mirror.baidubce.com"
  ]
}
```

然后重启Docker：
```bash
sudo systemctl daemon-reload
sudo systemctl restart docker
```

## 🐳 Docker常用命令

### 服务管理
```bash
# 查看所有容器
docker ps -a

# 查看服务日志
docker-compose logs -f

# 重启特定服务
docker-compose restart gateway

# 停止所有服务
docker-compose down

# 清理所有资源
docker system prune -a
```

### 故障排查
```bash
# 进入容器调试
docker exec -it seckill-mysql bash

# 查看容器日志
docker logs seckill-redis

# 检查网络
docker network ls
docker network inspect seckill-network
```

## 📋 系统要求验证

### 最低要求
- **内存**: 4GB RAM
- **磁盘**: 10GB可用空间
- **CPU**: 2核以上

### 推荐配置
- **内存**: 8GB RAM
- **磁盘**: 20GB可用空间
- **CPU**: 4核以上

## 🚀 快速修复

如果遇到问题，按顺序尝试：

1. **运行修复脚本**: `./fix-docker-permissions.sh`
2. **重启Docker**: `sudo systemctl restart docker`
3. **重新登录**: 退出终端重新登录
4. **重启计算机**: 完全重启系统

## 📞 技术支持

如果问题仍然存在：
1. 查看Docker文档: https://docs.docker.com
2. 检查系统日志: `journalctl -u docker`
3. 提交Issue并提供错误信息