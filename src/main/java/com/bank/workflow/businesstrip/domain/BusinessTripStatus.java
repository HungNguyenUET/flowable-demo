package com.bank.workflow.businesstrip.domain;

/** Trạng thái đơn đi công tác. */
public enum BusinessTripStatus {
    /** Đang chờ phê duyệt. */
    PENDING,
    /** Đã được duyệt. */
    APPROVED,
    /** Bị từ chối. */
    REJECTED
}
