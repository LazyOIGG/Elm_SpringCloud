package ynu.edu.cart.service;

import ynu.edu.entity.Cart;

import java.util.List;

public interface ICartService {
    List<Cart> listCart(String userId, Integer businessId);
    int saveCart(Cart cart);
    int updateCart(Cart cart);
    int removeCart(Cart cart);
    void clearCart(String userId, Integer businessId);
}
