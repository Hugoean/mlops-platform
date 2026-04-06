package com.mlops.billing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DeductResponse {

    private Boolean success;
    private Long remainBalance;
}
