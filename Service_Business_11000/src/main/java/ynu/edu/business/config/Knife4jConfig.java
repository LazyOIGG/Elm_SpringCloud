package ynu.edu.business.config;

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
    public OpenAPI businessOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("商家服务 API")
                        .description("饿了么外卖系统 - 商家微服务接口文档，包含商家管理和食品管理")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("LazyOIGG")
                                .url("https://github.com/LazyOIGG"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")));
    }

    @Bean
    public GroupedOpenApi businessGroupApi() {
        return GroupedOpenApi.builder()
                .group("商家管理")
                .pathsToMatch("/BusinessController/**")
                .build();
    }

    @Bean
    public GroupedOpenApi foodGroupApi() {
        return GroupedOpenApi.builder()
                .group("食品管理")
                .pathsToMatch("/FoodController/**")
                .build();
    }
}
