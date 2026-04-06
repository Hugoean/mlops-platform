package com.mlops.billing.service;

import com.mlops.billing.dto.DeductRequest;
import com.mlops.billing.dto.DeductResponse;

public interface BillingService {

    /**
     * 原子扣减额度（Lua脚本）
     * 余额不足时抛出 BizException
     */
    DeductResponse deduct(DeductRequest request);

    /**
     * 查询当前余额，key 不存在返回 0
     */
    Long getBalance(Long userId);

    /**
     * 充值：INCRBY Redis + 写库
     */
    Long recharge(Long userId, Long amount);
}
