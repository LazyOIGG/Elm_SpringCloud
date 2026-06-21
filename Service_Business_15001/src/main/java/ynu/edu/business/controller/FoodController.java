package ynu.edu.business.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ynu.edu.business.service.IFoodService;
import ynu.edu.entity.Food;
import ynu.edu.dto.ApiResponse;

import java.util.List;

@RestController
@RequestMapping("/FoodController")
@RequiredArgsConstructor
@Tag(name = "食品管理", description = "食品查询")
public class FoodController {

    private final IFoodService foodService;

    @PostMapping("/listFoodByBusinessId")
    @Operation(summary = "按商家查食品")
    public ApiResponse<List<Food>> listFoodByBusinessId(@RequestBody Integer businessId) {
        return ApiResponse.success(foodService.listFoodByBusinessId(businessId));
    }

    @PostMapping("/getFoodById")
    @Operation(summary = "按ID查食品")
    public ApiResponse<Food> getFoodById(@RequestBody Integer foodId) {
        return ApiResponse.success(foodService.getFoodById(foodId));
    }
}
