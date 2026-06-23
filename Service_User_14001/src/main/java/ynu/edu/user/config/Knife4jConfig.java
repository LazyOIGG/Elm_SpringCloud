package ynu.edu.user.config;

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
    public OpenAPI userOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("用户服务 API")
                        .description("饿了么外卖系统 - 用户微服务接口文档，包含用户注册登录和收货地址管理")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("LazyOIGG")
                                .url("https://github.com/LazyOIGG"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")));
    }

    @Bean
    public GroupedOpenApi userGroupApi() {
        return GroupedOpenApi.builder()
                .group("用户管理")
                .pathsToMatch("/UserController/**")
                .build();
    }

    @Bean
    public GroupedOpenApi deliveryAddressGroupApi() {
        return GroupedOpenApi.builder()
                .group("收货地址管理")
                .pathsToMatch("/DeliveryAddressController/**")
                .build();
    }
}
