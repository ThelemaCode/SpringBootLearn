package io.github.thelemacode.springbootlearning.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("社区文章与高并发互动 API")
                        .version("1.0")
                        .description("包含 Kafka 异步落库、Redis 热榜、布隆过滤器防穿透"));
    }
}