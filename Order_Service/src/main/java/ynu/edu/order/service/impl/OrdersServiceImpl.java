package ynu.edu.order.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ynu.edu.order.service.IOrdersService;
import ynu.edu.entity.OrderDetail;
import ynu.edu.entity.Orders;
import ynu.edu.order.repository.OrderDetailRepository;
import ynu.edu.order.repository.OrdersRepository;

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

    @Override
    public int createOrders(Orders orders) {
        orders.setOrderDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        orders.setOrderState(0);
        Orders savedOrder = ordersRepository.save(orders);

        if (orders.getList() != null) {
            for (OrderDetail detail : orders.getList()) {
                detail.setOrderId(savedOrder.getOrderId());
                orderDetailRepository.save(detail);
            }
        }
        return savedOrder.getOrderId();
    }

    @Override
    @Transactional(readOnly = true)
    public Orders getOrdersById(Integer orderId) {
        return ordersRepository.findById(orderId).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Orders> listOrdersByUserId(String userId) {
        return ordersRepository.findOrdersByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Orders> findOrdersByUserAndState(String userId, Integer orderState) {
        return ordersRepository.findOrdersByUserAndState(userId, orderState);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Orders> findOrderHistory(String userId) {
        return ordersRepository.findOrderHistory(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Orders getOrdersWithDetails(Integer orderId) {
        List<Orders> list = ordersRepository.findOrdersByIdWithDetails(orderId);
        if (list != null && !list.isEmpty()) {
            Orders order = list.get(0);
            if (order.getList() == null || order.getList().isEmpty()) {
                List<OrderDetail> details = orderDetailRepository.findByOrderId(orderId);
                order.setList(details);
            }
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
}
