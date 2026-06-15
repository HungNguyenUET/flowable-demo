package com.bank.workflow.config;

import com.bank.workflow.common.CurrentUser;
import com.bank.workflow.common.CurrentUserContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Mock xác thực giai đoạn 1: đọc user/role từ header và đặt vào {@link CurrentUserContext}.
 * <pre>
 *   X-User-Id:   nv001
 *   X-User-Role: STAFF | MANAGER | DIRECTOR
 * </pre>
 * Sẽ được thay bằng Spring Security + JWT ở giai đoạn sau.
 */
@Component
@Order(1)
public class MockUserFilter extends OncePerRequestFilter {

    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USER_ROLE = "X-User-Role";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String userId = request.getHeader(HEADER_USER_ID);
            String role = request.getHeader(HEADER_USER_ROLE);
            if (StringUtils.hasText(userId)) {
                CurrentUserContext.set(new CurrentUser(userId.trim(),
                        StringUtils.hasText(role) ? role.trim().toUpperCase() : "STAFF"));
            }
            filterChain.doFilter(request, response);
        } finally {
            CurrentUserContext.clear();
        }
    }
}
