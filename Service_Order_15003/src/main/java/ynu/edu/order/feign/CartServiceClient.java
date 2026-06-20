package ynu.edu.order.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ynu.edu.order.feign.dto.CartRequest;

@FeignClient(name = "service-cart", fallbackFactory = CartServiceFallbackFactory.class)
public interface CartServiceClient {

    @PostMapping("/CartController/listCart")
    Object listCart(@RequestBody CartRequest cartRequest);
}
