package com.yomato.dao;

import java.sql.SQLException;
import java.util.List;
import com.yomato.model.MenuItem;

public interface MenuItemDAO {

    List<MenuItem> getMenuItemsByRestaurantId(int restaurantId) throws SQLException;

    List<MenuItem> getMenuItemsByCategoryId(int categoryId) throws SQLException;

    MenuItem getMenuItemById(int itemId) throws SQLException;
}