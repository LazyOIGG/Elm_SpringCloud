package ynu.edu.cart.controller;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ynu.edu.cart.service.ICartService;
import ynu.edu.config.ConfigMessageProvider;
import ynu.edu.entity.Cart;
import ynu.edu.dto.ApiResponse;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/CartController")
@RequiredArgsConstructor
@Tag(name = "购物车管理", description = "购物车增删改查")
public class CartController {

    private final ICartService cartService;
    private final ConfigMessageProvider configMessageProvider;

    @GetMapping("/configMessage")
    @Operation(summary = "查看动态配置消息")
    public ApiResponse<String> configMessage() {
        return ApiResponse.success(configMessageProvider.getMessage());
    }

    @PostMapping("/listCart")
    @Operation(summary = "查询购物车")
    @Bulkhead(name = "bulkheadA", fallbackMethod = "listCartDown")
    public ApiResponse<List<Cart>> listCart(@RequestBody Cart cart) {
        return ApiResponse.success(cartService.listCart(cart.getUserId(), cart.getBusinessId()));
    }

    public ApiResponse<List<Cart>> listCartDown(Cart cart, Throwable t) {
        log.warn("[隔板降级] 类型: @Bulkhead | 接口: /CartController/listCart | 原因: {}",
                t.getMessage());
        return ApiResponse.error("服务繁忙，请稍后重试");
    }

    @PostMapping("/saveCart")
    @Operation(summary = "添加购物车")
    @RateLimiter(name = "rateLimiterA", fallbackMethod = "saveCartDown")
    public ApiResponse<String> saveCart(@RequestBody Cart cart) {
        try {
            cartService.saveCart(cart);
            return ApiResponse.success("添加成功", null);
        } catch (Exception e) {
            return ApiResponse.error("添加失败：" + e.getMessage());
        }
    }

    public ApiResponse<String> saveCartDown(Cart cart, Throwable t) {
        log.warn("[限流降级] 类型: @RateLimiter | 接口: /CartController/saveCart | 原因: {}",
                t.getMessage());
        return ApiResponse.error("请求过于频繁，请稍后重试");
    }

    @PutMapping("/updateCart")
    @Operation(summary = "更新购物车")
    public ApiResponse<String> updateCart(@RequestBody Cart cart) {
        try {
            cartService.updateCart(cart);
            return ApiResponse.success("更新成功", null);
        } catch (Exception e) {
            return ApiResponse.error("更新失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/removeCart")
    @Operation(summary = "删除购物车项")
    public ApiResponse<String> removeCart(@RequestBody Cart cart) {
        try {
            cartService.removeCart(cart);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error("删除失败：" + e.getMessage());
        }
    }

    @PostMapping("/clearCart")
    @Operation(summary = "清空购物车")
    public ApiResponse<String> clearCart(@RequestBody Cart cart) {
        try {
            cartService.clearCart(cart.getUserId(), cart.getBusinessId());
            return ApiResponse.success("清空成功", null);
        } catch (Exception e) {
            return ApiResponse.error("清空失败：" + e.getMessage());
        }
    }
}
