
package com.yomato.daoimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.yomato.dao.UserAddressDAO;
import com.yomato.model.UserAddress;
import com.yomato.util.DBConnection;

public class UserAddressDAOImpl implements UserAddressDAO {

    @Override
    public boolean addAddress(UserAddress address) throws SQLException {

        String sql = "INSERT INTO user_addresses "
                + "(user_id, address_type, full_address, city, state, pincode, is_default) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, address.getUserId());
            ps.setString(2, address.getAddressType());
            ps.setString(3, address.getFullAddress());
            ps.setString(4, address.getCity());
            ps.setString(5, address.getState());
            ps.setString(6, address.getPincode());
            ps.setBoolean(7, address.isDefault());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<UserAddress> getAddressesByUserId(int userId)
            throws SQLException {

        List<UserAddress> addresses = new ArrayList<>();

        String sql = "SELECT * FROM user_addresses WHERE user_id = ? "
                + "ORDER BY is_default DESC, address_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    addresses.add(mapAddress(rs));
                }
            }
        }

        return addresses;
    }

    @Override
    public UserAddress getAddressById(int addressId, int userId)
            throws SQLException {

        String sql = "SELECT * FROM user_addresses "
                + "WHERE address_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, addressId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAddress(rs);
                }
            }
        }

        return null;
    }

    @Override
    public boolean setDefaultAddress(int addressId, int userId)
            throws SQLException {

        String updateAll = "UPDATE user_addresses SET is_default = FALSE "
                + "WHERE user_id = ?";

        String updateSelected = "UPDATE user_addresses SET is_default = TRUE "
                + "WHERE address_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps1 = con.prepareStatement(updateAll);
                 PreparedStatement ps2 = con.prepareStatement(updateSelected)) {

                ps1.setInt(1, userId);
                ps1.executeUpdate();

                ps2.setInt(1, addressId);
                ps2.setInt(2, userId);

                int updated = ps2.executeUpdate();

                if (updated > 0) {
                    con.commit();
                    return true;
                } else {
                    con.rollback();
                    return false;
                }

            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private UserAddress mapAddress(ResultSet rs) throws SQLException {

        UserAddress address = new UserAddress();

        address.setAddressId(rs.getInt("address_id"));
        address.setUserId(rs.getInt("user_id"));
        address.setAddressType(rs.getString("address_type"));
        address.setFullAddress(rs.getString("full_address"));
        address.setCity(rs.getString("city"));
        address.setState(rs.getString("state"));
        address.setPincode(rs.getString("pincode"));
        address.setDefault(rs.getBoolean("is_default"));

        return address;
    }
}
