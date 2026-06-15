package com.bank.workflow.businesstrip.dto;

import com.bank.workflow.businesstrip.domain.BusinessTripRequest;
import com.bank.workflow.businesstrip.domain.BusinessTripStatus;

import java.time.Instant;
import java.time.LocalDate;

/** Thông tin đơn đi công tác trả về cho client. */
public record BusinessTripDto(
        Long id,
        String requesterId,
        String requesterName,
        String destination,
        String purpose,
        LocalDate startDate,
        LocalDate endDate,
        Long estimatedCost,
        BusinessTripStatus status,
        String processInstanceId,
        String rejectReason,
        Instant createdAt,
        Instant updatedAt
) {
    public static BusinessTripDto from(BusinessTripRequest e) {
        return new BusinessTripDto(
                e.getId(),
                e.getRequesterId(),
                e.getRequesterName(),
                e.getDestination(),
                e.getPurpose(),
                e.getStartDate(),
                e.getEndDate(),
                e.getEstimatedCost(),
                e.getStatus(),
                e.getProcessInstanceId(),
                e.getRejectReason(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
