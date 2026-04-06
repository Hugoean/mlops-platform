package com.mlops.billing.service.impl;

import com.mlops.billing.dto.DeductRequest;
import com.mlops.billing.dto.DeductResponse;
import com.mlops.billing.entity.ApiCallRecord;
import com.mlops.billing.mapper.ApiCallRecordMapper;
import com.mlops.billing.mapper.QuotaAccountMapper;
import com.mlops.billing.service.BillingService;
import com.mlops.common.exception.BizException;
import com.mlops.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {

    private final StringRedisTemplate stringRedisTemplate;
    private final QuotaAccountMapper quotaAccountMapper;
    private final ApiCallRecordMapper apiCallRecordMapper;

    private static final String QUOTA_KEY_PREFIX = "mlops:billing:quota:";

    private DefaultRedisScript<Long> deductScript;

    @PostConstruct
    public void initScripts() {
        deductScript = new DefaultRedisScript<>();
        deductScript.setLocation(new ClassPathResource("lua/deduct.lua"));
        deductScript.setResultType(Long.class);
    }

    @Override
    public DeductResponse deduct(DeductRequest request) {
        String key = QUOTA_KEY_PREFIX + request.getUserId();

        Long result = stringRedisTemplate.execute(
                deductScript,
                List.of(key),
                String.valueOf(request.getTokensConsumed())
        );

        boolean success = result != null && result != -1L;

        // 写调用记录
        ApiCallRecord record = new ApiCallRecord();
        record.setUserId(request.getUserId());
        record.setAppId(request.getAppId());
        record.setTokensConsumed(request.getTokensConsumed());
        record.setStatus(success ? 1 : 0);
        apiCallRecordMapper.insert(record);

        if (!success) {
            throw new BizException(ResultCode.INSUFFICIENT_BALANCE);
        }

        return new DeductResponse(true, result);
    }

    @Override
    public Long getBalance(Long userId) {
        String value = stringRedisTemplate.opsForValue().get(QUOTA_KEY_PREFIX + userId);
        return value == null ? 0L : Long.parseLong(value);
    }

    @Override
    public Long recharge(Long userId, Long amount) {
        // 1. Redis 原子累加
        Long newBalance = stringRedisTemplate.opsForValue().increment(QUOTA_KEY_PREFIX + userId, amount);

        // 2. 同步写库（INSERT ... ON DUPLICATE KEY UPDATE）
        quotaAccountMapper.rechargeBalance(userId, amount);

        log.info("recharge userId={} amount={} newBalance={}", userId, amount, newBalance);
        return newBalance;
    }
}
