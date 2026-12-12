package com.yomato.dao;

import java.sql.SQLException;
import java.util.List;
import com.yomato.model.CartItem;

public interface CartItemDAO {

    boolean addCartItem(CartItem cartItem) throws SQLException;

    List<CartItem> getCartItemsByCartId(int cartId) throws SQLException;

    boolean updateQuantity(int cartItemId, int quantity) throws SQLException;

    boolean removeCartItem(int cartItemId, int cartId) throws SQLException;

    boolean clearCart(int cartId) throws SQLException;
}