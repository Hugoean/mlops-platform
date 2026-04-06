package com.mlops.billing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mlops.billing.entity.ApiCallRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ApiCallRecordMapper extends BaseMapper<ApiCallRecord> {
}
