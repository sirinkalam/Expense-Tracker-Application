package com.expense.tracker.repository.jdbc;

import com.expense.tracker.config.DatabaseManager;
import com.expense.tracker.domain.Category;
import com.expense.tracker.domain.enums.TransactionType;
import com.expense.tracker.repository.CategoryRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCategoryRepository implements CategoryRepository {
    @Override
    public Category save(Category category) {
        String sql = "INSERT INTO categories(user_id, name, type, created_at) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, category.getUserId());
            statement.setString(2, category.getName());
            statement.setString(3, category.getType().name());
            statement.setString(4, category.getCreatedAt().toString());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    category.setId(keys.getLong(1));
                }
            }
            return category;
        } catch (SQLException e) {
            throw new RuntimeException("Unable to save category: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Category> findById(long id) {
        String sql = "SELECT id, user_id, name, type, created_at FROM categories WHERE id = ?";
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
            throw new RuntimeException("Unable to find category by id", e);
        }
    }

    @Override
    public Optional<Category> findByUserAndNameAndType(long userId, String name, TransactionType type) {
        String sql = "SELECT id, user_id, name, type, created_at FROM categories WHERE user_id = ? AND name = ? AND type = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setString(2, name);
            statement.setString(3, type.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to find category", e);
        }
    }

    @Override
    public List<Category> findByUserAndType(long userId, TransactionType type) {
        String sql = "SELECT id, user_id, name, type, created_at FROM categories WHERE user_id = ? AND type = ? ORDER BY name";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setString(2, type.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Category> categories = new ArrayList<>();
                while (resultSet.next()) {
                    categories.add(map(resultSet));
                }
                return categories;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to list categories by type", e);
        }
    }

    @Override
    public List<Category> findAllByUser(long userId) {
        String sql = "SELECT id, user_id, name, type, created_at FROM categories WHERE user_id = ? ORDER BY type, name";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Category> categories = new ArrayList<>();
                while (resultSet.next()) {
                    categories.add(map(resultSet));
                }
                return categories;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to list all categories", e);
        }
    }

    private Category map(ResultSet resultSet) throws SQLException {
        return new Category(
            resultSet.getLong("id"),
            resultSet.getLong("user_id"),
            resultSet.getString("name"),
            TransactionType.valueOf(resultSet.getString("type")),
            SqlValues.parseDateTime(resultSet.getString("created_at"))
        );
    }
}
