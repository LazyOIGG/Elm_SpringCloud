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

    /**
     * 降级处理接口 - 支持所有HTTP方法
     * 当后端服务不可用时，CircuitBreaker会转发请求到这里
     *
     * 根据不同场景返回不同状态码：
     * - 503 SERVICE_UNAVAILABLE: 服务不可用（连接失败、熔断打开）
     * - 504 GATEWAY_TIMEOUT: 服务响应超时
     * - 502 BAD_GATEWAY: 服务返回错误
     */
    @RequestMapping("/fallback")
    public Mono<ResponseEntity<Map<String, Object>>> fallback(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();

        log.warn("触发降级处理: {} {}", method, path);

        Map<String, Object> result = new HashMap<>();
        result.put("code", -1);
        result.put("msg", "服务暂时不可用，请稍后重试");
        result.put("data", null);
        result.put("path", path);

        // 默认返回 503，前端拦截器会跳转到降级页面
        return Mono.just(ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(result));
    }
}
