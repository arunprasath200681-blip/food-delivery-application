
package com.yomato.daoimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.yomato.dao.RestaurantDAO;
import com.yomato.model.Restaurant;
import com.yomato.util.DBConnection;

public class RestaurantDAOImpl implements RestaurantDAO {

    @Override
    public List<Restaurant> getAllActiveRestaurants() throws SQLException {

        List<Restaurant> restaurants = new ArrayList<>();

        String sql = "SELECT * FROM restaurants "
                + "WHERE status = 'ACTIVE' ORDER BY restaurant_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                restaurants.add(mapRestaurant(rs));
            }
        }

        return restaurants;
    }

    @Override
    public Restaurant getRestaurantById(int restaurantId)
            throws SQLException {

        String sql = "SELECT * FROM restaurants "
                + "WHERE restaurant_id = ? AND status = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, restaurantId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRestaurant(rs);
                }
            }
        }

        return null;
    }

    private Restaurant mapRestaurant(ResultSet rs) throws SQLException {

        Restaurant restaurant = new Restaurant();

        restaurant.setRestaurantId(rs.getInt("restaurant_id"));
        restaurant.setRestaurantName(rs.getString("restaurant_name"));
        restaurant.setDescription(rs.getString("description"));
        restaurant.setImageUrl(rs.getString("image_url"));
        restaurant.setAddress(rs.getString("address"));
        restaurant.setCity(rs.getString("city"));
        restaurant.setRating(rs.getBigDecimal("rating"));
        restaurant.setDeliveryTime(rs.getString("delivery_time"));
        restaurant.setStatus(rs.getString("status"));
        restaurant.setCreatedAt(rs.getTimestamp("created_at"));

        return restaurant;
    }
}
