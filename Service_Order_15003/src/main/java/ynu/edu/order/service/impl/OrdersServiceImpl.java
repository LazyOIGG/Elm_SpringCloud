package ynu.edu.order.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import ynu.edu.dto.ApiResponse;
import ynu.edu.entity.Business;
import ynu.edu.entity.Food;
import ynu.edu.entity.OrderDetail;
import ynu.edu.entity.Orders;
import ynu.edu.order.repository.OrderDetailRepository;
import ynu.edu.order.repository.OrdersRepository;
import ynu.edu.order.service.IOrdersService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OrdersServiceImpl implements IOrdersService {

    private final OrdersRepository ordersRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final RestTemplate restTemplate;

    @Override
    public int createOrders(Orders orders) {
        orders.setOrderDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        orders.setOrderState(0);

        log.info("创建订单: userId={}, businessId={}, orderTotal={}", orders.getUserId(), orders.getBusinessId(), orders.getOrderTotal());
        log.info("订单明细数量: {}", orders.getList() != null ? orders.getList().size() : 0);

        Orders savedOrder = ordersRepository.save(orders);
        log.info("订单已保存: orderId={}", savedOrder.getOrderId());

        if (orders.getList() != null && !orders.getList().isEmpty()) {
            for (OrderDetail detail : orders.getList()) {
                detail.setOrderId(savedOrder.getOrderId());
                log.info("保存订单明细: orderId={}, foodId={}, quantity={}", savedOrder.getOrderId(), detail.getFoodId(), detail.getQuantity());
                orderDetailRepository.save(detail);
            }
        }
        return savedOrder.getOrderId();
    }

    @Override
    @Transactional
    public List<Integer> createBatchOrders(List<Orders> ordersList) {
        List<Integer> orderIds = new java.util.ArrayList<>();
        for (Orders orders : ordersList) {
            int orderId = createOrders(orders);
            orderIds.add(orderId);
        }
        return orderIds;
    }

    @Override
    @Transactional(readOnly = true)
    public Orders getOrdersById(Integer orderId) {
        Orders order = ordersRepository.findById(orderId).orElse(null);
        if (order != null) {
            // 填充商家信息
            fillBusinessInfo(order);
        }
        return order;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Orders> listOrdersByUserId(String userId) {
        List<Orders> orders = ordersRepository.findOrdersByUserId(userId);
        // 为每个订单填充订单明细和商家信息
        orders.forEach(order -> {
            // 加载订单明细
            List<OrderDetail> details = orderDetailRepository.findByOrderId(order.getOrderId());
            order.setList(details);
            // 填充商家信息和食品信息
            fillBusinessInfo(order);
        });
        return orders;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Orders> findOrdersByUserAndState(String userId, Integer orderState) {
        List<Orders> orders = ordersRepository.findOrdersByUserAndState(userId, orderState);
        orders.forEach(order -> {
            List<OrderDetail> details = orderDetailRepository.findByOrderId(order.getOrderId());
            order.setList(details);
            fillBusinessInfo(order);
        });
        return orders;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Orders> findOrderHistory(String userId) {
        List<Orders> orders = ordersRepository.findOrderHistory(userId);
        orders.forEach(order -> {
            List<OrderDetail> details = orderDetailRepository.findByOrderId(order.getOrderId());
            order.setList(details);
            fillBusinessInfo(order);
        });
        return orders;
    }

    @Override
    @Transactional(readOnly = true)
    public Orders getOrdersWithDetails(Integer orderId) {
        Orders order = ordersRepository.findById(orderId).orElse(null);
        if (order != null) {
            // 从 orderDetailRepository 查询订单明细
            List<OrderDetail> details = orderDetailRepository.findByOrderId(orderId);
            order.setList(details);
            // 填充商家信息和食品信息
            fillBusinessInfo(order);
            return order;
        }
        return null;
    }

    @Override
    public boolean payOrders(Integer orderId) {
        Orders orders = ordersRepository.findById(orderId).orElse(null);
        if (orders != null) {
            orders.setOrderState(1);
            ordersRepository.save(orders);
            return true;
        }
        return false;
    }

    /**
     * 填充商家信息
     */
    private void fillBusinessInfo(Orders order) {
        try {
            // 通过商家服务获取商家信息
            String url = "http://SERVICE-BUSINESS/BusinessController/getBusinessById";
            log.info("调用商家服务获取商家信息: businessId={}", order.getBusinessId());
            ApiResponse<Business> response = restTemplate.postForObject(url, order.getBusinessId(), ApiResponse.class);
            log.info("商家服务响应: {}", response);
            if (response != null && response.getCode() == 0 && response.getData() != null) {
                Business business = new Business();
                // 手动映射字段（因为 RestTemplate 返回的是 LinkedHashMap）
                java.util.Map<String, Object> data = (java.util.Map<String, Object>) response.getData();
                business.setBusinessId((Integer) data.get("businessId"));
                business.setBusinessName((String) data.get("businessName"));
                business.setBusinessExplain((String) data.get("businessExplain"));
                business.setBusinessImg((String) data.get("businessImg"));
                business.setBusinessAddress((String) data.get("businessAddress"));
                if (data.get("deliveryPrice") != null) {
                    business.setDeliveryPrice(new java.math.BigDecimal(data.get("deliveryPrice").toString()));
                }
                if (data.get("starPrice") != null) {
                    business.setStarPrice(new java.math.BigDecimal(data.get("starPrice").toString()));
                }
                order.setBusiness(business);
                log.info("商家信息填充成功: businessName={}", business.getBusinessName());
            } else {
                log.warn("商家服务返回数据为空或格式错误: response={}", response);
            }
        } catch (Exception e) {
            log.error("获取商家信息失败: businessId={}, error={}", order.getBusinessId(), e.getMessage(), e);
            // 设置默认商家信息
            Business business = new Business();
            business.setBusinessId(order.getBusinessId());
            business.setBusinessName("商家#" + order.getBusinessId());
            order.setBusiness(business);
        }

        // 填充订单明细中的食品信息
        if (order.getList() != null) {
            order.getList().forEach(this::fillFoodInfo);
        }
    }

    /**
     * 填充食品信息
     */
    private void fillFoodInfo(OrderDetail detail) {
        try {
            // 通过商家服务获取食品信息
            String url = "http://SERVICE-BUSINESS/FoodController/getFoodById";
            log.info("调用商家服务获取食品信息: foodId={}", detail.getFoodId());
            ApiResponse<Food> response = restTemplate.postForObject(url, detail.getFoodId(), ApiResponse.class);
            log.info("食品服务响应: {}", response);
            if (response != null && response.getCode() == 0 && response.getData() != null) {
                Food food = new Food();
                // 手动映射字段
                java.util.Map<String, Object> data = (java.util.Map<String, Object>) response.getData();
                food.setFoodId((Integer) data.get("foodId"));
                food.setFoodName((String) data.get("foodName"));
                food.setFoodExplain((String) data.get("foodExplain"));
                food.setFoodImg((String) data.get("foodImg"));
                if (data.get("foodPrice") != null) {
                    food.setFoodPrice(new java.math.BigDecimal(data.get("foodPrice").toString()));
                }
                food.setBusinessId((Integer) data.get("businessId"));
                detail.setFood(food);
                log.info("食品信息填充成功: foodName={}", food.getFoodName());
            } else {
                log.warn("食品服务返回数据为空或格式错误: response={}", response);
            }
        } catch (Exception e) {
            log.error("获取食品信息失败: foodId={}, error={}", detail.getFoodId(), e.getMessage(), e);
            // 设置默认食品信息
            Food food = new Food();
            food.setFoodId(detail.getFoodId());
            food.setFoodName("食品#" + detail.getFoodId());
            food.setFoodPrice(java.math.BigDecimal.ZERO);
            detail.setFood(food);
        }
    }
}
