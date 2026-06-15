package com.bank.workflow.common;

/** Thiếu thông tin xác thực (mock header) cho request. */
public class UnauthenticatedException extends RuntimeException {
    public UnauthenticatedException(String message) {
        super(message);
    }
}
