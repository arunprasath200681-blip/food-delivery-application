package com.yomato.dao;

import java.sql.SQLException;
import java.util.List;
import com.yomato.model.OrderItem;

public interface OrderItemDAO {

    boolean addOrderItem(OrderItem orderItem) throws SQLException;

    List<OrderItem> getOrderItemsByOrderId(int orderId) throws SQLException;
}