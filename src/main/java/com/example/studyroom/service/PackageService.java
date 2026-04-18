package com.example.studyroom.service;

import com.example.studyroom.entity.PackageInfo;
import com.example.studyroom.mapper.PackageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 套餐服务类
 */
@Service
public class PackageService {
    
    @Autowired
    private PackageMapper packageMapper;
    
    /**
     * 添加套餐
     * @param packageInfo 套餐对象
     * @return 是否成功
     */
    public boolean addPackage(PackageInfo packageInfo) {
        // 验证必填字段
        if (packageInfo.getName() == null || packageInfo.getName().trim().isEmpty()) {
            throw new RuntimeException("套餐名称不能为空");
        }
        if (packageInfo.getDurationMinutes() == null || packageInfo.getDurationMinutes() <= 0) {
            throw new RuntimeException("套餐时长必须大于0");
        }
        if (packageInfo.getPrice() == null || packageInfo.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("套餐价格必须大于0");
        }
        
        // 设置默认值
        if (packageInfo.getDiscount() == null) {
            packageInfo.setDiscount(BigDecimal.ONE);
        }
        if (packageInfo.getIsEnabled() == null) {
            packageInfo.setIsEnabled(1);
        }
        if (packageInfo.getSortOrder() == null) {
            packageInfo.setSortOrder(0);
        }
        
        return packageMapper.insert(packageInfo) > 0;
    }
    
    /**
     * 删除套餐
     * @param id 套餐ID
     * @return 是否成功
     */
    public boolean deletePackage(Long id) {
        PackageInfo packageInfo = packageMapper.selectById(id);
        if (packageInfo == null) {
            throw new RuntimeException("套餐不存在，ID: " + id);
        }
        
        return packageMapper.deleteById(id) > 0;
    }
    
    /**
     * 更新套餐
     * @param packageInfo 套餐对象
     * @return 是否成功
     */
    public boolean updatePackage(PackageInfo packageInfo) {
        if (packageInfo.getId() == null) {
            throw new RuntimeException("套餐ID不能为空");
        }
        
        PackageInfo existingPackage = packageMapper.selectById(packageInfo.getId());
        if (existingPackage == null) {
            throw new RuntimeException("套餐不存在，ID: " + packageInfo.getId());
        }
        
        // 验证必填字段
        if (packageInfo.getName() != null && packageInfo.getName().trim().isEmpty()) {
            throw new RuntimeException("套餐名称不能为空");
        }
        if (packageInfo.getDurationMinutes() != null && packageInfo.getDurationMinutes() <= 0) {
            throw new RuntimeException("套餐时长必须大于0");
        }
        if (packageInfo.getPrice() != null && packageInfo.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("套餐价格必须大于0");
        }
        
        return packageMapper.update(packageInfo) > 0;
    }
    
    /**
     * 根据ID查询套餐
     * @param id 套餐ID
     * @return 套餐对象
     */
    public PackageInfo getPackageById(Long id) {
        return packageMapper.selectById(id);
    }
    
    /**
     * 查询所有套餐
     * @return 套餐列表
     */
    public List<PackageInfo> getAllPackages() {
        return packageMapper.selectAll();
    }
    
    /**
     * 查询启用的套餐
     * @return 套餐列表
     */
    public List<PackageInfo> getEnabledPackages() {
        return packageMapper.selectEnabled();
    }
    
    /**
     * 根据状态查询套餐
     * @param isEnabled 是否启用
     * @return 套餐列表
     */
    public List<PackageInfo> getPackagesByStatus(Integer isEnabled) {
        return packageMapper.selectByStatus(isEnabled);
    }
    
    /**
     * 分页查询套餐
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @return 套餐列表
     */
    public List<PackageInfo> getPackagesByPage(int page, int size) {
        int offset = (page - 1) * size;
        return packageMapper.selectByPage(offset, size);
    }
    
    /**
     * 获取套餐总数
     * @return 总数
     */
    public int getPackageCount() {
        return packageMapper.countAll();
    }
    
    /**
     * 更新套餐状态
     * @param id 套餐ID
     * @param isEnabled 是否启用
     * @return 是否成功
     */
    public boolean updatePackageStatus(Long id, Integer isEnabled) {
        PackageInfo packageInfo = packageMapper.selectById(id);
        if (packageInfo == null) {
            throw new RuntimeException("套餐不存在，ID: " + id);
        }
        
        return packageMapper.updateStatus(id, isEnabled) > 0;
    }
    
    /**
     * 根据时长查询套餐
     * @param durationMinutes 时长（分钟）
     * @return 套餐列表
     */
    public List<PackageInfo> getPackagesByDuration(Integer durationMinutes) {
        return packageMapper.selectByDuration(durationMinutes);
    }
    
    /**
     * 启用套餐
     * @param id 套餐ID
     * @return 是否成功
     */
    public boolean enablePackage(Long id) {
        return updatePackageStatus(id, 1);
    }
    
    /**
     * 禁用套餐
     * @param id 套餐ID
     * @return 是否成功
     */
    public boolean disablePackage(Long id) {
        return updatePackageStatus(id, 0);
    }
    
    /**
     * 批量更新套餐排序
     * @param packages 套餐列表（包含ID和sortOrder）
     * @return 是否成功
     */
    public boolean updatePackageSort(List<PackageInfo> packages) {
        boolean allSuccess = true;
        for (PackageInfo packageInfo : packages) {
            if (packageInfo.getId() != null && packageInfo.getSortOrder() != null) {
                boolean success = packageMapper.update(packageInfo) > 0;
                if (!success) {
                    allSuccess = false;
                }
            }
        }
        return allSuccess;
    }
}
