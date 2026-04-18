package com.example.studyroom.service;

import com.example.studyroom.entity.Seat;
import com.example.studyroom.entity.User;
import com.example.studyroom.mapper.OrderMapper;
import com.example.studyroom.mapper.SeatMapper;
import com.example.studyroom.mapper.UserMapper;
import com.example.studyroom.mapper.SeatUsageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ReportService {
    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SeatUsageMapper seatUsageMapper;

    private LocalDateTime toDateTime(Object obj) {
        if (obj instanceof Timestamp) {
            return ((Timestamp) obj).toLocalDateTime();
        } else if (obj instanceof LocalDateTime) {
            return (LocalDateTime) obj;
        } else {
            return (LocalDateTime) obj;
        }
    }

    public Map<String, Object> getRevenueReport(String startDate, String endDate, String groupBy) {
        Map<String, Object> result = new HashMap<>();
        LocalDateTime start = startDate != null ?
            LocalDate.parse(startDate).atStartOfDay() :
            LocalDate.now().minusDays(30).atStartOfDay();
        LocalDateTime end = endDate != null ?
            LocalDate.parse(endDate).atTime(23, 59, 59) :
            LocalDate.now().atTime(23, 59, 59);
        List<Map<String, Object>> revenueData = new ArrayList<>();
        if ("day".equals(groupBy)) {
            List<Map<String, Object>> orders = orderMapper.findCompletedOrdersBetween(start, end);
            Map<LocalDate, Double> dailyRevenue = new TreeMap<>();
            for (Map<String, Object> order : orders) {
                Object createTimeObj = order.get("create_time");
                Object amountObj = order.get("total_amount");
                Object refundObj = order.get("refund_amount");
                if (createTimeObj != null && amountObj != null) {
                    LocalDateTime createTime = toDateTime(createTimeObj);
                    double amount = ((Number) amountObj).doubleValue();
                    double refund = refundObj != null ? ((Number) refundObj).doubleValue() : 0;
                    LocalDate date = createTime.toLocalDate();
                    dailyRevenue.merge(date, amount - refund, Double::sum);
                }
            }
            for (Map.Entry<LocalDate, Double> entry : dailyRevenue.entrySet()) {
                Map<String, Object> item = new HashMap<>();
                item.put("date", entry.getKey().toString());
                item.put("revenue", entry.getValue());
                revenueData.add(item);
            }
        }
        Double totalRevenue = orderMapper.sumRevenueBetween(start, end);
        Long totalOrders = orderMapper.countCompletedOrdersBetween(start, end);

        result.put("data", revenueData);
        result.put("totalRevenue", totalRevenue != null ? totalRevenue : 0);
        result.put("totalOrders", totalOrders != null ? totalOrders : 0);
        result.put("daysInRange", java.time.Duration.between(start, end).toDays() + 1);
        result.put("startDate", start.toLocalDate().toString());
        result.put("endDate", end.toLocalDate().toString());
        return result;
    }
    public Map<String, Object> getCustomerFlowReport(String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();
        LocalDateTime start = startDate != null ?
            LocalDate.parse(startDate).atStartOfDay() :
            LocalDate.now().minusDays(30).atStartOfDay();
        LocalDateTime end = endDate != null ?
            LocalDate.parse(endDate).atTime(23, 59, 59) :
            LocalDate.now().atTime(23, 59, 59);
        List<Map<String, Object>> flowData = new ArrayList<>();
        List<Map<String, Object>> usages = seatUsageMapper.findUsagesBetween(start, end);
        Map<LocalDate, Set<Long>> dailyUsers = new TreeMap<>();
        for (Map<String, Object> usage : usages) {
            Object startTimeObj = usage.get("start_time");
            Object userIdObj = usage.get("user_id");
            if (startTimeObj != null && userIdObj != null) {
                LocalDateTime startTime = toDateTime(startTimeObj);
                Long userId = ((Number) userIdObj).longValue();
                LocalDate date = startTime.toLocalDate();
                dailyUsers.computeIfAbsent(date, k -> new HashSet<>()).add(userId);
            }
        }
        for (Map.Entry<LocalDate, Set<Long>> entry : dailyUsers.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("date", entry.getKey().toString());
            item.put("visitors", entry.getValue().size());
            flowData.add(item);
        }
        Long totalVisitors = seatUsageMapper.countDistinctUsersBetween(start, end);
        Double avgDailyVisitors = flowData.isEmpty() ? 0 :
            (double) totalVisitors / flowData.size();
        result.put("data", flowData);
        result.put("totalVisitors", totalVisitors != null ? totalVisitors : 0);
        result.put("avgDailyVisitors", Math.round(avgDailyVisitors * 100) / 100.0);
        result.put("daysInRange", java.time.Duration.between(start, end).toDays() + 1);
        result.put("startDate", start.toLocalDate().toString());
        result.put("endDate", end.toLocalDate().toString());
        return result;
    }
    public Map<String, Object> getSeatUtilizationReport(String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();
        LocalDateTime start = startDate != null ?
            LocalDate.parse(startDate).atStartOfDay() :
            LocalDate.now().minusDays(30).atStartOfDay();
        LocalDateTime end = endDate != null ?
            LocalDate.parse(endDate).atTime(23, 59, 59) :
            LocalDate.now().atTime(23, 59, 59);
        List<Map<String, Object>> seatData = new ArrayList<>();
        List<Seat> seats = seatMapper.selectAll();
        long totalSeats = seats.size();

        long daysInRange = java.time.Duration.between(start, end).toDays() + 1;
        for (Seat seat : seats) {
            if (seat.getIsEnabled() == null || seat.getIsEnabled() != 1) continue;
            Long seatId = seat.getId();
            Long usageMinutes = seatUsageMapper.sumUsageMinutesBySeat(seatId, start, end);
            String seatNumber = seat.getSeatNumber();
            String seatName = seat.getSeatName();
            long totalAvailableMinutes = 16 * 60 * daysInRange;
            double utilizationRate = usageMinutes != null && totalAvailableMinutes > 0 ?
                (double) usageMinutes / totalAvailableMinutes * 100 : 0;
            Map<String, Object> item = new HashMap<>();
            item.put("seatId", seatId);
            item.put("seatNumber", seatNumber);
            item.put("seatName", seatName != null ? seatName : seatNumber);
            item.put("usageMinutes", usageMinutes != null ? usageMinutes : 0);
            item.put("utilizationRate", Math.round(utilizationRate * 100) / 100.0);
            seatData.add(item);
        }
        seatData.sort((a, b) -> Double.compare(
            (Double) b.get("utilizationRate"),
            (Double) a.get("utilizationRate")
        ));
        Double avgUtilization = seatData.stream()
            .mapToDouble(d -> (Double) d.get("utilizationRate"))
            .average()
            .orElse(0);
        result.put("data", seatData);
        result.put("totalSeats", totalSeats);
        result.put("enabledSeats", seats.stream().filter(s -> s.getIsEnabled() != null && s.getIsEnabled() == 1).count());
        result.put("avgUtilization", Math.round(avgUtilization * 100) / 100.0);
        result.put("daysInRange", daysInRange);
        result.put("startDate", start.toLocalDate().toString());
        result.put("endDate", end.toLocalDate().toString());
        return result;
    }
    public Map<String, Object> getUserActivityReport(String startDate, String endDate) {
        Map<String, Object> result = new HashMap<>();
        LocalDateTime start = startDate != null ?
            LocalDate.parse(startDate).atStartOfDay() :
            LocalDate.now().minusDays(30).atStartOfDay();
        LocalDateTime end = endDate != null ?
            LocalDate.parse(endDate).atTime(23, 59, 59) :
            LocalDate.now().atTime(23, 59, 59);
        List<Map<String, Object>> activityData = new ArrayList<>();
        List<User> users = userMapper.selectAll();
        for (User user : users) {
            Long userId = user.getId();
            String username = user.getUsername();
            Long orderCount = orderMapper.countByUserIdAndDateRange(userId, start, end);
            Long usageMinutes = seatUsageMapper.sumUsageMinutesByUser(userId, start, end);
            Double totalSpent = orderMapper.sumAmountByUserIdAndDateRange(userId, start, end);
            long oc = orderCount != null ? orderCount : 0;
            long um = usageMinutes != null ? usageMinutes : 0;
            double ts = totalSpent != null ? totalSpent : 0.00;
            if (oc == 0 && um == 0 && ts == 0) continue;
            Map<String, Object> item = new HashMap<>();
            item.put("userId", userId);
            item.put("username", username);
            item.put("orderCount", oc);
            item.put("usageMinutes", um);
            item.put("totalSpent", ts);
            activityData.add(item);
        }
        activityData.sort((a, b) -> Long.compare(
            (Long) b.get("usageMinutes"),
            (Long) a.get("usageMinutes")
        ));
        Long totalActiveUsers = (long) activityData.size();
        Double avgUsageMinutes = activityData.stream()
            .mapToLong(d -> (Long) d.get("usageMinutes"))
            .average()
            .orElse(0);
        result.put("data", activityData);
        result.put("totalActiveUsers", totalActiveUsers);
        result.put("avgUsageMinutes", Math.round(avgUsageMinutes));
        result.put("daysInRange", java.time.Duration.between(start, end).toDays() + 1);
        result.put("startDate", start.toLocalDate().toString());
        result.put("endDate", end.toLocalDate().toString());
        return result;
    }
    public Map<String, Object> getOverviewReport() {
        Map<String, Object> result = new HashMap<>();
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(23, 59, 59);
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        Double todayRevenue = orderMapper.sumRevenueBetween(todayStart, todayEnd);
        Long todayOrders = orderMapper.countCompletedOrdersBetween(todayStart, todayEnd);        Long todayVisitors = seatUsageMapper.countDistinctUsersBetween(todayStart, todayEnd);
        Double monthRevenue = orderMapper.sumRevenueBetween(monthStart, todayEnd);        Long monthOrders = orderMapper.countCompletedOrdersBetween(monthStart, todayEnd);
        int totalUsers = userMapper.countAll();
        int totalSeats = seatMapper.countAll();        int activeSeats = seatMapper.selectByStatus(2).size();
        result.put("todayRevenue", todayRevenue != null ? todayRevenue : 0);
        result.put("todayOrders", todayOrders != null ? todayOrders : 0);
        result.put("todayVisitors", todayVisitors != null ? todayVisitors : 0);
        result.put("monthRevenue", monthRevenue != null ? monthRevenue : 0);
        result.put("monthOrders", monthOrders != null ? monthOrders : 0);
        result.put("totalUsers", totalUsers);
        result.put("totalSeats", totalSeats);
        result.put("activeSeats", activeSeats);
        return result;
    }
}