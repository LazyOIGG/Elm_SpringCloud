package ynu.edu.cart.feign;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class BusinessServiceClientFallback implements FallbackFactory<BusinessServiceClient> {

    @Override
    public BusinessServiceClient create(Throwable cause) {
        log.warn("商家服务调用失败，触发熔断降级: {}", cause.getMessage());
        return new BusinessServiceClient() {
            @Override
            public Object getBusinessById(Integer businessId) {
                Map<String, Object> defaultBusiness = new HashMap<>();
                defaultBusiness.put("businessId", businessId);
                defaultBusiness.put("businessName", "商家#" + businessId);
                return defaultBusiness;
            }

            @Override
            public Object listFoodByBusinessId(Integer businessId) {
                return Collections.emptyList();
            }
        };
    }
}
