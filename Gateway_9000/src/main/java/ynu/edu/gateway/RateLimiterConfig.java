package ynu.edu.gateway;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * 网关限流器配置
 * 使用 Resilience4j RateLimiter + YAML 配置
 */
@Configuration
public class RateLimiterConfig {

    /**
     * 网关限流器实例（参数来自 application.yml 的 resilience4j.ratelimiter 配置）
     */
    @Bean
    public RateLimiter gatewayRateLimiter() {
        RateLimiterConfig config = RateLimiterConfig.custom()
                .limitForPeriod(10)
                .limitRefreshPeriod(Duration.ofSeconds(2))
                .timeoutDuration(Duration.ZERO)
                .build();
        RateLimiterRegistry registry = RateLimiterRegistry.of(config);
        return registry.rateLimiter("gatewayRateLimiter");
    }

    /**
     * 限流键解析器 - 按 IP 限流
     */
    @Bean
    public KeyResolver ipKeyResolver(exchange -> {
        String clientIp = "unknown";
        if (exchange.getRequest().getRemoteAddress() != null) {
            clientIp = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        }
        return Mono.just(clientIp);
    });
}
