package com.example.studyroom.controller;

import com.example.studyroom.entity.AlipayUser;
import com.example.studyroom.entity.User;
import com.example.studyroom.security.UserPrincipal;
import com.example.studyroom.service.AlipayUserService;
import com.example.studyroom.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/alipay")
public class AlipayController {

    @Autowired
    private AlipayUserService alipayUserService;

    @Autowired
    private UserService userService;

    /**
     * 模拟支付宝支付
     * 前端传入 account（手机号）、paymentPassword、amount
     */
    @PostMapping("/pay")
    public ResponseEntity<Map<String, Object>> pay(
            @RequestBody Map<String, Object> requestBody,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        Map<String, Object> response = new HashMap<>();
        try {
            String account = (String) requestBody.get("account");
            String paymentPassword = (String) requestBody.get("paymentPassword");
            java.math.BigDecimal amount = new java.math.BigDecimal(requestBody.get("amount").toString());

            if (account == null || account.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "支付宝账号不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            if (paymentPassword == null || paymentPassword.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "支付密码不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            if (amount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
                response.put("success", false);
                response.put("message", "支付金额必须大于0");
                return ResponseEntity.badRequest().body(response);
            }

            boolean success = alipayUserService.pay(account, paymentPassword, currentUser.getId(), amount);
            if (success) {
                User user = userService.getUserById(currentUser.getId());
                response.put("success", true);
                response.put("message", "支付成功");
                response.put("data", user);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "支付失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 查询指定支付宝账户信息
     */
    @GetMapping("/account-info")
    public ResponseEntity<Map<String, Object>> getAccountInfo(@RequestParam String account) {
        Map<String, Object> response = new HashMap<>();
        try {
            AlipayUser alipayUser = alipayUserService.getAccountInfo(account);
            if (alipayUser == null) {
                response.put("success", false);
                response.put("message", "支付宝账号不存在");
                return ResponseEntity.badRequest().body(response);
            }
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", alipayUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
