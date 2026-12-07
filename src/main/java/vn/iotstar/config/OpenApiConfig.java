package vn.iotstar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI shopOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Shop REST API")
                .version("1.0")
                .description("CRUD Category / Product, upload ảnh, tìm kiếm + phân trang"));
    }
}
