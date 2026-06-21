package ynu.edu.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ynu.edu.entity.Orders;

import java.util.List;

@Repository
public interface OrdersRepository extends JpaRepository<Orders, Integer> {

    @Query("SELECT DISTINCT o FROM Orders o LEFT JOIN FETCH o.list WHERE o.userId = :userId ORDER BY o.orderId DESC")
    List<Orders> findOrdersByUserId(@Param("userId") String userId);

    @Query("SELECT DISTINCT o FROM Orders o LEFT JOIN FETCH o.list WHERE o.userId = :userId AND o.orderState = :orderState ORDER BY o.orderId DESC")
    List<Orders> findOrdersByUserAndState(@Param("userId") String userId, @Param("orderState") Integer orderState);

    @Query("SELECT DISTINCT o FROM Orders o LEFT JOIN FETCH o.list WHERE o.userId = :userId ORDER BY o.orderId DESC")
    List<Orders> findOrderHistory(@Param("userId") String userId);

    @Query("SELECT DISTINCT o FROM Orders o LEFT JOIN FETCH o.list WHERE o.orderId = :orderId")
    List<Orders> findOrdersByIdWithDetails(@Param("orderId") Integer orderId);
}
