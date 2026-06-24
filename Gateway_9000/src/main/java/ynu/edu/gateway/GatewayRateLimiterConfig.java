package ynu.edu.gateway;

import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 网关限流配置
 * 限流参数在 application.yml 的 resilience4j.ratelimiter 中配置
 */
@Configuration
public class GatewayRateLimiterConfig {

    /**
     * 网关限流器 - 桥接 Resilience4j RateLimiter
     * 参数与 application.yml 中的 resilience4j.ratelimiter 保持一致
     */
    @Bean
    @Primary
    public RateLimiter gatewayRateLimiter() {
        RateLimiterConfig config = RateLimiterConfig.custom()
                .limitForPeriod(10)
                .limitRefreshPeriod(Duration.ofSeconds(2))
                .timeoutDuration(Duration.ZERO)
                .build();
        RateLimiterRegistry registry = RateLimiterRegistry.of(config);
        io.github.resilience4j.ratelimiter.RateLimiter rl = registry.rateLimiter("gatewayRateLimiter");

        return new RateLimiter() {
            @Override
            public Mono<Response> isAllowed(String routeId, String id) {
                boolean allowed = rl.acquirePermission();
                Map<String, String> headers = new HashMap<>();
                headers.put("X-RateLimit-Remaining",
                        String.valueOf(rl.getMetrics().getAvailablePermissions()));
                return Mono.just(new Response(allowed, headers));
            }

            @Override
            public Object getConfig() {
                return null;
            }
        };
    }

    /**
     * 限流键解析器 - 按客户端 IP 限流
     */
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String ip = "unknown";
            if (exchange.getRequest().getRemoteAddress() != null) {
                ip = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
            }
            return Mono.just(ip);
        };
    }
}
