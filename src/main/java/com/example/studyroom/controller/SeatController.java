package com.example.studyroom.controller;

import com.example.studyroom.entity.Seat;
import com.example.studyroom.security.UserPrincipal;
import com.example.studyroom.service.OperationLogService;
import com.example.studyroom.service.SeatService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 位置控制器
 */
@RestController
@RequestMapping("/api/seats")
public class SeatController {
    
    @Autowired
    private SeatService seatService;

    @Autowired
    private OperationLogService operationLogService;
    
    /**
     * 添加位置
     * @param seat 位置对象
     * @return 响应结果
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> addSeat(
            @RequestBody Seat seat,
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = seatService.addSeat(seat);
            if (success) {
                operationLogService.log(currentUser.getId(), "添加座位",
                    "添加座位: " + seat.getSeatNumber(), httpRequest);
                response.put("success", true);
                response.put("message", "位置添加成功");
                response.put("data", seat);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "位置添加失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 删除位置
     * @param id 位置ID
     * @return 响应结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteSeat(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = seatService.deleteSeat(id);
            if (success) {
                operationLogService.log(currentUser.getId(), "删除座位",
                    "删除座位ID: " + id, httpRequest);
                response.put("success", true);
                response.put("message", "位置删除成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "位置删除失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 更新位置
     * @param id 位置ID
     * @param seat 位置对象
     * @return 响应结果
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateSeat(
            @PathVariable Long id, @RequestBody Seat seat,
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            seat.setId(id);
            boolean success = seatService.updateSeat(seat);
            if (success) {
                operationLogService.log(currentUser.getId(), "更新座位",
                    "更新座位: " + seat.getSeatNumber() + " (" + seat.getSeatName() + ")", httpRequest);
                response.put("success", true);
                response.put("message", "位置更新成功");
                response.put("data", seat);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "位置更新失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据ID查询位置
     * @param id 位置ID
     * @return 响应结果
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getSeatById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Seat seat = seatService.getSeatById(id);
            if (seat != null) {
                response.put("success", true);
                response.put("message", "查询成功");
                response.put("data", seat);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "位置不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 查询所有位置
     * @return 响应结果
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllSeats() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Seat> seats = seatService.getAllSeats();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", seats);
            response.put("total", seats.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据位置编号查询位置
     * @param seatNumber 位置编号
     * @return 响应结果
     */
    @GetMapping("/number/{seatNumber}")
    public ResponseEntity<Map<String, Object>> getSeatByNumber(@PathVariable String seatNumber) {
        Map<String, Object> response = new HashMap<>();
        try {
            Seat seat = seatService.getSeatByNumber(seatNumber);
            if (seat != null) {
                response.put("success", true);
                response.put("message", "查询成功");
                response.put("data", seat);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "位置不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据状态查询位置
     * @param status 状态
     * @return 响应结果
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getSeatsByStatus(@PathVariable Integer status) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Seat> seats = seatService.getSeatsByStatus(status);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", seats);
            response.put("total", seats.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据区域查询位置
     * @param area 区域
     * @return 响应结果
     */
    @GetMapping("/area/{area}")
    public ResponseEntity<Map<String, Object>> getSeatsByArea(@PathVariable String area) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Seat> seats = seatService.getSeatsByArea(area);
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", seats);
            response.put("total", seats.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 分页查询位置
     * @param page 页码
     * @param size 每页大小
     * @return 响应结果
     */
    @GetMapping("/page")
    public ResponseEntity<Map<String, Object>> getSeatsByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Seat> seats = seatService.getSeatsByPage(page, size);
            int total = seatService.getSeatCount();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", seats);
            response.put("total", total);
            response.put("page", page);
            response.put("size", size);
            response.put("totalPages", (total + size - 1) / size);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 更新位置状态
     * @param id 位置ID
     * @param status 新状态
     * @return 响应结果
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateSeatStatus(
            @PathVariable Long id, @RequestParam Integer status,
            @AuthenticationPrincipal UserPrincipal currentUser,
            HttpServletRequest httpRequest) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = seatService.updateSeatStatus(id, status);
            if (success) {
                operationLogService.log(currentUser.getId(), "更新座位状态",
                    "座位ID: " + id + " 状态改为: " + status, httpRequest);
                response.put("success", true);
                response.put("message", "状态更新成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "状态更新失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
