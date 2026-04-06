package com.mlops.billing.controller;

import com.mlops.billing.dto.DeductRequest;
import com.mlops.billing.dto.DeductResponse;
import com.mlops.billing.service.BillingService;
import com.mlops.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/billing")
@RequiredArgsConstructor
public class BillingController {

    private final BillingService billingService;

    /**
     * 扣减额度
     * userId 由网关注入的 X-User-Id header 覆盖，防止客户端伪造
     */
    @PostMapping("/deduct")
    public Result<DeductResponse> deduct(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody DeductRequest request) {
        request.setUserId(userId);
        return Result.success(billingService.deduct(request));
    }

    /**
     * 查询余额
     */
    @GetMapping("/balance")
    public Result<Long> balance(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(billingService.getBalance(userId));
    }

    /**
     * 充值（管理端或内部调用）
     */
    @PostMapping("/recharge")
    public Result<Long> recharge(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam Long amount) {
        return Result.success(billingService.recharge(userId, amount));
    }
}
