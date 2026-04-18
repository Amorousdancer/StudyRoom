package com.example.studyroom.mapper;

import com.example.studyroom.entity.Seat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 位置Mapper接口
 */
@Mapper
public interface SeatMapper {
    
    /**
     * 插入位置
     * @param seat 位置对象
     * @return 影响行数
     */
    int insert(Seat seat);
    
    /**
     * 根据ID删除位置
     * @param id 位置ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 更新位置
     * @param seat 位置对象
     * @return 影响行数
     */
    int update(Seat seat);
    
    /**
     * 根据ID查询位置
     * @param id 位置ID
     * @return 位置对象
     */
    Seat selectById(@Param("id") Long id);

    /**
     * 根据ID查询位置（悲观锁）
     * @param id 位置ID
     * @return 位置对象
     */
    Seat selectByIdForUpdate(@Param("id") Long id);
    
    /**
     * 查询所有位置
     * @return 位置列表
     */
    List<Seat> selectAll();
    
    /**
     * 根据位置编号查询位置
     * @param seatNumber 位置编号
     * @return 位置对象
     */
    Seat selectBySeatNumber(@Param("seatNumber") String seatNumber);
    
    /**
     * 根据状态查询位置
     * @param status 状态
     * @return 位置列表
     */
    List<Seat> selectByStatus(@Param("status") Integer status);
    
    /**
     * 根据区域查询位置
     * @param area 区域
     * @return 位置列表
     */
    List<Seat> selectByArea(@Param("area") String area);
    
    /**
     * 分页查询位置
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 位置列表
     */
    List<Seat> selectByPage(@Param("offset") int offset, @Param("limit") int limit);
    
    /**
     * 统计位置总数
     * @return 总数
     */
    int countAll();
}
