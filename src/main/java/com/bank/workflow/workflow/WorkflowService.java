package com.bank.workflow.workflow;

import com.bank.workflow.common.ResourceNotFoundException;
import com.bank.workflow.workflow.dto.DeploymentResultDto;
import com.bank.workflow.workflow.dto.ProcessDefinitionDto;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Quản lý định nghĩa workflow (BPMN) thông qua Flowable {@link RepositoryService}.
 * Hỗ trợ deploy (thêm/cập nhật - tự versioning), liệt kê, xem chi tiết, xóa.
 */
@Service
public class WorkflowService {

    private final RepositoryService repositoryService;

    public WorkflowService(RepositoryService repositoryService) {
        this.repositoryService = repositoryService;
    }

    /**
     * Deploy một file BPMN. Nếu process key đã tồn tại, Flowable tự tạo version mới.
     */
    public DeploymentResultDto deploy(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (!StringUtils.hasText(filename)) {
            throw new IllegalArgumentException("Tên file không hợp lệ");
        }
        // Flowable chỉ deploy resource có đuôi .bpmn hoặc .bpmn20.xml
        String resourceName = filename;
        if (!resourceName.endsWith(".bpmn") && !resourceName.endsWith(".bpmn20.xml")) {
            resourceName = resourceName + ".bpmn20.xml";
        }

        try (InputStream in = file.getInputStream()) {
            Deployment deployment = repositoryService.createDeployment()
                    .name(filename)
                    .addInputStream(resourceName, in)
                    .deploy();
            return toDeploymentResult(deployment.getId());
        } catch (IOException e) {
            throw new IllegalArgumentException("Không đọc được file BPMN: " + e.getMessage(), e);
        }
    }

    /**
     * Danh sách định nghĩa workflow. Mặc định chỉ lấy version mới nhất của mỗi key.
     */
    public List<ProcessDefinitionDto> listDefinitions(boolean latestOnly) {
        var query = repositoryService.createProcessDefinitionQuery().orderByProcessDefinitionKey().asc();
        if (latestOnly) {
            query = query.latestVersion();
        }
        return query.list().stream().map(ProcessDefinitionDto::from).toList();
    }

    public ProcessDefinitionDto getDefinition(String definitionId) {
        return ProcessDefinitionDto.from(findDefinition(definitionId));
    }

    /** Lấy nội dung BPMN XML gốc của một definition. */
    public String getDefinitionXml(String definitionId) {
        ProcessDefinition pd = findDefinition(definitionId);
        try (InputStream in = repositoryService.getResourceAsStream(pd.getDeploymentId(), pd.getResourceName())) {
            if (in == null) {
                throw new ResourceNotFoundException("Không tìm thấy resource BPMN cho định nghĩa " + definitionId);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Không đọc được BPMN XML: " + e.getMessage(), e);
        }
    }

    /**
     * Xóa một deployment. cascade=true xóa cả process instance & lịch sử liên quan.
     */
    public void deleteDeployment(String deploymentId, boolean cascade) {
        long count = repositoryService.createDeploymentQuery().deploymentId(deploymentId).count();
        if (count == 0) {
            throw new ResourceNotFoundException("Không tìm thấy deployment " + deploymentId);
        }
        repositoryService.deleteDeployment(deploymentId, cascade);
    }

    private ProcessDefinition findDefinition(String definitionId) {
        ProcessDefinition pd = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(definitionId)
                .singleResult();
        if (pd == null) {
            throw new ResourceNotFoundException("Không tìm thấy định nghĩa workflow " + definitionId);
        }
        return pd;
    }

    private DeploymentResultDto toDeploymentResult(String deploymentId) {
        Deployment deployment = repositoryService.createDeploymentQuery().deploymentId(deploymentId).singleResult();
        List<ProcessDefinitionDto> defs = repositoryService.createProcessDefinitionQuery()
                .deploymentId(deploymentId)
                .list().stream()
                .map(ProcessDefinitionDto::from)
                .toList();
        return new DeploymentResultDto(deployment.getId(), deployment.getName(), deployment.getDeploymentTime(), defs);
    }
}
