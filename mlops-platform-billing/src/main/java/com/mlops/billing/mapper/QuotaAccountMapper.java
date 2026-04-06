package com.mlops.billing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mlops.billing.entity.QuotaAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface QuotaAccountMapper extends BaseMapper<QuotaAccount> {

    /**
     * 充值：余额累加（不存在则插入），用于 recharge 接口同步写库
     */
    @Update("INSERT INTO quota_account (user_id, balance, version, updated_at) " +
            "VALUES (#{userId}, #{amount}, 0, NOW()) " +
            "ON DUPLICATE KEY UPDATE balance = balance + #{amount}, updated_at = NOW()")
    int rechargeBalance(@Param("userId") Long userId, @Param("amount") Long amount);
}
