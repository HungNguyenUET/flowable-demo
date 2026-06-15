package com.bank.workflow.businesstrip.dto;

import java.util.List;

/** Chi tiết đơn đi công tác: thông tin đơn + task hiện tại + lịch sử duyệt. */
public record BusinessTripDetailDto(
        BusinessTripDto trip,
        List<TaskDto> currentTasks,
        List<ApprovalHistoryDto> history
) {
}
