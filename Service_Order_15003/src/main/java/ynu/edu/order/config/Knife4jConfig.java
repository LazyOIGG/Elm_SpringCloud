package ynu.edu.order.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI orderOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("订单服务 API")
                        .description("饿了么外卖系统 - 订单微服务接口文档，包含订单创建、查询、支付等操作")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("LazyOIGG")
                                .url("https://github.com/LazyOIGG"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")));
    }

    @Bean
    public GroupedOpenApi orderGroupApi() {
        return GroupedOpenApi.builder()
                .group("订单管理")
                .pathsToMatch("/OrdersController/**")
                .build();
    }
}
