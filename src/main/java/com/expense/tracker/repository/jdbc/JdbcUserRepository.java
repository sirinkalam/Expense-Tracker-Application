package com.expense.tracker.repository.jdbc;

import com.expense.tracker.config.DatabaseManager;
import com.expense.tracker.domain.UserProfile;
import com.expense.tracker.repository.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcUserRepository implements UserRepository {
    @Override
    public UserProfile save(UserProfile user) {
        String sql = "INSERT INTO users(username, password_hash, salt, created_at) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getSalt());
            statement.setString(4, user.getCreatedAt().toString());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getLong(1));
                }
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Unable to save user: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<UserProfile> findByUsername(String username) {
        String sql = "SELECT id, username, password_hash, salt, created_at FROM users WHERE username = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to find user by username: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<UserProfile> findById(long id) {
        String sql = "SELECT id, username, password_hash, salt, created_at FROM users WHERE id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to find user by id: " + e.getMessage(), e);
        }
    }

    private UserProfile map(ResultSet resultSet) throws SQLException {
        return new UserProfile(
            resultSet.getLong("id"),
            resultSet.getString("username"),
            resultSet.getString("password_hash"),
            resultSet.getString("salt"),
            SqlValues.parseDateTime(resultSet.getString("created_at"))
        );
    }
}
