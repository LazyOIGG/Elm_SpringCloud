package ynu.edu.cart.feign;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BusinessServiceFallbackFactory implements FallbackFactory<BusinessServiceClient> {
    @Override
    public BusinessServiceClient create(Throwable cause) {
        log.error("BusinessService调用失败", cause);
        return new BusinessServiceClient() {
            @Override
            public Object getBusinessById(Integer businessId) {
                return null;
            }

            @Override
            public Object listFoodByBusinessId(Integer businessId) {
                return null;
            }
        };
    }
}
