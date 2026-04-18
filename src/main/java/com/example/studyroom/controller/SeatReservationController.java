package com.example.studyroom.controller;

import com.example.studyroom.entity.Seat;
import com.example.studyroom.service.SeatReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 座位预约控制器
 */
@RestController
@RequestMapping("/api/seat-reservation")
public class SeatReservationController {

    @Autowired
    private SeatReservationService seatReservationService;

    /**
     * 预约座位
     * @param request 预约请求
     * @return 预约结果
     */
    @PostMapping("/reserve")
    public ResponseEntity<Map<String, Object>> reserveSeat(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long seatId = Long.valueOf(request.get("seatId").toString());
            Long packageId = Long.valueOf(request.get("packageId").toString());
            
            // 可选：预约时间
            LocalDateTime reservationTime = null;
            if (request.containsKey("reservationTime")) {
                String timeStr = request.get("reservationTime").toString();
                if (timeStr != null && !timeStr.isEmpty()) {
                    reservationTime = LocalDateTime.parse(timeStr);
                }
            }

            SeatReservationService.ReservationResult result = 
                seatReservationService.reserveSeat(userId, seatId, packageId, reservationTime);

            if (result.isSuccess()) {
                response.put("success", true);
                response.put("message", result.getMessage());
                response.put("data", result.getSeat());
                response.put("reservationTime", result.getTime());
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", result.getMessage());
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "预约失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 取消预约
     * @param request 取消预约请求
     * @return 取消结果
     */
    @PostMapping("/cancel")
    public ResponseEntity<Map<String, Object>> cancelReservation(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long seatId = Long.valueOf(request.get("seatId").toString());

            SeatReservationService.ReservationResult result = 
                seatReservationService.cancelReservation(userId, seatId);

            if (result.isSuccess()) {
                response.put("success", true);
                response.put("message", result.getMessage());
                response.put("data", result.getSeat());
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", result.getMessage());
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "取消预约失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 开始使用座位
     * @param request 开始使用请求
     * @return 开始使用结果
     */
    @PostMapping("/start-using")
    public ResponseEntity<Map<String, Object>> startUsingSeat(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long seatId = Long.valueOf(request.get("seatId").toString());

            SeatReservationService.ReservationResult result = 
                seatReservationService.startUsingSeat(userId, seatId);

            if (result.isSuccess()) {
                response.put("success", true);
                response.put("message", result.getMessage());
                response.put("data", result.getSeat());
                response.put("startTime", result.getTime());
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", result.getMessage());
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "开始使用失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 结束使用座位
     * @param request 结束使用请求
     * @return 结束使用结果
     */
    @PostMapping("/end-using")
    public ResponseEntity<Map<String, Object>> endUsingSeat(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            Long seatId = Long.valueOf(request.get("seatId").toString());

            SeatReservationService.ReservationResult result = 
                seatReservationService.endUsingSeat(userId, seatId);

            if (result.isSuccess()) {
                response.put("success", true);
                response.put("message", result.getMessage());
                response.put("data", result.getSeat());
                response.put("endTime", result.getTime());
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", result.getMessage());
                return ResponseEntity.badRequest().body(response);
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "结束使用失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取用户当前预约的座位
     * @param userId 用户ID
     * @return 座位信息
     */
    @GetMapping("/user/{userId}/current-seat")
    public ResponseEntity<Map<String, Object>> getUserCurrentSeat(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Seat seat = seatReservationService.getUserCurrentSeat(userId);
            if (seat != null) {
                response.put("success", true);
                response.put("message", "查询成功");
                response.put("data", seat);
            } else {
                response.put("success", true);
                response.put("message", "用户当前没有预约的座位");
                response.put("data", null);
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取座位当前状态
     * @param seatId 座位ID
     * @return 座位状态信息
     */
    @GetMapping("/seat/{seatId}/status")
    public ResponseEntity<Map<String, Object>> getSeatStatus(@PathVariable Long seatId) {
        Map<String, Object> response = new HashMap<>();
        try {
            SeatReservationService.SeatStatusInfo statusInfo = 
                seatReservationService.getSeatStatus(seatId);
            
            if (statusInfo != null) {
                response.put("success", true);
                response.put("message", "查询成功");
                response.put("data", statusInfo);
            } else {
                response.put("success", false);
                response.put("message", "座位不存在");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取所有座位的状态
     * @return 座位状态列表
     */
    @GetMapping("/seats/status")
    public ResponseEntity<Map<String, Object>> getAllSeatsStatus() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<SeatReservationService.SeatStatusInfo> statusList = 
                seatReservationService.getAllSeatsStatus();
            
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", statusList);
            response.put("total", statusList.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取空闲座位列表
     * @return 空闲座位列表
     */
    @GetMapping("/seats/available")
    public ResponseEntity<Map<String, Object>> getAvailableSeats() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<SeatReservationService.SeatStatusInfo> allStatus = 
                seatReservationService.getAllSeatsStatus();
            
            List<SeatReservationService.SeatStatusInfo> availableSeats = 
                allStatus.stream()
                    .filter(statusInfo -> !statusInfo.isOccupied() && 
                           statusInfo.getSeat().getIsEnabled() == 1)
                    .collect(java.util.stream.Collectors.toList());
            
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", availableSeats);
            response.put("total", availableSeats.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取已占用座位列表
     * @return 已占用座位列表
     */
    @GetMapping("/seats/occupied")
    public ResponseEntity<Map<String, Object>> getOccupiedSeats() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<SeatReservationService.SeatStatusInfo> allStatus = 
                seatReservationService.getAllSeatsStatus();
            
            List<SeatReservationService.SeatStatusInfo> occupiedSeats = 
                allStatus.stream()
                    .filter(SeatReservationService.SeatStatusInfo::isOccupied)
                    .collect(java.util.stream.Collectors.toList());
            
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", occupiedSeats);
            response.put("total", occupiedSeats.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
