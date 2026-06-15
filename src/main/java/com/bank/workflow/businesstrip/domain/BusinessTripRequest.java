package com.bank.workflow.businesstrip.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Đơn đi công tác - dữ liệu nghiệp vụ.
 * Liên kết với process instance của Flowable qua {@link #processInstanceId};
 * trạng thái duyệt do engine điều khiển, bảng này phục vụ truy vấn & báo cáo.
 */
@Entity
@Table(name = "business_trip_request")
public class BusinessTripRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mã cán bộ trình đơn (từ header X-User-Id). */
    @Column(nullable = false)
    private String requesterId;

    private String requesterName;

    @Column(nullable = false)
    private String destination;

    @Column(nullable = false, length = 1000)
    private String purpose;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    /** Chi phí dự kiến (VND). */
    @Column(nullable = false)
    private Long estimatedCost;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BusinessTripStatus status = BusinessTripStatus.PENDING;

    /** Id process instance Flowable đang xử lý đơn này. */
    private String processInstanceId;

    @Column(length = 1000)
    private String rejectReason;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    // --- getters / setters ---

    public Long getId() {
        return id;
    }

    public String getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(String requesterId) {
        this.requesterId = requesterId;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Long getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(Long estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public BusinessTripStatus getStatus() {
        return status;
    }

    public void setStatus(BusinessTripStatus status) {
        this.status = status;
    }

    public String getProcessInstanceId() {
        return processInstanceId;
    }

    public void setProcessInstanceId(String processInstanceId) {
        this.processInstanceId = processInstanceId;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
