package com.example.studyroom.service;

import com.example.studyroom.entity.Seat;
import com.example.studyroom.mapper.SeatMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 位置服务类
 */
@Service
public class SeatService {
    
    @Autowired
    private SeatMapper seatMapper;
    
    /**
     * 添加位置
     * @param seat 位置对象
     * @return 是否成功
     */
    public boolean addSeat(Seat seat) {
        // 检查位置编号是否已存在
        Seat existingSeat = seatMapper.selectBySeatNumber(seat.getSeatNumber());
        if (existingSeat != null) {
            throw new RuntimeException("位置编号已存在: " + seat.getSeatNumber());
        }
        
        // 设置默认状态为空闲
        if (seat.getStatus() == null) {
            seat.setStatus(0);
        }
        
        // 设置默认类型为普通座位
        if (seat.getType() == null) {
            seat.setType(0);
        }
        
        return seatMapper.insert(seat) > 0;
    }
    
    /**
     * 删除位置
     * @param id 位置ID
     * @return 是否成功
     */
    public boolean deleteSeat(Long id) {
        Seat seat = seatMapper.selectById(id);
        if (seat == null) {
            throw new RuntimeException("位置不存在，ID: " + id);
        }
        
        // 检查位置是否被占用
        if (seat.getStatus() == 1) {
            throw new RuntimeException("位置正在使用中，无法删除");
        }
        
        return seatMapper.deleteById(id) > 0;
    }
    
    /**
     * 更新位置
     * @param seat 位置对象
     * @return 是否成功
     */
    public boolean updateSeat(Seat seat) {
        if (seat.getId() == null) {
            throw new RuntimeException("位置ID不能为空");
        }
        
        Seat existingSeat = seatMapper.selectById(seat.getId());
        if (existingSeat == null) {
            throw new RuntimeException("位置不存在，ID: " + seat.getId());
        }
        
        // 如果更新了位置编号，检查新编号是否已存在
        if (seat.getSeatNumber() != null && !seat.getSeatNumber().equals(existingSeat.getSeatNumber())) {
            Seat seatWithSameNumber = seatMapper.selectBySeatNumber(seat.getSeatNumber());
            if (seatWithSameNumber != null) {
                throw new RuntimeException("位置编号已存在: " + seat.getSeatNumber());
            }
        }
        
        return seatMapper.update(seat) > 0;
    }
    
    /**
     * 根据ID查询位置
     * @param id 位置ID
     * @return 位置对象
     */
    public Seat getSeatById(Long id) {
        return seatMapper.selectById(id);
    }
    
    /**
     * 查询所有位置
     * @return 位置列表
     */
    public List<Seat> getAllSeats() {
        return seatMapper.selectAll();
    }
    
    /**
     * 根据位置编号查询位置
     * @param seatNumber 位置编号
     * @return 位置对象
     */
    public Seat getSeatByNumber(String seatNumber) {
        return seatMapper.selectBySeatNumber(seatNumber);
    }
    
    /**
     * 根据状态查询位置
     * @param status 状态
     * @return 位置列表
     */
    public List<Seat> getSeatsByStatus(Integer status) {
        return seatMapper.selectByStatus(status);
    }
    
    /**
     * 根据区域查询位置
     * @param area 区域
     * @return 位置列表
     */
    public List<Seat> getSeatsByArea(String area) {
        return seatMapper.selectByArea(area);
    }
    
    /**
     * 分页查询位置
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @return 位置列表
     */
    public List<Seat> getSeatsByPage(int page, int size) {
        int offset = (page - 1) * size;
        return seatMapper.selectByPage(offset, size);
    }
    
    /**
     * 获取位置总数
     * @return 总数
     */
    public int getSeatCount() {
        return seatMapper.countAll();
    }
    
    /**
     * 更新位置状态
     * @param id 位置ID
     * @param status 新状态
     * @return 是否成功
     */
    public boolean updateSeatStatus(Long id, Integer status) {
        Seat seat = new Seat();
        seat.setId(id);
        seat.setStatus(status);
        return seatMapper.update(seat) > 0;
    }
}
