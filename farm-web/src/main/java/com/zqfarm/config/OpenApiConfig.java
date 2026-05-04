package com.zqfarm.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
            .info(apiInfo())
            .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
            .components(new Components().addSecuritySchemes("Bearer Authentication", securityScheme()));
    }

    private Info apiInfo() {
        return new Info()
            .title("农产品产地溯源与订单采集系统 API")
            .description("""
                农产品产地溯源与订单采集系统 API 文档

                主要功能模块：
                - 溯源查询：消费者扫描二维码查询产品全链路溯源信息
                - 产品管理：产品发布、上架、库存管理
                - 农场管理：农场注册、审核、信息维护
                - 生产记录：种植/养殖过程时间线记录
                - 质检管理：质检报告录入与查询
                - 溯源码管理：批量生成溯源码、下载二维码
                - 订单管理：下单、发货、物流跟踪
                - 数据统计：销量排行、品类分布、查询量分析
                
                二维码编码规范：
                二维码内容格式为：{baseUrl}/trace?code={traceCode}
                示例：https://farm.zq.com/trace?code=TRACE20240101ABC001
                
                溯源码生成规则：
                格式：TRACE + yyyyMMdd + 6位随机字母数字
                唯一性保证：Redis SETNX + 数据库唯一索引双重校验
                """)
            .version("1.0.0")
            .contact(new Contact()
                .name("ZQ Farm Team")
                .email("dev@zqfarm.com"))
            .license(new License()
                .name("Apache 2.0")
                .url("https://www.apache.org/licenses/LICENSE-2.0"));
    }

    private SecurityScheme securityScheme() {
        return new SecurityScheme()
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT")
            .in(SecurityScheme.In.HEADER)
            .name("Authorization");
    }
}
