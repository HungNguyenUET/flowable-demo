package com.bank.workflow.workflow;

import com.bank.workflow.common.ApiResponse;
import com.bank.workflow.workflow.dto.DeploymentResultDto;
import com.bank.workflow.workflow.dto.ProcessDefinitionDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Quản lý định nghĩa workflow (deploy/thêm/sửa/xóa file BPMN). */
@Tag(name = "1. Quản lý Workflow", description = "Deploy, liệt kê, xem, xóa định nghĩa workflow (BPMN)")
@RestController
@RequestMapping("/api/v1/workflows")
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @Operation(summary = "Deploy file BPMN (thêm mới hoặc cập nhật - tự tạo version)")
    @PostMapping(value = "/deploy", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<DeploymentResultDto> deploy(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(workflowService.deploy(file), "Deploy thành công");
    }

    @Operation(summary = "Danh sách định nghĩa workflow")
    @GetMapping
    public ApiResponse<List<ProcessDefinitionDto>> list(
            @RequestParam(name = "latestOnly", defaultValue = "true") boolean latestOnly) {
        return ApiResponse.ok(workflowService.listDefinitions(latestOnly));
    }

    @Operation(summary = "Chi tiết một định nghĩa workflow")
    @GetMapping("/{definitionId}")
    public ApiResponse<ProcessDefinitionDto> get(@PathVariable String definitionId) {
        return ApiResponse.ok(workflowService.getDefinition(definitionId));
    }

    @Operation(summary = "Lấy nội dung BPMN XML của một định nghĩa")
    @GetMapping(value = "/{definitionId}/xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String getXml(@PathVariable String definitionId) {
        return workflowService.getDefinitionXml(definitionId);
    }

    @Operation(summary = "Xóa một deployment (cascade=true để xóa cả instance & lịch sử)")
    @DeleteMapping("/{deploymentId}")
    public ApiResponse<Void> delete(@PathVariable String deploymentId,
                                    @RequestParam(name = "cascade", defaultValue = "false") boolean cascade) {
        workflowService.deleteDeployment(deploymentId, cascade);
        return ApiResponse.ok(null, "Đã xóa deployment " + deploymentId);
    }
}
