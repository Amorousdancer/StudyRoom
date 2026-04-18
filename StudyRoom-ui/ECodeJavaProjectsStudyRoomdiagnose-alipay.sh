#!/bin/bash

echo "=== 诊断支付宝 API 404 问题 ==="
echo ""

echo "1. 检查后端服务状态..."
systemctl status studyroom 2>/dev/null || echo "  后端服务未通过systemctl运行"
echo ""

echo "2. 检查端口8081是否监听..."
netstat -tlnp | grep :8081 || echo "  端口8081未监听"
echo ""

echo "3. 检查JAR包中是否包含AlipayController..."
jar -tf target/StudyRoom-0.0.1-SNAPSHOT.jar | grep -i AlipayController || echo "  JAR包中未找到AlipayController类"
echo ""

echo "4. 测试支付宝API端点..."
curl -s -o /dev/null -w "  /api/alipay/account-info?account=test: HTTP %{http_code}\n" "http://127.0.0.1:8081/api/alipay/account-info?account=test"
curl -s -o /dev/null -w "  /api/alipay/pay (POST): " -X POST "http://127.0.0.1:8081/api/alipay/pay" -H "Content-Type: application/json" -d '{"account":"test","password":"123456","amount":10}'
echo ""
echo ""

echo "5. 检查后端日志中的错误..."
tail -50 /var/log/studyroom/backend.log 2>/dev/null | grep -i "alipay\|404\|not found" || echo "  日志中未找到相关错误"
echo ""

echo "=== 诊断完成 ==="
