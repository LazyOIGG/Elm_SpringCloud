package ynu.edu.order.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ynu.edu.entity.OrderDetail;
import ynu.edu.entity.Orders;
import ynu.edu.order.service.IOrdersService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * OrdersController 单元测试
 * 验证订单控制器能否正常调用服务层并正确返回数据
 */
@ExtendWith(MockitoExtension.class)
class OrdersControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private IOrdersService ordersService;

    @InjectMocks
    private OrdersController ordersController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(ordersController).build();
    }

    private Orders sampleOrder() {
        return Orders.builder()
                .orderId(1)
                .userId("u001")
                .businessId(1)
                .orderDate("2026-06-21")
                .orderTotal(new BigDecimal("36.00"))
                .daId(1)
                .orderState(0)
                .build();
    }

    private Orders samplePaidOrder() {
        return Orders.builder()
                .orderId(2)
                .userId("u001")
                .businessId(1)
                .orderDate("2026-06-20")
                .orderTotal(new BigDecimal("50.00"))
                .daId(1)
                .orderState(1)
                .build();
    }

    // ========== /createOrders 创建订单 ==========

    @Test
    @DisplayName("创建订单成功")
    void createOrders_success() throws Exception {
        Orders newOrder = Orders.builder()
                .userId("u001")
                .businessId(1)
                .orderTotal(new BigDecimal("36.00"))
                .list(Arrays.asList(
                        OrderDetail.builder().foodId(1).quantity(2).build(),
                        OrderDetail.builder().foodId(2).quantity(1).build()
                ))
                .build();

        when(ordersService.createOrders(any(Orders.class))).thenReturn(1);

        mockMvc.perform(post("/OrdersController/createOrders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newOrder)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(1))
                .andExpect(jsonPath("$.msg").value("订单创建成功"));
    }

    @Test
    @DisplayName("创建订单失败 - 服务异常")
    void createOrders_fail() throws Exception {
        when(ordersService.createOrders(any(Orders.class)))
                .thenThrow(new RuntimeException("库存不足"));

        Orders newOrder = Orders.builder()
                .userId("u001")
                .businessId(1)
                .build();

        mockMvc.perform(post("/OrdersController/createOrders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newOrder)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.msg").value(org.hamcrest.Matchers.containsString("订单创建失败")));
    }

    // ========== /createBatchOrders 批量创建订单 ==========

    @Test
    @DisplayName("批量创建订单成功")
    void createBatchOrders_success() throws Exception {
        Orders order1 = Orders.builder().userId("u001").businessId(1).build();
        Orders order2 = Orders.builder().userId("u001").businessId(2).build();
        List<Orders> ordersList = Arrays.asList(order1, order2);

        when(ordersService.createBatchOrders(anyList())).thenReturn(Arrays.asList(1, 2));

        mockMvc.perform(post("/OrdersController/createBatchOrders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ordersList)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0]").value(1))
                .andExpect(jsonPath("$.data[1]").value(2))
                .andExpect(jsonPath("$.msg").value("批量创建订单成功"));
    }

    @Test
    @DisplayName("批量创建订单失败 - 服务异常")
    void createBatchOrders_fail() throws Exception {
        when(ordersService.createBatchOrders(anyList()))
                .thenThrow(new RuntimeException("批量创建失败"));

        List<Orders> ordersList = Arrays.asList(
                Orders.builder().userId("u001").businessId(1).build());

        mockMvc.perform(post("/OrdersController/createBatchOrders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ordersList)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.msg").value(org.hamcrest.Matchers.containsString("批量创建订单失败")));
    }

    // ========== /getOrdersById 订单详情（含明细） ==========

    @Test
    @DisplayName("查询订单详情 - 含明细")
    void getOrdersById_withDetails() throws Exception {
        Orders order = sampleOrder();
        order.setList(Arrays.asList(
                OrderDetail.builder().odId(1).orderId(1).foodId(1).quantity(2).build(),
                OrderDetail.builder().odId(2).orderId(1).foodId(2).quantity(1).build()
        ));

        when(ordersService.getOrdersWithDetails(1)).thenReturn(order);

        mockMvc.perform(post("/OrdersController/getOrdersById")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.orderId").value(1))
                .andExpect(jsonPath("$.data.userId").value("u001"))
                .andExpect(jsonPath("$.data.orderTotal").value(36.00))
                .andExpect(jsonPath("$.data.list.length()").value(2))
                .andExpect(jsonPath("$.data.list[0].foodId").value(1))
                .andExpect(jsonPath("$.data.list[0].quantity").value(2));
    }

    @Test
    @DisplayName("查询订单详情 - 订单不存在")
    void getOrdersById_notFound() throws Exception {
        when(ordersService.getOrdersWithDetails(999)).thenReturn(null);

        mockMvc.perform(post("/OrdersController/getOrdersById")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    // ========== /getOrdersByIdSimple 基本订单信息 ==========

    @Test
    @DisplayName("查询基本订单信息")
    void getOrdersByIdSimple_success() throws Exception {
        when(ordersService.getOrdersById(1)).thenReturn(sampleOrder());

        mockMvc.perform(post("/OrdersController/getOrdersByIdSimple")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.orderId").value(1))
                .andExpect(jsonPath("$.data.userId").value("u001"))
                .andExpect(jsonPath("$.data.orderTotal").value(36.00))
                .andExpect(jsonPath("$.data.orderState").value(0));
    }

    // ========== /listOrdersByUserId 用户订单列表 ==========

    @Test
    @DisplayName("查询用户订单列表 - 有结果")
    void listOrdersByUserId_hasResults() throws Exception {
        List<Orders> orders = Arrays.asList(sampleOrder(), samplePaidOrder());
        when(ordersService.listOrdersByUserId(anyString())).thenReturn(orders);

        mockMvc.perform(post("/OrdersController/listOrdersByUserId")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"u001\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].orderState").value(0))
                .andExpect(jsonPath("$.data[1].orderState").value(1));
    }

    @Test
    @DisplayName("查询用户订单列表 - 无结果")
    void listOrdersByUserId_empty() throws Exception {
        when(ordersService.listOrdersByUserId(anyString())).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/OrdersController/listOrdersByUserId")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"u999\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(0));
    }

    // ========== /findOrdersByUserAndState 按状态查订单 ==========

    @Test
    @DisplayName("按状态查订单 - 未支付")
    void findOrdersByUserAndState_unpaid() throws Exception {
        when(ordersService.findOrdersByUserAndState("u001", 0))
                .thenReturn(Arrays.asList(sampleOrder()));

        Orders request = Orders.builder().userId("u001").orderState(0).build();

        mockMvc.perform(post("/OrdersController/findOrdersByUserAndState")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].orderState").value(0));
    }

    @Test
    @DisplayName("按状态查订单 - 已支付")
    void findOrdersByUserAndState_paid() throws Exception {
        when(ordersService.findOrdersByUserAndState("u001", 1))
                .thenReturn(Arrays.asList(samplePaidOrder()));

        Orders request = Orders.builder().userId("u001").orderState(1).build();

        mockMvc.perform(post("/OrdersController/findOrdersByUserAndState")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].orderState").value(1));
    }

    // ========== /findOrderHistory 历史订单 ==========

    @Test
    @DisplayName("查询历史订单")
    void findOrderHistory_success() throws Exception {
        List<Orders> orders = Arrays.asList(sampleOrder(), samplePaidOrder());
        when(ordersService.findOrderHistory(anyString())).thenReturn(orders);

        mockMvc.perform(post("/OrdersController/findOrderHistory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"u001\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].orderId").value(1))
                .andExpect(jsonPath("$.data[1].orderId").value(2));
    }

    // ========== /payOrders 支付订单 ==========

    @Test
    @DisplayName("支付订单成功")
    void payOrders_success() throws Exception {
        when(ordersService.payOrders(1)).thenReturn(true);

        mockMvc.perform(post("/OrdersController/payOrders")
                        .param("orderId", "1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.msg").value("支付成功"));
    }

    @Test
    @DisplayName("支付订单失败 - 订单不存在")
    void payOrders_fail() throws Exception {
        when(ordersService.payOrders(999)).thenReturn(false);

        mockMvc.perform(post("/OrdersController/payOrders")
                        .param("orderId", "999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(-1))
                .andExpect(jsonPath("$.msg").value("支付失败"));
    }
}
