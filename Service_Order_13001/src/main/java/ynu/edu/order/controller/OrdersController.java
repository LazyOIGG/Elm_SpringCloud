package ynu.edu.order.controller;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ynu.edu.config.ConfigMessageProvider;
import ynu.edu.dto.ApiResponse;
import ynu.edu.order.service.IOrdersService;
import ynu.edu.entity.Orders;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/OrdersController")
@RequiredArgsConstructor
@Tag(name = "订单管理", description = "订单创建、查询、支付")
public class OrdersController {

    private final IOrdersService ordersService;
    private final ConfigMessageProvider configMessageProvider;

    @GetMapping("/configMessage")
    @Operation(summary = "查看动态配置消息")
    public ApiResponse<String> configMessage() {
        return ApiResponse.success(configMessageProvider.getMessage());
    }

    @PostMapping("/createOrders")
    @Operation(summary = "创建订单")
    @Bulkhead(name = "bulkheadA", fallbackMethod = "createOrdersDown")
    public ApiResponse<Integer> createOrders(@RequestBody Orders orders) {
        try {
            int orderId = ordersService.createOrders(orders);
            return ApiResponse.success("订单创建成功", orderId);
        } catch (Exception e) {
            return ApiResponse.error("订单创建失败：" + e.getMessage());
        }
    }

    public ApiResponse<Integer> createOrdersDown(Orders orders, Throwable t) {
        log.warn("[隔板降级] 类型: @Bulkhead | 接口: /OrdersController/createOrders | 原因: {}",
                t.getMessage());
        return ApiResponse.error("服务繁忙，请稍后重试");
    }

    @PostMapping("/createBatchOrders")
    @Operation(summary = "批量创建订单")
    @Bulkhead(name = "bulkheadA", fallbackMethod = "createBatchOrdersDown")
    public ApiResponse<List<Integer>> createBatchOrders(@RequestBody List<Orders> ordersList) {
        try {
            List<Integer> orderIds = ordersService.createBatchOrders(ordersList);
            return ApiResponse.success("批量创建订单成功", orderIds);
        } catch (Exception e) {
            return ApiResponse.error("批量创建订单失败：" + e.getMessage());
        }
    }

    public ApiResponse<List<Integer>> createBatchOrdersDown(List<Orders> ordersList, Throwable t) {
        log.warn("[隔板降级] 类型: @Bulkhead | 接口: /OrdersController/createBatchOrders | 原因: {}",
                t.getMessage());
        return ApiResponse.error("服务繁忙，请稍后重试");
    }

    @PostMapping("/getOrdersById")
    @Operation(summary = "订单详情（含明细）")
    @RateLimiter(name = "rateLimiterA", fallbackMethod = "getOrdersByIdDown")
    public ApiResponse<Orders> getOrdersById(@RequestBody Integer orderId) {
        return ApiResponse.success(ordersService.getOrdersWithDetails(orderId));
    }

    public ApiResponse<Orders> getOrdersByIdDown(Integer orderId, Throwable t) {
        log.warn("[限流降级] 类型: @RateLimiter | 接口: /OrdersController/getOrdersById | 原因: {}",
                t.getMessage());
        return ApiResponse.error("请求过于频繁，请稍后重试");
    }

    @PostMapping("/getOrdersByIdSimple")
    @Operation(summary = "基本订单信息")
    public ApiResponse<Orders> getOrdersByIdSimple(@RequestBody Integer orderId) {
        return ApiResponse.success(ordersService.getOrdersById(orderId));
    }

    @PostMapping("/listOrdersByUserId")
    @Operation(summary = "用户订单列表")
    @Bulkhead(name = "bulkheadA", fallbackMethod = "listOrdersByUserIdDown")
    public ApiResponse<List<Orders>> listOrdersByUserId(@RequestBody String userId) {
        return ApiResponse.success(ordersService.listOrdersByUserId(userId));
    }

    public ApiResponse<List<Orders>> listOrdersByUserIdDown(String userId, Throwable t) {
        log.warn("[隔板降级] 类型: @Bulkhead | 接口: /OrdersController/listOrdersByUserId | 原因: {}",
                t.getMessage());
        return ApiResponse.error("服务繁忙，请稍后重试");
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
    @RateLimiter(name = "rateLimiterA", fallbackMethod = "payOrdersDown")
    public ApiResponse<String> payOrders(@RequestBody Integer orderId) {
        boolean success = ordersService.payOrders(orderId);
        if (success) {
            return ApiResponse.success("支付成功", null);
        }
        return ApiResponse.error("支付失败");
    }

    public ApiResponse<String> payOrdersDown(Integer orderId, Throwable t) {
        log.warn("[限流降级] 类型: @RateLimiter | 接口: /OrdersController/payOrders | 原因: {}",
                t.getMessage());
        return ApiResponse.error("请求过于频繁，请稍后重试");
    }
}
