#!/bin/bash
# StudyRoom 服务器管理脚本
# 使用方法：./服务器管理脚本.sh [start|stop|restart|status|logs]

case "$1" in
    start)
        echo "启动 StudyRoom 服务..."
        systemctl start studyroom
        systemctl start nginx
        echo "服务已启动"
        ;;
    stop)
        echo "停止 StudyRoom 服务..."
        systemctl stop studyroom
        echo "后端服务已停止"
        ;;
    restart)
        echo "重启 StudyRoom 服务..."
        systemctl restart studyroom
        echo "服务已重启"
        ;;
    status)
        echo "=== StudyRoom 服务状态 ==="
        echo ""
        echo "【后端服务】"
        systemctl status studyroom --no-pager
        echo ""
        echo "【前端服务】"
        systemctl status nginx --no-pager
        echo ""
        echo "【端口监听】"
        netstat -tlnp | grep -E "80|8081"
        ;;
    logs)
        echo "=== 后端日志（最近 50 行）==="
        journalctl -u studyroom -n 50 --no-pager
        echo ""
        echo "=== Nginx 错误日志（最近 20 行）==="
        tail -n 20 /var/log/nginx/studyroom-error.log
        ;;
    health)
        echo "=== 服务健康检查 ==="
        echo ""
        echo "【后端健康检查】"
        curl -s http://localhost:8081/api/monitoring/system/health | jq .
        echo ""
        echo "【前端检查】"
        curl -s -I http://localhost | head -n 1
        ;;
    *)
        echo "使用方法："
        echo "  $0 start    - 启动服务"
        echo "  $0 stop     - 停止服务"
        echo "  $0 restart  - 重启服务"
        echo "  $0 status   - 查看状态"
        echo "  $0 logs     - 查看日志"
        echo "  $0 health   - 健康检查"
        exit 1
        ;;
esac
