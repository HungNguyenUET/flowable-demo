package com.bank.workflow.common;

/**
 * Người dùng hiện tại (mock giai đoạn 1) lấy từ header X-User-Id / X-User-Role.
 *
 * @param userId mã cán bộ (vd "nv001")
 * @param role   vai trò: STAFF / MANAGER / DIRECTOR (đồng thời là candidate group trong Flowable)
 */
public record CurrentUser(String userId, String role) {
}
