package ynu.edu.order.feign;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import ynu.edu.dto.ApiResponse;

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
            public ApiResponse<Object> getBusinessById(Integer businessId) {
                Map<String, Object> defaultBusiness = new HashMap<>();
                defaultBusiness.put("businessId", businessId);
                defaultBusiness.put("businessName", "商家#" + businessId);
                defaultBusiness.put("businessExplain", "商家信息暂时无法获取");
                return ApiResponse.success(defaultBusiness);
            }

            @Override
            public ApiResponse<Object> getFoodById(Integer foodId) {
                Map<String, Object> defaultFood = new HashMap<>();
                defaultFood.put("foodId", foodId);
                defaultFood.put("foodName", "食品#" + foodId);
                defaultFood.put("foodPrice", 0);
                return ApiResponse.success(defaultFood);
            }
        };
    }
}
