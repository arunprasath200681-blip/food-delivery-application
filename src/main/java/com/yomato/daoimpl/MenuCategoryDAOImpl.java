
package com.yomato.daoimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.yomato.dao.MenuCategoryDAO;
import com.yomato.model.MenuCategory;
import com.yomato.util.DBConnection;

public class MenuCategoryDAOImpl implements MenuCategoryDAO {

    @Override
    public List<MenuCategory> getCategoriesByRestaurantId(int restaurantId)
            throws SQLException {

        List<MenuCategory> categories = new ArrayList<>();

        String sql = "SELECT * FROM menu_categories "
                + "WHERE restaurant_id = ? ORDER BY category_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, restaurantId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    MenuCategory category = new MenuCategory();

                    category.setCategoryId(rs.getInt("category_id"));
                    category.setRestaurantId(rs.getInt("restaurant_id"));
                    category.setCategoryName(rs.getString("category_name"));

                    categories.add(category);
                }
            }
        }

        return categories;
    }
}
