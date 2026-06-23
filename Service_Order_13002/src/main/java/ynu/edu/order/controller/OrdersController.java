package ynu.edu.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ynu.edu.dto.ApiResponse;
import ynu.edu.order.service.IOrdersService;
import ynu.edu.entity.Orders;

import java.util.List;

@RestController
@RequestMapping("/OrdersController")
@RequiredArgsConstructor
@Tag(name = "订单管理", description = "订单创建、查询、支付")
public class OrdersController {

    private final IOrdersService ordersService;

    @PostMapping("/createOrders")
    @Operation(summary = "创建订单")
    public ApiResponse<Integer> createOrders(@RequestBody Orders orders) {
        try {
            int orderId = ordersService.createOrders(orders);
            return ApiResponse.success("订单创建成功", orderId);
        } catch (Exception e) {
            return ApiResponse.error("订单创建失败：" + e.getMessage());
        }
    }

    @PostMapping("/createBatchOrders")
    @Operation(summary = "批量创建订单")
    public ApiResponse<List<Integer>> createBatchOrders(@RequestBody List<Orders> ordersList) {
        try {
            List<Integer> orderIds = ordersService.createBatchOrders(ordersList);
            return ApiResponse.success("批量创建订单成功", orderIds);
        } catch (Exception e) {
            return ApiResponse.error("批量创建订单失败：" + e.getMessage());
        }
    }

    @PostMapping("/getOrdersById")
    @Operation(summary = "订单详情（含明细）")
    public ApiResponse<Orders> getOrdersById(@RequestBody Integer orderId) {
        return ApiResponse.success(ordersService.getOrdersWithDetails(orderId));
    }

    @PostMapping("/getOrdersByIdSimple")
    @Operation(summary = "基本订单信息")
    public ApiResponse<Orders> getOrdersByIdSimple(@RequestBody Integer orderId) {
        return ApiResponse.success(ordersService.getOrdersById(orderId));
    }

    @PostMapping("/listOrdersByUserId")
    @Operation(summary = "用户订单列表")
    public ApiResponse<List<Orders>> listOrdersByUserId(@RequestBody String userId) {
        return ApiResponse.success(ordersService.listOrdersByUserId(userId));
    }

    @PostMapping("/findOrdersByUserAndState")
    @Operation(summary = "按状态查订单")
    public ApiResponse<List<Orders>> findOrdersByUserAndState(@RequestBody Orders orders) {
        return ApiResponse.success(ordersService.findOrdersByUserAndState(
                orders.getUserId(), orders.getOrderState()));
    }

    @PostMapping("/findOrderHistory")
    @Operation(summary = "历史订单")
    public ApiResponse<List<Orders>> findOrderHistory(@RequestBody String userId) {
        return ApiResponse.success(ordersService.findOrderHistory(userId));
    }

    @PostMapping("/payOrders")
    @Operation(summary = "支付订单")
    public ApiResponse<String> payOrders(@RequestBody Integer orderId) {
        boolean success = ordersService.payOrders(orderId);
        if (success) {
            return ApiResponse.success("支付成功", null);
        }
        return ApiResponse.error("支付失败");
    }
}
