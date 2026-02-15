package com.example.spring_seatreservation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.*;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spi.service.contexts.SecurityContext;
import springfox.documentation.spring.web.plugins.Docket;

import java.util.ArrayList;
import java.util.List;

/**
 * Swagger配置类
 * 用于生成API文档
 */
@Configuration
public class SwaggerConfig {

    /**
     * 创建API文档分组 - 用户认证相关
     */
    @Bean
    public Docket authApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("1.用户认证")
                .apiInfo(apiInfo("用户认证相关接口", "用户登录、注册、获取用户信息等"))
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.example.spring_seatreservation.controller"))
                .paths(PathSelectors.ant("/auth/**"))
                .build()
                .securitySchemes(securitySchemes())
                .securityContexts(securityContexts());
    }

    /**
     * 创建API文档分组 - 预约相关（用户端）
     */
    @Bean
    public Docket reservationApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("2.预约管理")
                .apiInfo(apiInfo("预约相关接口", "座位查询、提交预约、取消预约等"))
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.example.spring_seatreservation.controller"))
                .paths(PathSelectors.ant("/reservation/**"))
                .build()
                .securitySchemes(securitySchemes())
                .securityContexts(securityContexts());
    }

    /**
     * 创建API文档分组 - 管理端
     */
    @Bean
    public Docket adminApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("3.管理端")
                .apiInfo(apiInfo("管理端接口", "座位管理、用户管理、预约管理、数据统计等"))
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.example.spring_seatreservation.controller"))
                .paths(PathSelectors.ant("/admin/**"))
                .build()
                .securitySchemes(securitySchemes())
                .securityContexts(securityContexts());
    }

    /**
     * 创建API文档分组 - 测试接口
     */
    @Bean
    public Docket testApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("4.测试接口")
                .apiInfo(apiInfo("测试接口", "Redis测试、WebSocket测试等"))
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.example.spring_seatreservation.controller"))
                .paths(PathSelectors.ant("/test/**"))
                .build();
    }

    /**
     * API基本信息
     */
    private ApiInfo apiInfo(String title, String description) {
        return new ApiInfoBuilder()
                .title(title)
                .description(description)
                .contact(new Contact("开发团队", "", "dev@example.com"))
                .version("1.0.0")
                .build();
    }

    /**
     * 配置安全模式（JWT Token）
     */
    private List<SecurityScheme> securitySchemes() {
        List<SecurityScheme> securitySchemes = new ArrayList<>();
        securitySchemes.add(new ApiKey("Authorization", "Authorization", "header"));
        return securitySchemes;
    }

    /**
     * 配置安全上下文
     */
    private List<SecurityContext> securityContexts() {
        List<SecurityContext> securityContexts = new ArrayList<>();
        securityContexts.add(SecurityContext.builder()
                .securityReferences(defaultAuth())
                .operationSelector(operationContext -> true)
                .build());
        return securityContexts;
    }

    /**
     * 默认的安全上引用
     */
    private List<SecurityReference> defaultAuth() {
        AuthorizationScope authorizationScope = new AuthorizationScope("global", "accessEverything");
        AuthorizationScope[] authorizationScopes = new AuthorizationScope[1];
        authorizationScopes[0] = authorizationScope;
        List<SecurityReference> securityReferences = new ArrayList<>();
        securityReferences.add(new SecurityReference("Authorization", authorizationScopes));
        return securityReferences;
    }
}

