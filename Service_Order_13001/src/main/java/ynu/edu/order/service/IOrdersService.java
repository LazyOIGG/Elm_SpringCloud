package ynu.edu.order.service;

import ynu.edu.entity.Orders;

import java.util.List;

public interface IOrdersService {
    int createOrders(Orders orders);
    List<Integer> createBatchOrders(List<Orders> ordersList);
    Orders getOrdersById(Integer orderId);
    List<Orders> listOrdersByUserId(String userId);
    List<Orders> findOrdersByUserAndState(String userId, Integer orderState);
    List<Orders> findOrderHistory(String userId);
    Orders getOrdersWithDetails(Integer orderId);
    boolean payOrders(Integer orderId);
}
