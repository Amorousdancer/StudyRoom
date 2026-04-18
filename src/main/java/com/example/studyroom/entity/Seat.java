package com.example.studyroom.entity;

import java.time.LocalDateTime;

/**
 * 自习室位置实体类
 */
public class Seat {
    
    /**
     * 位置ID
     */
    private Long id;
    
    /**
     * 位置编号
     */
    private String seatNumber;
    
    /**
     * 位置名称
     */
    private String seatName;
    
    /**
     * 位置状态：0-空闲，1-已占用，2-维护中
     */
    private Integer status;
    
    /**
     * 位置类型：0-普通座位，1-包间，2-讨论区
     */
    private Integer type;
    
    /**
     * 所属区域
     */
    private String area;
    
    /**
     * 位置描述
     */
    private String description;
    
    /**
     * 每小时价格
     */
    private java.math.BigDecimal pricePerHour;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    private Integer isEnabled;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    // 构造函数
    public Seat() {}
    
    public Seat(String seatNumber, String seatName, Integer status, Integer type, String area, String description) {
        this.seatNumber = seatNumber;
        this.seatName = seatName;
        this.status = status;
        this.type = type;
        this.area = area;
        this.description = description;
    }
    
    // Getter和Setter方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getSeatNumber() {
        return seatNumber;
    }
    
    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }
    
    public String getSeatName() {
        return seatName;
    }
    
    public void setSeatName(String seatName) {
        this.seatName = seatName;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public Integer getType() {
        return type;
    }
    
    public void setType(Integer type) {
        this.type = type;
    }
    
    public String getArea() {
        return area;
    }
    
    public void setArea(String area) {
        this.area = area;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public java.math.BigDecimal getPricePerHour() {
        return pricePerHour;
    }
    
    public void setPricePerHour(java.math.BigDecimal pricePerHour) {
        this.pricePerHour = pricePerHour;
    }
    
    public Integer getIsEnabled() {
        return isEnabled;
    }
    
    public void setIsEnabled(Integer isEnabled) {
        this.isEnabled = isEnabled;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
    
    @Override
    public String toString() {
        return "Seat{" +
                "id=" + id +
                ", seatNumber='" + seatNumber + '\'' +
                ", seatName='" + seatName + '\'' +
                ", status=" + status +
                ", type=" + type +
                ", area='" + area + '\'' +
                ", description='" + description + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}
