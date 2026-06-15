package com.bank.workflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * WorkFlow Service - quản lý quy trình nghiệp vụ ngân hàng.
 * Giai đoạn 1: trình & phê duyệt đi công tác cho cán bộ.
 */
@SpringBootApplication
public class WorkflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkflowApplication.class, args);
    }
}
