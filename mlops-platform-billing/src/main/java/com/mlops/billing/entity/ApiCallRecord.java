package com.mlops.billing.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("api_call_record")
public class ApiCallRecord {

    /** 雪花ID，由 IdType.ASSIGN_ID 自动生成 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private Long appId;

    private Integer tokensConsumed;

    /** 0=失败, 1=成功 */
    private Integer status;

    /** 接口耗时，毫秒 */
    private Integer latencyMs;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
