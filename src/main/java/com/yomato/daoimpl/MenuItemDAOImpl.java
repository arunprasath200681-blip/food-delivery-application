
package com.yomato.daoimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.yomato.dao.MenuItemDAO;
import com.yomato.model.MenuItem;
import com.yomato.util.DBConnection;

public class MenuItemDAOImpl implements MenuItemDAO {

    @Override
    public List<MenuItem> getMenuItemsByRestaurantId(int restaurantId)
            throws SQLException {

        List<MenuItem> items = new ArrayList<>();

        String sql = "SELECT * FROM menu_items "
                + "WHERE restaurant_id = ? "
                + "AND availability_status = 'AVAILABLE' "
                + "ORDER BY category_id, item_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, restaurantId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapMenuItem(rs));
                }
            }
        }

        return items;
    }

    @Override
    public List<MenuItem> getMenuItemsByCategoryId(int categoryId)
            throws SQLException {

        List<MenuItem> items = new ArrayList<>();

        String sql = "SELECT * FROM menu_items "
                + "WHERE category_id = ? "
                + "AND availability_status = 'AVAILABLE' "
                + "ORDER BY item_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, categoryId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapMenuItem(rs));
                }
            }
        }

        return items;
    }

    @Override
    public MenuItem getMenuItemById(int itemId) throws SQLException {

        String sql = "SELECT * FROM menu_items "
                + "WHERE item_id = ? AND availability_status = 'AVAILABLE'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, itemId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapMenuItem(rs);
                }
            }
        }

        return null;
    }

    private MenuItem mapMenuItem(ResultSet rs) throws SQLException {

        MenuItem item = new MenuItem();

        item.setItemId(rs.getInt("item_id"));
        item.setRestaurantId(rs.getInt("restaurant_id"));
        item.setCategoryId(rs.getInt("category_id"));
        item.setItemName(rs.getString("item_name"));
        item.setDescription(rs.getString("description"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setImageUrl(rs.getString("image_url"));
        item.setAvailabilityStatus(rs.getString("availability_status"));

        return item;
    }
}
