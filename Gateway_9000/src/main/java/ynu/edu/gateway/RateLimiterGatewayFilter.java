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

/**
 * IP 限流器 - 令牌桶算法
 *
 * 原理：
 * - 每个 IP 有一个令牌桶，桶容量为 BURST_SIZE
 * - 令牌以 REFILL_RATE 的速率持续补充
 * - 每个请求消耗一个令牌
 * - 令牌不足时返回 429
 *
 * 优点：无论请求是同时到达还是分批到达，都能精确限流
 */
@Slf4j
@Component
public class RateLimiterGatewayFilter implements GlobalFilter, Ordered {

    private final ConcurrentHashMap<String, TokenBucket> bucketMap = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 桶容量（突发上限） */
    private static final int BURST_SIZE = 10;
    /** 令牌补充速率（个/秒） */
    private static final double REFILL_RATE = 5.0;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String clientIp = "unknown";
        if (exchange.getRequest().getRemoteAddress() != null) {
            clientIp = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        }

        TokenBucket bucket = bucketMap.computeIfAbsent(clientIp, k -> new TokenBucket(BURST_SIZE, REFILL_RATE));

        if (!bucket.tryConsume()) {
            log.warn("IP {} 请求过于频繁，已被限流", clientIp);
            return tooManyRequestsResponse(exchange.getResponse());
        }

        return chain.filter(exchange);
    }

    /**
     * 令牌桶实现
     */
    private static class TokenBucket {
        private final int capacity;
        private final double refillRate;
        private double tokens;
        private long lastRefillTime;

        public TokenBucket(int capacity, double refillRate) {
            this.capacity = capacity;
            this.refillRate = refillRate;
            this.tokens = capacity;
            this.lastRefillTime = System.nanoTime();
        }

        public synchronized boolean tryConsume() {
            refill();
            if (tokens >= 1) {
                tokens -= 1;
                return true;
            }
            return false;
        }

        private void refill() {
            long now = System.nanoTime();
            double elapsed = (now - lastRefillTime) / 1_000_000_000.0;
            double newTokens = elapsed * refillRate;
            tokens = Math.min(capacity, tokens + newTokens);
            lastRefillTime = now;
        }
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
