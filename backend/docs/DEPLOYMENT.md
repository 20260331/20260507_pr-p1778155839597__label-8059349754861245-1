# 系统部署与维护指南

## 目录
1. [部署方式](#部署方式)
2. [生产环境配置](#生产环境配置)
3. [数据备份与恢复](#数据备份与恢复)
4. [监控与日志](#监控与日志)
5. [性能优化](#性能优化)
6. [安全加固](#安全加固)
7. [升级维护](#升级维护)

---

## 部署方式

### 方式一：Docker部署（推荐）

#### 单机部署
```bash
# 1. 克隆代码
git clone <repository-url>
cd student-management

# 2. 构建并启动
docker-compose up -d --build

# 3. 验证部署
curl http://localhost:8081/login
```

#### 生产环境Docker配置
```yaml
# docker-compose.prod.yml
version: '3.8'
services:
  backend:
    build: ./backend
    ports:
      - "8081:8080"
    volumes:
      - ./data:/app/data
      - ./logs:/app/logs
    environment:
      - JAVA_OPTS=-Xms512m -Xmx1024m -XX:+UseG1GC
      - SPRING_PROFILES_ACTIVE=prod
    restart: always
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/login"]
      interval: 30s
      timeout: 10s
      retries: 3
```

### 方式二：传统部署

#### 环境准备
```bash
# 安装JDK 17
sudo apt update
sudo apt install openjdk-17-jdk

# 验证安装
java -version
```

#### 构建与部署
```bash
# 1. 构建
cd backend
mvn clean package -DskipTests

# 2. 创建部署目录
sudo mkdir -p /opt/student-mgmt
sudo cp target/app.jar /opt/student-mgmt/
sudo mkdir -p /opt/student-mgmt/data
sudo mkdir -p /opt/student-mgmt/logs

# 3. 创建启动脚本
cat > /opt/student-mgmt/start.sh << 'EOF'
#!/bin/bash
cd /opt/student-mgmt
nohup java -Xms256m -Xmx512m \
  -jar app.jar \
  --spring.profiles.active=prod \
  > logs/app.log 2>&1 &
echo $! > app.pid
EOF

chmod +x /opt/student-mgmt/start.sh

# 4. 启动服务
/opt/student-mgmt/start.sh
```

#### Systemd服务配置
```ini
# /etc/systemd/system/student-mgmt.service
[Unit]
Description=Student Management System
After=network.target

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/student-mgmt
ExecStart=/usr/bin/java -Xms256m -Xmx512m -jar app.jar
ExecStop=/bin/kill -TERM $MAINPID
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

```bash
# 启用服务
sudo systemctl daemon-reload
sudo systemctl enable student-mgmt
sudo systemctl start student-mgmt
sudo systemctl status student-mgmt
```

---

## 生产环境配置

### application-prod.yml
```yaml
server:
  port: 8080
  servlet:
    session:
      timeout: 30m
      cookie:
        http-only: true
        secure: true  # HTTPS环境启用

spring:
  datasource:
    url: jdbc:sqlite:./data/student_management.db
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000

logging:
  level:
    root: WARN
    com.studentmgmt: INFO
  file:
    name: ./logs/app.log
    max-size: 100MB
    max-history: 30
```

### Nginx反向代理配置
```nginx
# /etc/nginx/sites-available/student-mgmt
server {
    listen 80;
    server_name your-domain.com;
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name your-domain.com;

    ssl_certificate /etc/ssl/certs/your-cert.pem;
    ssl_certificate_key /etc/ssl/private/your-key.pem;

    location / {
        proxy_pass http://127.0.0.1:8081;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # WebSocket支持（如需要）
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
    }

    # 静态资源缓存
    location ~* \.(css|js|png|jpg|jpeg|gif|ico|woff|woff2)$ {
        proxy_pass http://127.0.0.1:8081;
        expires 7d;
        add_header Cache-Control "public, immutable";
    }
}
```

---

## 数据备份与恢复

### 自动备份脚本
```bash
#!/bin/bash
# /opt/student-mgmt/backup.sh

BACKUP_DIR="/opt/backups/student-mgmt"
DATE=$(date +%Y%m%d_%H%M%S)
DB_FILE="/opt/student-mgmt/data/student_management.db"

# 创建备份目录
mkdir -p $BACKUP_DIR

# 备份数据库
cp $DB_FILE "$BACKUP_DIR/db_backup_$DATE.db"

# 压缩备份
gzip "$BACKUP_DIR/db_backup_$DATE.db"

# 保留最近30天的备份
find $BACKUP_DIR -name "*.gz" -mtime +30 -delete

echo "Backup completed: db_backup_$DATE.db.gz"
```

### 定时备份（Cron）
```bash
# 每天凌晨2点备份
0 2 * * * /opt/student-mgmt/backup.sh >> /var/log/backup.log 2>&1
```

### 数据恢复
```bash
# 1. 停止服务
sudo systemctl stop student-mgmt

# 2. 解压备份
gunzip /opt/backups/student-mgmt/db_backup_20240101_020000.db.gz

# 3. 恢复数据库
cp /opt/backups/student-mgmt/db_backup_20240101_020000.db \
   /opt/student-mgmt/data/student_management.db

# 4. 启动服务
sudo systemctl start student-mgmt
```

---

## 监控与日志

### 日志位置
| 日志类型 | 位置 |
|----------|------|
| 应用日志 | ./logs/app.log |
| 访问日志 | Nginx access.log |
| 错误日志 | Nginx error.log |

### 日志查看命令
```bash
# 实时查看应用日志
tail -f /opt/student-mgmt/logs/app.log

# 查看错误日志
grep -i error /opt/student-mgmt/logs/app.log

# 查看最近的登录记录
grep "用户登录" /opt/student-mgmt/logs/app.log | tail -20
```

### 健康检查
```bash
# 检查服务状态
curl -s http://localhost:8081/login | head -1

# 检查进程
ps aux | grep student-mgmt

# 检查端口
netstat -tlnp | grep 8081
```

### 简单监控脚本
```bash
#!/bin/bash
# /opt/student-mgmt/monitor.sh

URL="http://localhost:8081/login"
RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" $URL)

if [ "$RESPONSE" != "200" ]; then
    echo "$(date): Service down, restarting..."
    systemctl restart student-mgmt
    # 发送告警（可选）
    # curl -X POST "https://your-webhook-url" -d "message=Service restarted"
fi
```

---

## 性能优化

### JVM调优
```bash
# 小型部署（512MB内存）
JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC"

# 中型部署（1GB内存）
JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# 大型部署（2GB+内存）
JAVA_OPTS="-Xms1024m -Xmx2048m -XX:+UseG1GC -XX:MaxGCPauseMillis=100"
```

### 数据库优化
```sql
-- 定期执行VACUUM清理数据库
VACUUM;

-- 分析表统计信息
ANALYZE;
```

### 连接池配置
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20      # 最大连接数
      minimum-idle: 5            # 最小空闲连接
      idle-timeout: 300000       # 空闲超时(5分钟)
      max-lifetime: 1800000      # 最大生命周期(30分钟)
      connection-timeout: 30000  # 连接超时(30秒)
```

---

## 安全加固

### 1. 修改默认密码
首次部署后立即修改默认管理员密码。

### 2. 配置防火墙
```bash
# 只允许必要端口
sudo ufw allow 22/tcp    # SSH
sudo ufw allow 80/tcp    # HTTP
sudo ufw allow 443/tcp   # HTTPS
sudo ufw enable
```

### 3. 限制数据库文件权限
```bash
chmod 600 /opt/student-mgmt/data/student_management.db
chown www-data:www-data /opt/student-mgmt/data/student_management.db
```

### 4. 启用HTTPS
使用Let's Encrypt免费证书：
```bash
sudo apt install certbot python3-certbot-nginx
sudo certbot --nginx -d your-domain.com
```

### 5. 定期更新
```bash
# 更新系统
sudo apt update && sudo apt upgrade

# 更新应用
git pull
mvn clean package -DskipTests
sudo systemctl restart student-mgmt
```

---

## 升级维护

### 版本升级流程
```bash
# 1. 备份当前版本
cp -r /opt/student-mgmt /opt/student-mgmt.bak
/opt/student-mgmt/backup.sh

# 2. 拉取新代码
cd /path/to/source
git pull

# 3. 构建新版本
mvn clean package -DskipTests

# 4. 停止服务
sudo systemctl stop student-mgmt

# 5. 部署新版本
cp target/app.jar /opt/student-mgmt/

# 6. 启动服务
sudo systemctl start student-mgmt

# 7. 验证
curl http://localhost:8081/login
```

### 回滚流程
```bash
# 1. 停止服务
sudo systemctl stop student-mgmt

# 2. 恢复备份
rm -rf /opt/student-mgmt
mv /opt/student-mgmt.bak /opt/student-mgmt

# 3. 启动服务
sudo systemctl start student-mgmt
```

### 数据库迁移
如果新版本包含数据库结构变更：
```bash
# 1. 备份数据库
cp data/student_management.db data/student_management.db.bak

# 2. 执行迁移脚本（如有）
sqlite3 data/student_management.db < migration.sql

# 3. 验证数据完整性
sqlite3 data/student_management.db "SELECT COUNT(*) FROM sys_user;"
```

---

## 常见维护任务

### 清理日志
```bash
# 清理30天前的日志
find /opt/student-mgmt/logs -name "*.log.*" -mtime +30 -delete
```

### 重置管理员密码
```bash
# 使用SQLite直接重置（MD5加密的admin123）
sqlite3 /opt/student-mgmt/data/student_management.db \
  "UPDATE sys_user SET password='0192023a7bbd73250516f069df18b500' WHERE username='admin';"
```

### 查看系统状态
```bash
# 内存使用
free -h

# 磁盘使用
df -h

# 进程状态
ps aux | grep java

# 网络连接
netstat -tlnp | grep 8081
```
