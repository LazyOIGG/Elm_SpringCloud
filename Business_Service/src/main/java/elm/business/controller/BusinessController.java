package elm.business.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import elm.business.service.IBusinessService;
import elm.common.entity.Business;
import elm.common.entity.Food;
import elm.common.dto.ApiResponse;

import java.util.List;

@RestController
@RequestMapping("/BusinessController")
@RequiredArgsConstructor
@Tag(name = "商家管理", description = "商家和食品查询")
public class BusinessController {

    private final IBusinessService businessService;

    @PostMapping("/listBusinessByOrderTypeId")
    @Operation(summary = "按分类查商家")
    public ApiResponse<List<Business>> listBusinessByOrderTypeId(@RequestBody Integer orderTypeId) {
        return ApiResponse.success(businessService.listBusinessByOrderTypeId(orderTypeId));
    }

    @PostMapping("/getBusinessById")
    @Operation(summary = "按ID查商家")
    public ApiResponse<Business> getBusinessById(@RequestBody Integer businessId) {
        return ApiResponse.success(businessService.getBusinessById(businessId));
    }

    @PostMapping("/listAllBusiness")
    @Operation(summary = "查所有商家")
    public ApiResponse<List<Business>> listAllBusiness() {
        return ApiResponse.success(businessService.listAllBusiness());
    }

    @PostMapping("/listFoodByBusinessId")
    @Operation(summary = "按商家查食品")
    public ApiResponse<List<Food>> listFoodByBusinessId(@RequestBody Integer businessId) {
        return ApiResponse.success(businessService.listFoodByBusinessId(businessId));
    }
}
