package com.example.studyroom.mapper;

import com.example.studyroom.entity.PackageInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 套餐Mapper接口
 */
@Mapper
public interface PackageMapper {
    
    /**
     * 插入套餐
     * @param packageInfo 套餐对象
     * @return 影响行数
     */
    int insert(PackageInfo packageInfo);
    
    /**
     * 根据ID删除套餐
     * @param id 套餐ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 更新套餐
     * @param packageInfo 套餐对象
     * @return 影响行数
     */
    int update(PackageInfo packageInfo);
    
    /**
     * 根据ID查询套餐
     * @param id 套餐ID
     * @return 套餐对象
     */
    PackageInfo selectById(@Param("id") Long id);
    
    /**
     * 查询所有套餐
     * @return 套餐列表
     */
    List<PackageInfo> selectAll();
    
    /**
     * 查询启用的套餐
     * @return 套餐列表
     */
    List<PackageInfo> selectEnabled();
    
    /**
     * 根据状态查询套餐
     * @param isEnabled 是否启用
     * @return 套餐列表
     */
    List<PackageInfo> selectByStatus(@Param("isEnabled") Integer isEnabled);
    
    /**
     * 分页查询套餐
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 套餐列表
     */
    List<PackageInfo> selectByPage(@Param("offset") int offset, @Param("limit") int limit);
    
    /**
     * 统计套餐总数
     * @return 总数
     */
    int countAll();
    
    /**
     * 更新套餐状态
     * @param id 套餐ID
     * @param isEnabled 是否启用
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("isEnabled") Integer isEnabled);
    
    /**
     * 根据时长查询套餐
     * @param durationMinutes 时长（分钟）
     * @return 套餐列表
     */
    List<PackageInfo> selectByDuration(@Param("durationMinutes") Integer durationMinutes);
}
