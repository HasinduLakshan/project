package com.construction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class PackageRequest {
    @NotNull(message = "Project type ID is required")
    private Long projectTypeId;

    @NotBlank(message = "Package name is required")
    private String packageName;

    private String description;

    @NotNull(message = "Minimum land size is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Minimum land size must be greater than 0")
    private BigDecimal minLandSize;

    @NotNull(message = "Maximum land size is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Maximum land size must be greater than 0")
    private BigDecimal maxLandSize;

    @NotNull(message = "Timeline is required")
    private Integer timelineDays;

    @NotNull(message = "Base price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Base price must be greater than 0")
    private BigDecimal basePrice;

    @NotNull(message = "Price per sq ft is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price per sq ft must be greater than 0")
    private BigDecimal pricePerSqft;

    public Long getProjectTypeId() {
        return projectTypeId;
    }

    public void setProjectTypeId(Long projectTypeId) {
        this.projectTypeId = projectTypeId;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getMinLandSize() {
        return minLandSize;
    }

    public void setMinLandSize(BigDecimal minLandSize) {
        this.minLandSize = minLandSize;
    }

    public BigDecimal getMaxLandSize() {
        return maxLandSize;
    }

    public void setMaxLandSize(BigDecimal maxLandSize) {
        this.maxLandSize = maxLandSize;
    }

    public Integer getTimelineDays() {
        return timelineDays;
    }

    public void setTimelineDays(Integer timelineDays) {
        this.timelineDays = timelineDays;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public BigDecimal getPricePerSqft() {
        return pricePerSqft;
    }

    public void setPricePerSqft(BigDecimal pricePerSqft) {
        this.pricePerSqft = pricePerSqft;
    }
}