package com.bank.workflow.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadata cho Swagger UI. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI workflowOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("WorkFlow Service API")
                .version("v1")
                .description("""
                        API quản lý quy trình nghiệp vụ ngân hàng (Flowable).
                        Giai đoạn 1: trình & phê duyệt đi công tác.

                        Mock xác thực: truyền header `X-User-Id` và `X-User-Role` (STAFF/MANAGER/DIRECTOR) trên mỗi request.
                        """)
                .contact(new Contact().name("WorkFlow Team")));
    }
}
