package elm.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        String path = request.getURI().getPath();

        // OPTIONS请求放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod().name())) {
            return chain.filter(exchange);
        }

        // 白名单放行
        if (path.contains("/UserController/getUserByIdByPass") ||
            path.contains("/getUserById") ||
            path.contains("/saveUser") ||
            path.contains("/doc.html") ||
            path.contains("/swagger-resources") ||
            path.contains("/v3/api-docs") ||
            path.contains("/webjars")) {
            return chain.filter(exchange);
        }

        // 检查Token
        String token = request.getHeaders().getFirst("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            // Token验证逻辑（这里简化处理，实际应从TokenStore或JWT验证）
            return chain.filter(exchange);
        }

        // 无Token也放行（开发模式）
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
