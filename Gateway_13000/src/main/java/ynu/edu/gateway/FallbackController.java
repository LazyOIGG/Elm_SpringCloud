package ynu.edu.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@RestController
public class FallbackController {

    /**
     * 降级处理接口 - 支持所有HTTP方法
     * 当后端服务不可用时，CircuitBreaker会转发请求到这里
     * 需要支持所有方法，否则POST请求会返回405
     *
     * 返回 HTTP 503 状态码，前端 axios 拦截器会捕获此错误
     * 并自动跳转到熔断降级页面
     */
    @RequestMapping("/fallback")
    public Mono<ResponseEntity<Map<String, Object>>> fallback() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("msg", "服务暂时不可用，请稍后重试");
        result.put("data", null);

        // 返回 503 状态码，让前端能够识别服务降级
        return Mono.just(ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(result));
    }
}
