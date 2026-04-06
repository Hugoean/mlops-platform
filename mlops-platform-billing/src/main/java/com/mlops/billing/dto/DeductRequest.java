package com.mlops.billing.dto;

import lombok.Data;

@Data
public class DeductRequest {

    private Long userId;
    private Long appId;
    private Integer tokensConsumed;
}
