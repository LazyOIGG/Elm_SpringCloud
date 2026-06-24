package ynu.edu.order.feign;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import ynu.edu.order.feign.dto.CartRequest;

import java.util.Collections;

@Slf4j
@Component
public class CartServiceClientFallback implements FallbackFactory<CartServiceClient> {

    @Override
    public CartServiceClient create(Throwable cause) {
        log.warn("购物车服务调用失败，触发熔断降级: {}", cause.getMessage());
        return new CartServiceClient() {
            @Override
            public Object listCart(CartRequest cartRequest) {
                return Collections.emptyList();
            }
        };
    }
}
