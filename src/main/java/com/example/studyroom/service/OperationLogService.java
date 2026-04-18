package com.example.studyroom.service;

import com.example.studyroom.entity.OperationLog;
import com.example.studyroom.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志服务类
 */
@Service
public class OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    /**
     * 记录操作日志
     * @param adminId 管理员ID
     * @param operation 操作类型
     * @param description 操作描述
     * @param ipAddress IP地址
     * @param userAgent 用户代理
     */
    public void logOperation(Long adminId, String operation, String description, String ipAddress, String userAgent) {
        OperationLog log = new OperationLog();
        log.setAdminId(adminId);
        log.setOperation(operation);
        log.setDescription(description);
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setCreateTime(LocalDateTime.now());

        operationLogMapper.insert(log);
    }

    /**
     * 记录操作日志（从HttpServletRequest自动提取IP和User-Agent）
     * @param adminId 管理员ID
     * @param operation 操作类型
     * @param description 操作描述
     * @param request HTTP请求对象
     */
    public void log(Long adminId, String operation, String description, HttpServletRequest request) {
        String ip = getClientIp(request);
        String ua = request.getHeader("User-Agent");
        logOperation(adminId, operation, description, ip, ua);
    }

    /**
     * 记录操作日志（简化版本，无request时使用）
     * @param adminId 管理员ID
     * @param operation 操作类型
     * @param description 操作描述
     */
    public void log(Long adminId, String operation, String description) {
        logOperation(adminId, operation, description, "未知", "未知");
    }

    /**
     * 从HttpServletRequest中获取客户端真实IP地址
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            int index = ip.indexOf(',');
            return index > 0 ? ip.substring(0, index).trim() : ip.trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip.trim();
        }
        ip = request.getHeader("Proxy-Client-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip.trim();
        }
        return request.getRemoteAddr();
    }

    /**
     * 获取管理员的操作日志
     * @param adminId 管理员ID
     * @param limit 限制数量
     * @return 操作日志列表
     */
    public List<OperationLog> getAdminLogs(Long adminId, int limit) {
        return operationLogMapper.selectByAdminId(adminId, limit);
    }

    /**
     * 分页获取所有操作日志
     * @param page 页码
     * @param size 每页大小
     * @return 操作日志列表
     */
    public List<OperationLog> getAllLogs(int page, int size) {
        int offset = (page - 1) * size;
        return operationLogMapper.selectPage(offset, size);
    }

    /**
     * 获取操作日志总数
     * @return 总数
     */
    public int getTotalLogs() {
        return operationLogMapper.countAll();
    }

    /**
     * 根据时间范围获取操作日志
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 操作日志列表
     */
    public List<OperationLog> getLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return operationLogMapper.selectByTimeRange(startTime, endTime);
    }

    /**
     * 根据操作类型获取日志
     * @param operation 操作类型
     * @return 操作日志列表
     */
    public List<OperationLog> getLogsByOperation(String operation) {
        return operationLogMapper.selectByOperation(operation);
    }

    /**
     * 获取今日操作次数
     * @return 今日操作次数
     */
    public int getTodayOperationCount() {
        return operationLogMapper.countTodayOperations();
    }

    /**
     * 获取管理员今日操作次数
     * @param adminId 管理员ID
     * @return 今日操作次数
     */
    public int getAdminTodayOperationCount(Long adminId) {
        return operationLogMapper.countAdminTodayOperations(adminId);
    }

    /**
     * 获取最近7天活跃管理员数量
     * @return 活跃管理员数量
     */
    public int getActiveAdminsLast7Days() {
        return operationLogMapper.countActiveAdminsLast7Days();
    }
}