package com.yomato.dao;

import java.sql.SQLException;
import com.yomato.model.Cart;

public interface CartDAO {

    Cart getCartByUserId(int userId) throws SQLException;

    int createCart(int userId) throws SQLException;
}