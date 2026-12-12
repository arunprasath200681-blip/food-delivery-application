package com.yomato.dao;

import java.sql.SQLException;
import java.util.List;
import com.yomato.model.MenuCategory;

public interface MenuCategoryDAO {

    List<MenuCategory> getCategoriesByRestaurantId(int restaurantId) throws SQLException;
}