package com.bank.workflow.businesstrip;

import com.bank.workflow.businesstrip.dto.ApprovalRequest;
import com.bank.workflow.businesstrip.dto.RejectRequest;
import com.bank.workflow.businesstrip.dto.TaskDto;
import com.bank.workflow.common.ApiResponse;
import com.bank.workflow.common.CurrentUserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API task phê duyệt đi công tác. */
@Tag(name = "3. Phê duyệt (Task)", description = "Task chờ duyệt của tôi, phê duyệt / từ chối")
@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final BusinessTripService service;

    public TaskController(BusinessTripService service) {
        this.service = service;
    }

    @Operation(summary = "Danh sách task chờ duyệt của tôi (theo X-User-Role)")
    @GetMapping("/my")
    public ApiResponse<List<TaskDto>> myTasks() {
        return ApiResponse.ok(service.myTasks(CurrentUserContext.require()));
    }

    @Operation(summary = "Phê duyệt task")
    @PostMapping("/{taskId}/approve")
    public ApiResponse<Void> approve(@PathVariable String taskId,
                                     @RequestBody(required = false) ApprovalRequest request) {
        String comment = request != null ? request.comment() : null;
        service.approve(taskId, comment, CurrentUserContext.require());
        return ApiResponse.ok(null, "Đã phê duyệt task " + taskId);
    }

    @Operation(summary = "Từ chối task (bắt buộc nêu lý do)")
    @PostMapping("/{taskId}/reject")
    public ApiResponse<Void> reject(@PathVariable String taskId,
                                    @Valid @RequestBody RejectRequest request) {
        service.reject(taskId, request.reason(), CurrentUserContext.require());
        return ApiResponse.ok(null, "Đã từ chối task " + taskId);
    }
}
