package com.construction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class UserSelectionRequest {
    @NotNull
    private Long projectTypeId;
    @NotNull
    private Long packageId;
    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal landSize;
    private String userNotice;
}