package com.mlops.billing.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("quota_account")
public class QuotaAccount {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private Long balance;

    /** 冻结中的额度（预扣但未最终确认） */
    private Long frozen;

    @Version
    private Integer version;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
