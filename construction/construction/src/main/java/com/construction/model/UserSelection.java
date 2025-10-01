package com.construction.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_selections")
public class UserSelection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "selection_id")
    private Long selectionId;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "project_type_id")
    private ProjectType projectType;

    @ManyToOne
    @JoinColumn(name = "package_id")
    private Package selectedPackage;

    @Column(name = "land_size")
    private BigDecimal landSize;

    @Column(name = "timeline_days")
    private Integer timelineDays;

    @Column(name = "calculated_price")
    private BigDecimal calculatedPrice;

    @Column(name = "user_notice", columnDefinition = "TEXT")
    private String userNotice;

    private String status = "PENDING";

    @Column(name = "admin_verified")
    private Boolean adminVerified = false;

    @ManyToOne
    @JoinColumn(name = "verified_by")
    private User verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Getters and Setters
    public Long getSelectionId() { return selectionId; }
    public void setSelectionId(Long selectionId) { this.selectionId = selectionId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public ProjectType getProjectType() { return projectType; }
    public void setProjectType(ProjectType projectType) { this.projectType = projectType; }

    public Package getSelectedPackage() { return selectedPackage; }
    public void setSelectedPackage(Package selectedPackage) { this.selectedPackage = selectedPackage; }

    public BigDecimal getLandSize() { return landSize; }
    public void setLandSize(BigDecimal landSize) { this.landSize = landSize; }

    public Integer getTimelineDays() { return timelineDays; }
    public void setTimelineDays(Integer timelineDays) { this.timelineDays = timelineDays; }

    public BigDecimal getCalculatedPrice() { return calculatedPrice; }
    public void setCalculatedPrice(BigDecimal calculatedPrice) { this.calculatedPrice = calculatedPrice; }

    public String getUserNotice() { return userNotice; }
    public void setUserNotice(String userNotice) { this.userNotice = userNotice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Boolean getAdminVerified() { return adminVerified; }
    public void setAdminVerified(Boolean adminVerified) { this.adminVerified = adminVerified; }

    public User getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(User verifiedBy) { this.verifiedBy = verifiedBy; }

    public LocalDateTime getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(LocalDateTime verifiedAt) { this.verifiedAt = verifiedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}