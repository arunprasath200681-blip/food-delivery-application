package com.yomato.dao;

import java.sql.SQLException;
import com.yomato.model.User;

public interface UserDAO {

    boolean registerUser(User user) throws SQLException;

    User getUserByEmail(String email) throws SQLException;

    User getUserById(int userId) throws SQLException;
}