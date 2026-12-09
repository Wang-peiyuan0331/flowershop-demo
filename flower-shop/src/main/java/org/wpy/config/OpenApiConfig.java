package org.wpy.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / OpenAPI 3 文档配置
 *
 * 访问地址（context-path 为 /api）：
 *   http://localhost:8080/api/doc.html          Knife4j 界面
 *   http://localhost:8080/api/v3/api-docs        OpenAPI JSON
 *
 * 鉴权：登录后在文档右上角「Authorize」里粘贴 token（不用带 Bearer 前缀），
 * 之后所有请求会自动带上 Authorization: Bearer xxx。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI flowerShopOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("鲜花电商系统 API")
                        .version("1.0.0")
                        .description("""
                                三角色鲜花电商后端接口文档：顾客 / 商家 / 平台管理员。
                                
                                - 认证：除登录、注册、前台公共接口外，其余接口都需要 JWT
                                - 角色隔离：/customer/** 仅顾客，/merchant/** 仅商家（自动按店铺隔离），/admin/** 仅管理员
                                - 统一响应：Result<T>{ code, msg, data, timestamp }，code=200 表示业务成功
                                """)
                        .contact(new Contact().name("flower-shop")))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("登录接口拿到的 token，粘贴时无需 Bearer 前缀")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    @Bean
    public GroupedOpenApi authAndCommonApi() {
        return GroupedOpenApi.builder()
                .group("01-认证与公共")
                .pathsToMatch("/auth/**", "/common/**", "/upload/**")
                .build();
    }

    @Bean
    public GroupedOpenApi customerApi() {
        return GroupedOpenApi.builder()
                .group("02-顾客端")
                .pathsToMatch("/customer/**")
                .build();
    }

    @Bean
    public GroupedOpenApi merchantApi() {
        return GroupedOpenApi.builder()
                .group("03-商家端")
                .pathsToMatch("/merchant/**")
                .build();
    }

    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder()
                .group("04-管理端")
                .pathsToMatch("/admin/**")
                .build();
    }
}
