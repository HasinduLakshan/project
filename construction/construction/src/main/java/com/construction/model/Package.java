package com.construction.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "packages")
public class Package {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "package_id")
    private Long packageId;

    @ManyToOne
    @JoinColumn(name = "project_type_id")
    private ProjectType projectType;

    @Column(name = "package_name", nullable = false)
    private String packageName;

    private String description;

    @Column(name = "min_land_size")
    private BigDecimal minLandSize;

    @Column(name = "max_land_size")
    private BigDecimal maxLandSize;

    @Column(name = "timeline_days")
    private Integer timelineDays;

    @Column(name = "base_price")
    private BigDecimal basePrice;

    @Column(name = "price_per_sqft")
    private BigDecimal pricePerSqft;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters and Setters
    public Long getPackageId() { return packageId; }
    public void setPackageId(Long packageId) { this.packageId = packageId; }

    public ProjectType getProjectType() { return projectType; }
    public void setProjectType(ProjectType projectType) { this.projectType = projectType; }

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getMinLandSize() { return minLandSize; }
    public void setMinLandSize(BigDecimal minLandSize) { this.minLandSize = minLandSize; }

    public BigDecimal getMaxLandSize() { return maxLandSize; }
    public void setMaxLandSize(BigDecimal maxLandSize) { this.maxLandSize = maxLandSize; }

    public Integer getTimelineDays() { return timelineDays; }
    public void setTimelineDays(Integer timelineDays) { this.timelineDays = timelineDays; }

    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }

    public BigDecimal getPricePerSqft() { return pricePerSqft; }
    public void setPricePerSqft(BigDecimal pricePerSqft) { this.pricePerSqft = pricePerSqft; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}