package com.bank.workflow.businesstrip.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

/** Dữ liệu tạo đơn đi công tác. requesterId lấy từ header X-User-Id. */
public record CreateBusinessTripRequest(

        String requesterName,

        @NotBlank(message = "Nơi đến không được trống")
        String destination,

        @NotBlank(message = "Mục đích không được trống")
        String purpose,

        @NotNull(message = "Ngày đi không được trống")
        LocalDate startDate,

        @NotNull(message = "Ngày về không được trống")
        @Future(message = "Ngày về phải ở tương lai")
        LocalDate endDate,

        @NotNull(message = "Chi phí dự kiến không được trống")
        @PositiveOrZero(message = "Chi phí dự kiến phải >= 0")
        Long estimatedCost
) {
}
