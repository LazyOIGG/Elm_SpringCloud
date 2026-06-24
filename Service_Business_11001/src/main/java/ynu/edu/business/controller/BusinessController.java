package ynu.edu.business.controller;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ynu.edu.business.service.IBusinessService;
import ynu.edu.entity.Business;
import ynu.edu.dto.ApiResponse;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/BusinessController")
@RequiredArgsConstructor
@Tag(name = "商家管理", description = "商家查询")
public class BusinessController {

    private final IBusinessService businessService;

    @PostMapping("/listBusinessByOrderTypeId")
    @Operation(summary = "按分类查商家")
    @RateLimiter(name = "rateLimiterA", fallbackMethod = "listBusinessByOrderTypeIdDown")
    public ApiResponse<List<Business>> listBusinessByOrderTypeId(@RequestBody Integer orderTypeId) {
        return ApiResponse.success(businessService.listBusinessByOrderTypeId(orderTypeId));
    }

    public ResponseEntity<ApiResponse<List<Business>>> listBusinessByOrderTypeIdDown(Integer orderTypeId, Throwable t) {
        log.warn("按分类查商家触发限流降级: {}", t.getMessage());
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(ApiResponse.error("请求过于频繁，请稍后重试"));
    }

    @PostMapping("/getBusinessById")
    @Operation(summary = "按ID查商家")
    public ApiResponse<Business> getBusinessById(@RequestBody Integer businessId) {
        return ApiResponse.success(businessService.getBusinessById(businessId));
    }

    @PostMapping("/listAllBusiness")
    @Operation(summary = "查所有商家")
    @Bulkhead(name = "bulkheadA", fallbackMethod = "listAllBusinessDown")
    public ApiResponse<List<Business>> listAllBusiness() {
        return ApiResponse.success(businessService.listAllBusiness());
    }

    public ResponseEntity<ApiResponse<List<Business>>> listAllBusinessDown(Throwable t) {
        log.warn("查所有商家触发舱壁降级: {}", t.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiResponse.error("服务繁忙，请稍后重试"));
    }
}
