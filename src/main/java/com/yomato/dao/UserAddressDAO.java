package com.yomato.dao;

import java.sql.SQLException;
import java.util.List;
import com.yomato.model.UserAddress;

public interface UserAddressDAO {

    boolean addAddress(UserAddress address) throws SQLException;

    List<UserAddress> getAddressesByUserId(int userId) throws SQLException;

    UserAddress getAddressById(int addressId, int userId) throws SQLException;

    boolean setDefaultAddress(int addressId, int userId) throws SQLException;
}