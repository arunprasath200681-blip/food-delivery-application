package com.yomato.dao;

import java.sql.SQLException;
import java.util.List;
import com.yomato.model.Restaurant;

public interface RestaurantDAO {

    List<Restaurant> getAllActiveRestaurants() throws SQLException;

    Restaurant getRestaurantById(int restaurantId) throws SQLException;
}