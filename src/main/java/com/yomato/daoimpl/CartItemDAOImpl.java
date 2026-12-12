
package com.yomato.daoimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.yomato.dao.CartItemDAO;
import com.yomato.model.CartItem;
import com.yomato.util.DBConnection;

public class CartItemDAOImpl implements CartItemDAO {

    @Override
    public boolean addCartItem(CartItem cartItem) throws SQLException {

        String sql = "INSERT INTO cart_items "
                + "(cart_id, item_id, quantity, unit_price) "
                + "VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "quantity = quantity + VALUES(quantity), "
                + "unit_price = VALUES(unit_price)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartItem.getCartId());
            ps.setInt(2, cartItem.getItemId());
            ps.setInt(3, cartItem.getQuantity());
            ps.setBigDecimal(4, cartItem.getUnitPrice());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<CartItem> getCartItemsByCartId(int cartId)
            throws SQLException {

        List<CartItem> items = new ArrayList<>();

        String sql = "SELECT * FROM cart_items WHERE cart_id = ? "
                + "ORDER BY cart_item_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    CartItem item = new CartItem();

                    item.setCartItemId(rs.getInt("cart_item_id"));
                    item.setCartId(rs.getInt("cart_id"));
                    item.setItemId(rs.getInt("item_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));

                    items.add(item);
                }
            }
        }

        return items;
    }

    @Override
    public boolean updateQuantity(int cartItemId, int quantity)
            throws SQLException {

        if (quantity <= 0) {
            return false;
        }

        String sql = "UPDATE cart_items SET quantity = ? "
                + "WHERE cart_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, cartItemId);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean removeCartItem(int cartItemId, int cartId)
            throws SQLException {

        String sql = "DELETE FROM cart_items "
                + "WHERE cart_item_id = ? AND cart_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartItemId);
            ps.setInt(2, cartId);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean clearCart(int cartId) throws SQLException {

        String sql = "DELETE FROM cart_items WHERE cart_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

            ps.executeUpdate();
            return true;
        }
    }
}
