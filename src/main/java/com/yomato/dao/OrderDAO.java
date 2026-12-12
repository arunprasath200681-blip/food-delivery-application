package com.yomato.dao;

import java.sql.SQLException;
import java.util.List;
import com.yomato.model.Order;

public interface OrderDAO {

    int createOrder(Order order) throws SQLException;

    Order getOrderById(int orderId) throws SQLException;

    List<Order> getOrdersByUserId(int userId) throws SQLException;

    boolean updateOrderStatus(int orderId, String orderStatus) throws SQLException;
}