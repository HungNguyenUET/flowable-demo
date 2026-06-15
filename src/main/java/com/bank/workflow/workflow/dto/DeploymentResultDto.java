package com.bank.workflow.workflow.dto;

import java.util.Date;
import java.util.List;

/** Kết quả deploy một file BPMN. */
public record DeploymentResultDto(
        String deploymentId,
        String name,
        Date deploymentTime,
        List<ProcessDefinitionDto> deployedDefinitions
) {
}
