package com.bank.workflow.businesstrip;

import com.bank.workflow.businesstrip.domain.BusinessTripStatus;
import com.bank.workflow.businesstrip.dto.BusinessTripDetailDto;
import com.bank.workflow.businesstrip.dto.BusinessTripDto;
import com.bank.workflow.businesstrip.dto.CreateBusinessTripRequest;
import com.bank.workflow.common.ApiResponse;
import com.bank.workflow.common.CurrentUserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API trình & tra cứu đơn đi công tác. */
@Tag(name = "2. Đi công tác", description = "Tạo & tra cứu đơn đi công tác")
@RestController
@RequestMapping("/api/v1/business-trips")
public class BusinessTripController {

    private final BusinessTripService service;

    public BusinessTripController(BusinessTripService service) {
        this.service = service;
    }

    @Operation(summary = "Tạo đơn đi công tác & khởi động quy trình duyệt",
            description = "Yêu cầu header X-User-Id (và X-User-Role).")
    @PostMapping
    public ApiResponse<BusinessTripDto> create(@Valid @RequestBody CreateBusinessTripRequest request) {
        return ApiResponse.ok(service.create(request, CurrentUserContext.require()), "Đã tạo đơn đi công tác");
    }

    @Operation(summary = "Danh sách đơn đi công tác (lọc theo trạng thái / người trình)")
    @GetMapping
    public ApiResponse<List<BusinessTripDto>> list(
            @Parameter(description = "PENDING / APPROVED / REJECTED")
            @RequestParam(required = false) BusinessTripStatus status,
            @RequestParam(required = false) String requesterId) {
        return ApiResponse.ok(service.list(status, requesterId));
    }

    @Operation(summary = "Chi tiết đơn: thông tin + task hiện tại + lịch sử duyệt")
    @GetMapping("/{id}")
    public ApiResponse<BusinessTripDetailDto> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.getDetail(id));
    }
}
