package elm.order.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import elm.order.feign.dto.CartRequest;

@FeignClient(name = "cart-service", fallbackFactory = CartServiceFallbackFactory.class)
public interface CartServiceClient {

    @PostMapping("/CartController/listCart")
    Object listCart(@RequestBody CartRequest cartRequest);
}
