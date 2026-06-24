package ynu.edu.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
public class FallbackController {

    @RequestMapping("/fallback")
    public Mono<ResponseEntity<Map<String, Object>>> fallback(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();

        log.warn("[熔断降级] 服务不可用 | 类型: CircuitBreaker | 接口: {} {} | 原因: 下游服务连接失败或响应超时", method, path);

        Map<String, Object> result = new HashMap<>();
        result.put("code", -1);
        result.put("msg", "服务暂时不可用，请稍后重试");
        result.put("data", null);
        result.put("path", path);

        return Mono.just(ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(result));
    }
}
