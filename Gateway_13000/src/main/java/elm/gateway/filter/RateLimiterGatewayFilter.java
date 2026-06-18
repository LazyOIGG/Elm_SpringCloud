package elm.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class RateLimiterGatewayFilter implements GlobalFilter, Ordered {

    private final ConcurrentHashMap<String, AtomicInteger> requestCountMap = new ConcurrentHashMap<>();
    private static final int MAX_REQUESTS = 20;
    private static final long TIME_WINDOW = 2000; // 2秒

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String clientIp = exchange.getRequest().getRemoteAddress() != null ?
                exchange.getRequest().getRemoteAddress().getAddress().getHostAddress() : "unknown";

        long currentTime = System.currentTimeMillis();
        String key = clientIp + "_" + (currentTime / TIME_WINDOW);

        AtomicInteger count = requestCountMap.computeIfAbsent(key, k -> new AtomicInteger(0));

        if (count.incrementAndGet() > MAX_REQUESTS) {
            log.warn("IP {} 请求过于频繁，已被限流", clientIp);
            ServerHttpResponse response = exchange.getResponse();
            response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            return response.setComplete();
        }

        // 清理过期的计数器
        requestCountMap.entrySet().removeIf(entry -> {
            String[] parts = entry.getKey().split("_");
            long keyTime = Long.parseLong(parts[parts.length - 1]);
            return currentTime - keyTime > TIME_WINDOW * 2;
        });

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -2;
    }
}
