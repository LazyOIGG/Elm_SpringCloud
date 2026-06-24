package ynu.edu.gateway;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class RateLimiterGatewayFilter implements GlobalFilter, Ordered {

    private final ConcurrentHashMap<String, AtomicInteger> requestCountMap = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 每个时间窗口最大请求数 */
    private static final int MAX_REQUESTS = 10;
    /** 时间窗口大小（毫秒） */
    private static final long TIME_WINDOW = 2000; // 2秒

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String clientIp = "unknown";
        if (exchange.getRequest().getRemoteAddress() != null) {
            clientIp = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        }

        long currentTime = System.currentTimeMillis();
        long windowSlot = currentTime / TIME_WINDOW;
        String key = clientIp + "_" + windowSlot;

        AtomicInteger count = requestCountMap.computeIfAbsent(key, k -> new AtomicInteger(0));
        int currentCount = count.incrementAndGet();

        log.info("[限流器] IP={}, 窗口={}, key={}, 当前计数={}, 阈值={}",
                clientIp, windowSlot, key, currentCount, MAX_REQUESTS);

        if (currentCount > MAX_REQUESTS) {
            log.warn("[限流器] IP {} 被限流! 计数 {} 超过阈值 {}", clientIp, currentCount, MAX_REQUESTS);
            return tooManyRequestsResponse(exchange.getResponse());
        }

        // 清理过期的计数器
        requestCountMap.entrySet().removeIf(entry -> {
            String[] parts = entry.getKey().split("_");
            long keyTime = Long.parseLong(parts[parts.length - 1]);
            return currentTime - keyTime > TIME_WINDOW * 3;
        });

        return chain.filter(exchange);
    }

    /**
     * 返回 429 请求过多响应
     */
    private Mono<Void> tooManyRequestsResponse(ServerHttpResponse response) {
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> result = new HashMap<>();
        result.put("code", -1);
        result.put("msg", "请求过于频繁，请稍后再试");
        result.put("data", null);

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(result);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            byte[] bytes = "{\"code\":-1,\"msg\":\"请求过于频繁，请稍后再试\"}".getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        }
    }

    @Override
    public int getOrder() {
        return -2;
    }
}
