package com.bank.workflow.workflow.dto;

import org.flowable.engine.repository.ProcessDefinition;

/** Thông tin một định nghĩa workflow (process definition). */
public record ProcessDefinitionDto(
        String id,
        String key,
        String name,
        int version,
        String deploymentId,
        String resourceName,
        String description,
        boolean suspended
) {
    public static ProcessDefinitionDto from(ProcessDefinition pd) {
        return new ProcessDefinitionDto(
                pd.getId(),
                pd.getKey(),
                pd.getName(),
                pd.getVersion(),
                pd.getDeploymentId(),
                pd.getResourceName(),
                pd.getDescription(),
                pd.isSuspended()
        );
    }
}
