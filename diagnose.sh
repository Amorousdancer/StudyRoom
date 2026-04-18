#!/bin/bash

echo "========================================="
echo "StudyRoom 后端诊断工具"
echo "========================================="
echo ""

echo "1. 检查后端端口是否监听..."
netstat -tuln | grep 8081
if [ $? -eq 0 ]; then
    echo "✅ 端口 8081 正在监听"
else
    echo "❌ 端口 8081 没有监听，后端可能未启动"
fi
echo ""

echo "2. 检查Java进程..."
ps aux | grep java | grep -v grep
if [ $? -eq 0 ]; then
    echo "✅ 找到Java进程"
else
    echo "❌ 没有Java进程运行"
fi
echo ""

echo "3. 测试后端健康检查接口..."
curl -s -o /dev/null -w "HTTP状态码: %{http_code}\n" http://localhost:8081/api/monitoring/system/health
echo ""

echo "4. 测试后端座位接口..."
curl -s -o /dev/null -w "HTTP状态码: %{http_code}\n" http://localhost:8081/api/seats
echo ""

echo "5. 检查防火墙状态..."
if command -v ufw &> /dev/null; then
    ufw status
elif command -v firewall-cmd &> /dev/null; then
    firewall-cmd --list-ports
else
    echo "无法检测防火墙状态"
fi
echo ""

echo "6. 检查最近的Spring Boot日志..."
if [ -f "app.log" ]; then
    echo "最后20行日志:"
    tail -20 app.log
else
    echo "没有找到 app.log 文件"
fi
echo ""

echo "========================================="
echo "诊断完成"
echo "========================================="
