package com.example.studyroom.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 套餐实体类
 */
public class PackageInfo {
    
    private Long id;
    private String name;
    private Integer durationMinutes;
    private BigDecimal price;
    private BigDecimal discount;
    private String description;
    private Integer isEnabled;
    private Integer sortOrder;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 构造函数
    public PackageInfo() {}
    
    public PackageInfo(String name, Integer durationMinutes, BigDecimal price) {
        this.name = name;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.discount = BigDecimal.ONE;
        this.isEnabled = 1;
        this.sortOrder = 0;
    }
    
    // Getter和Setter方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Integer getDurationMinutes() {
        return durationMinutes;
    }
    
    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public BigDecimal getDiscount() {
        return discount;
    }
    
    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getIsEnabled() {
        return isEnabled;
    }
    
    public void setIsEnabled(Integer isEnabled) {
        this.isEnabled = isEnabled;
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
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
    
    /**
     * 获取实际价格（考虑折扣）
     */
    public BigDecimal getActualPrice() {
        return price.multiply(discount);
    }
    
    /**
     * 获取时长描述
     */
    public String getDurationDescription() {
        if (durationMinutes < 60) {
            return durationMinutes + "分钟";
        } else if (durationMinutes < 1440) {
            int hours = durationMinutes / 60;
            int minutes = durationMinutes % 60;
            if (minutes == 0) {
                return hours + "小时";
            } else {
                return hours + "小时" + minutes + "分钟";
            }
        } else {
            int days = durationMinutes / 1440;
            int hours = (durationMinutes % 1440) / 60;
            if (hours == 0) {
                return days + "天";
            } else {
                return days + "天" + hours + "小时";
            }
        }
    }
    
    @Override
    public String toString() {
        return "Package{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", durationMinutes=" + durationMinutes +
                ", price=" + price +
                ", discount=" + discount +
                ", isEnabled=" + isEnabled +
                ", sortOrder=" + sortOrder +
                '}';
    }
}
