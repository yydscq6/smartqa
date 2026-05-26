# Docker 部署指南

## 前置条件

- Docker 20.10+
- Docker Compose 2.0+

## 快速启动

### 1. 克隆项目
```bash
git clone <repository-url>
cd smartqa
```

### 2. 启动服务
```bash
docker-compose up -d
```

### 3. 查看日志
```bash
docker-compose logs -f smartqa
```

### 4. 访问应用
- 应用地址: http://localhost:8080/api
- MySQL: localhost:3306
- Redis: localhost:6379

## 服务说明

### SmartQA 应用
- 端口: 8080
- 环境变量可配置
- 依赖 MySQL 和 Redis

### MySQL 数据库
- 端口: 3306
- 数据库: smartqa
- 用户: root
- 密码: smartqa123
- 自动执行初始化脚本

### Redis 缓存
- 端口: 6379
- 无密码

## 配置说明

### 环境变量

可以在 `docker-compose.yml` 中修改以下环境变量：

```yaml
environment:
  - SPRING_PROFILES_ACTIVE=docker
  - SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/smartqa?...
  - SPRING_DATASOURCE_USERNAME=root
  - SPRING_DATASOURCE_PASSWORD=smartqa123
  - SPRING_DATA_REDIS_HOST=redis
  - SPRING_DATA_REDIS_PORT=6379
  - AI_API_KEY=your-api-key
  - AI_BASE_URL=https://api.example.com/v1
  - AI_MODEL=model-name
```

### 自定义配置

创建 `.env` 文件：
```env
MYSQL_ROOT_PASSWORD=your-password
AI_API_KEY=your-api-key
AI_BASE_URL=https://api.example.com/v1
AI_MODEL=model-name
```

## 常用命令

### 启动服务
```bash
docker-compose up -d
```

### 停止服务
```bash
docker-compose down
```

### 重启服务
```bash
docker-compose restart smartqa
```

### 查看日志
```bash
# 所有服务
docker-compose logs -f

# 特定服务
docker-compose logs -f smartqa
docker-compose logs -f mysql
docker-compose logs -f redis
```

### 进入容器
```bash
# 进入应用容器
docker exec -it smartqa-app sh

# 进入 MySQL 容器
docker exec -it smartqa-mysql mysql -uroot -psmartqa123

# 进入 Redis 容器
docker exec -it smartqa-redis redis-cli
```

### 数据库操作
```bash
# 连接数据库
docker exec -it smartqa-mysql mysql -uroot -psmartqa123 smartqa

# 导出数据
docker exec smartqa-mysql mysqldump -uroot -psmartqa123 smartqa > backup.sql

# 导入数据
docker exec -i smartqa-mysql mysql -uroot -psmartqa123 smartqa < backup.sql
```

## 数据持久化

### 数据卷
- MySQL 数据: `mysql-data` 卷
- Redis 数据: `redis-data` 卷
- 上传文件: `./uploads` 目录

### 备份数据
```bash
# 备份 MySQL
docker exec smartqa-mysql mysqldump -uroot -psmartqa123 smartqa > backup_$(date +%Y%m%d).sql

# 备份上传文件
tar -czf uploads_backup_$(date +%Y%m%d).tar.gz uploads/
```

### 恢复数据
```bash
# 恢复 MySQL
docker exec -i smartqa-mysql mysql -uroot -psmartqa123 smartqa < backup.sql

# 恢复上传文件
tar -xzf uploads_backup.tar.gz
```

## 生产环境部署

### 1. 修改密码
```yaml
# docker-compose.yml
environment:
  - SPRING_DATASOURCE_PASSWORD=strong-password-here
```

### 2. 配置域名和 SSL
```nginx
# nginx.conf
server {
    listen 443 ssl;
    server_name your-domain.com;

    ssl_certificate /path/to/cert.pem;
    ssl_certificate_key /path/to/key.pem;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### 3. 配置日志
```yaml
# application-prod.yml
logging:
  file:
    name: /app/logs/smartqa.log
  level:
    com.smartqa: warn
```

### 4. 资源限制
```yaml
# docker-compose.yml
services:
  smartqa:
    deploy:
      resources:
        limits:
          cpus: '2'
          memory: 2G
        reservations:
          cpus: '1'
          memory: 1G
```

## 故障排查

### 应用无法启动
```bash
# 查看日志
docker-compose logs smartqa

# 检查 MySQL 连接
docker exec smartqa-app curl -v mysql:3306

# 检查 Redis 连接
docker exec smartqa-app redis-cli -h redis ping
```

### 数据库连接失败
```bash
# 检查 MySQL 状态
docker-compose ps mysql

# 查看 MySQL 日志
docker-compose logs mysql

# 手动连接测试
docker exec -it smartqa-mysql mysql -uroot -psmartqa123
```

### Redis 连接失败
```bash
# 检查 Redis 状态
docker-compose ps redis

# 查看 Redis 日志
docker-compose logs redis

# 测试连接
docker exec -it smartqa-redis redis-cli ping
```

### 端口冲突
```bash
# 检查端口占用
netstat -tulpn | grep :8080
netstat -tulpn | grep :3306
netstat -tulpn | grep :6379

# 修改端口映射
# docker-compose.yml
ports:
  - "8081:8080"  # 修改为其他端口
```

## 性能优化

### MySQL 优化
```yaml
# docker-compose.yml
mysql:
  command: --default-authentication-plugin=mysql_native_password
           --character-set-server=utf8mb4
           --collation-server=utf8mb4_unicode_ci
           --innodb-buffer-pool-size=256M
           --max-connections=200
```

### Redis 优化
```yaml
# docker-compose.yml
redis:
  command: redis-server --appendonly yes --maxmemory 256mb --maxmemory-policy allkeys-lru
```

## 监控

### 健康检查
```bash
# 检查所有服务状态
docker-compose ps

# 检查应用健康
curl http://localhost:8080/api/auth/me
```

### 资源使用
```bash
# 查看资源使用
docker stats

# 查看特定容器
docker stats smartqa-app smartqa-mysql smartqa-redis
```

---

**Docker 部署完成！** 🐳