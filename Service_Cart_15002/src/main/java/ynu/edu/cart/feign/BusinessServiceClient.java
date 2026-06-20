package ynu.edu.cart.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "service-business", contextId = "cartBusinessClient", fallbackFactory = BusinessServiceFallbackFactory.class)
public interface BusinessServiceClient {

    @PostMapping("/BusinessController/getBusinessById")
    Object getBusinessById(@RequestBody Integer businessId);

    @PostMapping("/BusinessController/listFoodByBusinessId")
    Object listFoodByBusinessId(@RequestBody Integer businessId);
}
