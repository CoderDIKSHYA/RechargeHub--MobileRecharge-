package com.capg.RechargeHub.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** ================================================================
 * AUTHOR  : Dikshya Runuwal
 * CLASS   : Recharge
 * DESCRIPTION:
 *   JPA entity representing a mobile recharge transaction.
 *   Maps to the "recharges" table in the Oracle database.
 *   Tracks user, operator, plan, mobile number, amount, and status.
 *   Timestamps are auto-managed via JPA lifecycle callbacks.
 * ================================================================ */
@Entity
@Table(name = "recharges")
public class Recharge {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "recharge_seq_gen")
    @SequenceGenerator(name = "recharge_seq_gen", sequenceName = "recharge_seq", allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long operatorId;

    @Column(nullable = false)
    private Long planId;

    @Column(nullable = false)
    private String mobileNumber;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /* ================================================================
     * CONSTRUCTOR: Recharge (no-args)
     * DESCRIPTION:
     *   Default no-argument constructor required by JPA specification.
     * ================================================================ */
    public Recharge() {}

    /* ================================================================
     * CONSTRUCTOR: Recharge (parameterized)
     * DESCRIPTION:
     *   Creates a new Recharge instance with all required fields.
     *   Used by the service layer when creating a new recharge record.
     * ================================================================ */
    public Recharge(Long userId, Long operatorId, Long planId,
                    String mobileNumber, BigDecimal amount, String status) {
        this.userId = userId;
        this.operatorId = operatorId;
        this.planId = planId;
        this.mobileNumber = mobileNumber;
        this.amount = amount;
        this.status = status;
    }

    /* ================================================================
     * METHOD: onCreate
     * DESCRIPTION:
     *   JPA lifecycle callback invoked before the entity is persisted.
     *   Automatically sets createdAt and updatedAt timestamps.
     * ================================================================ */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /* ================================================================
     * METHOD: onUpdate
     * DESCRIPTION:
     *   JPA lifecycle callback invoked before the entity is updated.
     *   Automatically refreshes the updatedAt timestamp.
     * ================================================================ */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getOperatorId() { return operatorId; }
    public Long getPlanId() { return planId; }
    public String getMobileNumber() { return mobileNumber; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setId(Long id) { this.id = id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setOperatorId(Long operatorId) { this.operatorId = operatorId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public void setStatus(String status) { this.status = status; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
