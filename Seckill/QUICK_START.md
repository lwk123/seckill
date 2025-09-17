# 秒杀系统快速启动指南

## 环境要求
- Docker 20.10+
- Docker Compose 2.0+
- JDK 17+
- Node.js 16+

## 快速启动步骤

### 1. 克隆项目并配置环境
```bash
git clone <项目地址>
cd seckill-project
cp .env.example .env
```

### 2. 修改环境配置
编辑 `.env` 文件，配置数据库密码等参数：
```env
MYSQL_ROOT_PASSWORD=your_mysql_password
MYSQL_USER=seckill
MYSQL_PASSWORD=seckill123
REDIS_PASSWORD=redis123
JWT_SECRET=your_jwt_secret_key_here
```

### 3. 启动开发环境
```bash
# 启动所有服务
docker-compose up -d

# 或者使用部署脚本
chmod +x deploy.sh
./deploy.sh
```

### 4. 访问服务
- **前端界面**: http://localhost:3000
- **API网关**: http://localhost:8080
- **Eureka注册中心**: http://localhost:8761
- **MySQL管理**: 端口 3306
- **Redis管理**: 端口 6379
- **Kafka管理**: 端口 9092

### 5. 初始化数据
系统启动后会自动创建数据库表结构，并插入示例数据：
- 用户: testuser / test123
- 商品: iPhone 15 Pro, 华为Mate 60, 小米14

## 开发模式启动

### 后端开发
```bash
# 进入后端目录
cd backend

# 编译所有服务
mvn clean package

# 启动单个服务
cd product-service
mvn spring-boot:run
```

### 前端开发
```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

## 测试秒杀功能

1. **登录系统**: 使用 testuser/test123
2. **查看商品**: 进入商品列表页面
3. **参与秒杀**: 点击秒杀按钮
4. **查看订单**: 在订单页面查看秒杀结果

## 常用命令

```bash
# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f gateway

# 重启服务
docker-compose restart product-service

# 停止所有服务
docker-compose down

# 清理数据（慎用）
docker-compose down -v
```

## 故障排除

### 常见问题
1. **端口冲突**: 修改 docker-compose.yml 中的端口映射
2. **内存不足**: 增加 Docker 内存分配（至少 4GB）
3. **依赖下载慢**: 配置国内镜像源

### 日志查看
```bash
# 查看网关日志
docker-compose logs gateway

# 查看数据库日志  
docker-compose logs mysql

# 实时查看日志
docker-compose logs -f --tail=100
```

## 下一步
1. 配置生产环境部署
2. 设置监控和告警
3. 进行压力测试
4. 配置CI/CD流水线

如需更多帮助，请查看详细文档或提交Issue。