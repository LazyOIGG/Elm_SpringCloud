package ynu.edu.order.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ynu.edu.dto.ApiResponse;

@FeignClient(name = "service-business", contextId = "orderBusinessClient", fallbackFactory = BusinessServiceClientFallback.class)
public interface BusinessServiceClient {

    @PostMapping("/BusinessController/getBusinessById")
    ApiResponse<Object> getBusinessById(@RequestBody Integer businessId);

    @PostMapping("/FoodController/getFoodById")
    ApiResponse<Object> getFoodById(@RequestBody Integer foodId);
}
