package com.campusclub.dao;

import com.campusclub.entity.User;
import com.campusclub.utils.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class UserDao {
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, real_name, role, create_time FROM users WHERE username = ?";

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }
        }

        return null;
    }

    public int addUser(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, real_name, role) VALUES (?, ?, ?, ?)";

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getRealName());
            statement.setString(4, user.getRole());
            return statement.executeUpdate();
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        Timestamp createTime = resultSet.getTimestamp("create_time");

        return new User(
                resultSet.getInt("id"),
                resultSet.getString("username"),
                resultSet.getString("password_hash"),
                resultSet.getString("real_name"),
                resultSet.getString("role"),
                createTime == null ? null : createTime.toLocalDateTime()
        );
    }
}
