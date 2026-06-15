package com.bank.workflow.common;

/** Không tìm thấy tài nguyên (đơn, task, workflow...). */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
