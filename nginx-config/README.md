# StudyRoom Nginx配置部署指南

本目录包含了StudyRoom项目的nginx配置文件和部署脚本。

## 📁 文件说明

- `studyroom.conf` - Nginx配置文件
- `deploy-nginx.sh` - Linux/Mac部署脚本
- `deploy-nginx.bat` - Windows部署脚本
- `README.md` - 本说明文件

## 🚀 快速部署

### 方法1: 使用自动化脚本（推荐）

**Linux/Mac:**
```bash
chmod +x deploy-nginx.sh
./deploy-nginx.sh
```

**Windows:**
```cmd
deploy-nginx.bat
```

### 方法2: 手动部署

#### 步骤1: 上传配置文件到服务器

```bash
scp nginx-config/studyroom.conf root@47.100.77.26:/tmp/studyroom.conf
```

#### 步骤2: SSH登录到服务器

```bash
ssh root@47.100.77.26
```

#### 步骤3: 安装nginx配置

```bash
# 备份原配置（如果存在）
sudo cp /etc/nginx/sites-enabled/studyroom /etc/nginx/sites-enabled/studyroom.backup.$(date +%Y%m%d%H%M%S) 2>/dev/null

# 安装配置文件
sudo mv /tmp/studyroom.conf /etc/nginx/sites-available/studyroom

# 创建软链接启用配置
sudo ln -sf /etc/nginx/sites-available/studyroom /etc/nginx/sites-enabled/studyroom

# 测试配置
sudo nginx -t

# 重启nginx
sudo systemctl restart nginx
```

#### 步骤4: 验证部署

```bash
# 检查nginx状态
sudo systemctl status nginx

# 测试前端
curl http://localhost/

# 测试API代理
curl http://localhost/api/monitoring/system/health
```

## 📋 前置要求

1. **服务器要求**:
   - Ubuntu/Debian 或 CentOS/RHEL
   - Nginx已安装
   - 有sudo权限

2. **后端服务**:
   - Spring Boot JAR包已部署
   - 后端运行在8081端口
   - 数据库已配置

3. **前端文件**:
   - 前端dist目录需要部署到 `/var/www/studyroom/`

## 🔧 配置说明

### Nginx配置路径

- 配置文件: `/etc/nginx/sites-available/studyroom`
- 软链接: `/etc/nginx/sites-enabled/studyroom`

### 前端部署路径

默认配置中前端文件路径为: `/var/www/studyroom`

如果需要修改，编辑 `studyroom.conf` 中的 `root` 路径:

```nginx
location / {
    root /var/www/studyroom;  # 修改为实际路径
    index index.html;
    try_files $uri $uri/ /index.html;
}
```

### 后端代理路径

后端API会被代理到 `http://localhost:8081/api`

如果后端运行在不同端口或IP，修改 `proxy_pass`:

```nginx
location /api {
    proxy_pass http://localhost:8081/api;  # 修改为实际地址
}
```

## 🌐 访问地址

部署完成后，可以通过以下地址访问:

- **前端**: http://47.100.77.26/
- **API**: http://47.100.77.26/api/monitoring/system/health

## 🔍 故障排查

### 问题1: 502 Bad Gateway

**原因**: 后端服务未启动或端口不正确

**解决**:
```bash
# 检查后端是否运行
netstat -tuln | grep 8081

# 启动后端
java -jar /path/to/StudyRoom-0.0.1-SNAPSHOT.jar
```

### 问题2: 404 Not Found

**原因**: 前端文件路径不正确

**解决**:
```bash
# 检查前端文件是否存在
ls -la /var/www/studyroom/

# 上传前端文件
scp -r StudyRoom-ui/dist/* root@47.100.77.26:/var/www/studyroom/
```

### 问题3: nginx配置测试失败

**原因**: 配置文件语法错误

**解决**:
```bash
# 查看详细错误信息
sudo nginx -t

# 检查nginx日志
sudo tail -50 /var/log/nginx/error.log
```

## 📞 技术支持

如果遇到问题，请检查:

1. Nginx错误日志: `sudo tail -f /var/log/nginx/studyroom-error.log`
2. 后端应用日志: 查看Spring Boot输出
3. 防火墙状态: `sudo ufw status` 或 `sudo firewall-cmd --list-all`

## 🔄 更新配置

如果需要更新nginx配置:

```bash
# 1. 修改本地的studyroom.conf文件
# 2. 重新上传到服务器
scp nginx-config/studyroom.conf root@47.100.77.26:/tmp/studyroom.conf

# 3. 在服务器上更新配置
sudo mv /tmp/studyroom.conf /etc/nginx/sites-available/studyroom
sudo nginx -t
sudo systemctl reload nginx
```
