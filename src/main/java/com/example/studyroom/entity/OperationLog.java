package com.example.studyroom.entity;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 */
public class OperationLog {

    private Long id;
    private Long userId;
    private Long adminId;
    private String operation;
    private String description;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createTime;

    // 构造函数
    public OperationLog() {}

    public OperationLog(Long adminId, String operation, String description, String ipAddress, String userAgent) {
        this.adminId = adminId;
        this.operation = operation;
        this.description = description;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.createTime = LocalDateTime.now();
    }

    // Getter和Setter方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "OperationLog{" +
                "id=" + id +
                ", userId=" + userId +
                ", adminId=" + adminId +
                ", operation='" + operation + '\'' +
                ", description='" + description + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                ", createTime=" + createTime +
                '}';
    }
}