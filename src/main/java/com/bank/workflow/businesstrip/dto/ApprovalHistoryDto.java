package com.bank.workflow.businesstrip.dto;

import java.util.Date;

/** Một bước trong lịch sử phê duyệt (task đã hoàn thành). */
public record ApprovalHistoryDto(
        String taskName,
        String assignee,
        Date startTime,
        Date endTime,
        String comment
) {
}
