package ynu.edu.order.feign;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CartServiceFallbackFactory implements FallbackFactory<CartServiceClient> {
    @Override
    public CartServiceClient create(Throwable cause) {
        log.error("CartService调用失败", cause);
        return new CartServiceClient() {
            @Override
            public Object listCart(ynu.edu.order.feign.dto.CartRequest cartRequest) {
                return null;
            }
        };
    }
}
