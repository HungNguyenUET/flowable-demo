package com.bank.workflow.businesstrip.dto;

import jakarta.validation.constraints.NotBlank;

/** Yêu cầu từ chối task (bắt buộc nêu lý do). */
public record RejectRequest(
        @NotBlank(message = "Lý do từ chối không được trống")
        String reason
) {
}
