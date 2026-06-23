package ynu.edu.cart.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ynu.edu.cart.service.ICartService;
import ynu.edu.entity.Cart;
import ynu.edu.cart.repository.CartRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements ICartService {

    private final CartRepository cartRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Cart> listCart(String userId, Integer businessId) {
        if (businessId != null) {
            return cartRepository.findByUserIdAndBusinessId(userId, businessId);
        }
        return cartRepository.findByUserId(userId);
    }

    @Override
    public int saveCart(Cart cart) {
        Optional<Cart> existing = cartRepository.findByUserIdAndFoodIdAndBusinessId(
                cart.getUserId(), cart.getFoodId(), cart.getBusinessId());
        if (existing.isPresent()) {
            Cart c = existing.get();
            c.setQuantity(c.getQuantity() + 1);
            cartRepository.save(c);
            return 1;
        }
        cart.setQuantity(1);
        cartRepository.save(cart);
        return 1;
    }

    @Override
    public int updateCart(Cart cart) {
        return cartRepository.updateCart(cart.getUserId(), cart.getFoodId(),
                cart.getBusinessId(), cart.getQuantity());
    }

    @Override
    public int removeCart(Cart cart) {
        if (cart.getFoodId() != null) {
            return cartRepository.removeCartByUserIdAndBusinessIdAndFoodId(
                    cart.getUserId(), cart.getBusinessId(), cart.getFoodId());
        }
        return cartRepository.removeCartByUserIdAndBusinessId(cart.getUserId(), cart.getBusinessId());
    }

    @Override
    public void clearCart(String userId, Integer businessId) {
        cartRepository.deleteByUserIdAndBusinessId(userId, businessId);
    }
}
