package ynu.edu.cart.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ynu.edu.cart.service.ICartService;
import ynu.edu.entity.Cart;
import ynu.edu.dto.ApiResponse;

import java.util.List;

@RestController
@RequestMapping("/CartController")
@RequiredArgsConstructor
@Tag(name = "购物车管理", description = "购物车增删改查")
public class CartController {

    private final ICartService cartService;

    @PostMapping("/listCart")
    @Operation(summary = "查询购物车")
    public ApiResponse<List<Cart>> listCart(@RequestBody Cart cart) {
        return ApiResponse.success(cartService.listCart(cart.getUserId(), cart.getBusinessId()));
    }

    @PostMapping("/saveCart")
    @Operation(summary = "添加购物车")
    public ApiResponse<String> saveCart(@RequestBody Cart cart) {
        try {
            cartService.saveCart(cart);
            return ApiResponse.success("添加成功", null);
        } catch (Exception e) {
            return ApiResponse.error("添加失败：" + e.getMessage());
        }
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
