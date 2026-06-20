package ynu.edu.cart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ynu.edu.entity.Cart;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Integer> {

    List<Cart> findByUserId(String userId);

    List<Cart> findByUserIdAndBusinessId(String userId, Integer businessId);

    Optional<Cart> findByUserIdAndFoodIdAndBusinessId(String userId, Integer foodId, Integer businessId);

    @Modifying
    @Query("UPDATE Cart c SET c.quantity = :quantity WHERE c.userId = :userId AND c.foodId = :foodId AND c.businessId = :businessId")
    int updateCart(@Param("userId") String userId, @Param("foodId") Integer foodId,
                   @Param("businessId") Integer businessId, @Param("quantity") Integer quantity);

    @Modifying
    @Query("DELETE FROM Cart c WHERE c.userId = :userId AND c.businessId = :businessId")
    int removeCartByUserIdAndBusinessId(@Param("userId") String userId, @Param("businessId") Integer businessId);

    @Modifying
    @Query("DELETE FROM Cart c WHERE c.userId = :userId AND c.businessId = :businessId AND c.foodId = :foodId")
    int removeCartByUserIdAndBusinessIdAndFoodId(@Param("userId") String userId, @Param("businessId") Integer businessId, @Param("foodId") Integer foodId);

    void deleteByUserIdAndBusinessId(String userId, Integer businessId);
}
