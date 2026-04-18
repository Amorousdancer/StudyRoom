package com.example.studyroom.entity;

import java.time.LocalDateTime;

/**
 * 消息通知实体类
 */
public class Notification {
    
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private Integer type;
    private Integer isRead;
    private LocalDateTime sendTime;
    private LocalDateTime readTime;
    private LocalDateTime createTime;
    
    // 通知类型常量
    public static final int TYPE_SYSTEM = 1;         // 系统通知
    public static final int TYPE_DURATION_WARNING = 2; // 时长提醒
    public static final int TYPE_SEAT_EXPIRE = 3;    // 座位到期
    public static final int TYPE_ORDER = 4;          // 订单通知
    
    // 构造函数
    public Notification() {}
    
    public Notification(Long userId, String title, String content, Integer type) {
        this.userId = userId;
        this.title = title;
        this.content = content;
        this.type = type;
        this.isRead = 0;
        this.sendTime = LocalDateTime.now();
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
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public Integer getType() {
        return type;
    }
    
    public void setType(Integer type) {
        this.type = type;
    }
    
    public Integer getIsRead() {
        return isRead;
    }
    
    public void setIsRead(Integer isRead) {
        this.isRead = isRead;
    }
    
    public LocalDateTime getSendTime() {
        return sendTime;
    }
    
    public void setSendTime(LocalDateTime sendTime) {
        this.sendTime = sendTime;
    }
    
    public LocalDateTime getReadTime() {
        return readTime;
    }
    
    public void setReadTime(LocalDateTime readTime) {
        this.readTime = readTime;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    /**
     * 获取类型描述
     */
    public String getTypeDescription() {
        switch (type) {
            case TYPE_SYSTEM: return "系统通知";
            case TYPE_DURATION_WARNING: return "时长提醒";
            case TYPE_SEAT_EXPIRE: return "座位到期";
            case TYPE_ORDER: return "订单通知";
            default: return "未知类型";
        }
    }
    
    /**
     * 检查是否已读
     */
    public boolean isRead() {
        return isRead == 1;
    }
    
    /**
     * 标记为已读
     */
    public void markAsRead() {
        this.isRead = 1;
        this.readTime = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", userId=" + userId +
                ", title='" + title + '\'' +
                ", type=" + type +
                ", isRead=" + isRead +
                ", sendTime=" + sendTime +
                '}';
    }
}
