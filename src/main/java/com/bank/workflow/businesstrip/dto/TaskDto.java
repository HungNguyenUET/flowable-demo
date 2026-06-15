package com.bank.workflow.businesstrip.dto;

import java.util.Date;

/** Task phê duyệt đang chờ xử lý. */
public record TaskDto(
        String taskId,
        String name,
        String assignee,
        String processInstanceId,
        Long businessTripId,
        String requesterId,
        Long estimatedCost,
        Date createTime
) {
}
