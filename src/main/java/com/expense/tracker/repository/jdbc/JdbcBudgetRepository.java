package com.expense.tracker.repository.jdbc;

import com.expense.tracker.config.DatabaseManager;
import com.expense.tracker.domain.Budget;
import com.expense.tracker.repository.BudgetRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcBudgetRepository implements BudgetRepository {
    @Override
    public Budget upsert(Budget budget) {
        String sql = """
            INSERT INTO budgets(user_id, category_id, month_year, limit_amount, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT(user_id, category_id, month_year)
            DO UPDATE SET
                limit_amount = excluded.limit_amount,
                updated_at = excluded.updated_at
        """;

        String now = SqlValues.now();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, budget.getUserId());
            statement.setLong(2, budget.getCategoryId());
            statement.setString(3, SqlValues.yearMonth(budget.getMonthYear()));
            statement.setBigDecimal(4, budget.getLimitAmount());
            statement.setString(5, now);
            statement.setString(6, now);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Unable to upsert budget", e);
        }

        return findByUserCategoryAndMonth(budget.getUserId(), budget.getCategoryId(), budget.getMonthYear())
            .orElseThrow(() -> new RuntimeException("Unable to fetch saved budget"));
    }

    @Override
    public Optional<Budget> findByUserCategoryAndMonth(long userId, long categoryId, YearMonth monthYear) {
        String sql = """
            SELECT b.id, b.user_id, b.category_id, c.name AS category_name, b.month_year, b.limit_amount,
                   b.created_at, b.updated_at
            FROM budgets b
            JOIN categories c ON c.id = b.category_id
            WHERE b.user_id = ? AND b.category_id = ? AND b.month_year = ?
        """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, categoryId);
            statement.setString(3, monthYear.toString());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to find budget", e);
        }
    }

    @Override
    public List<Budget> findByUserAndMonth(long userId, YearMonth monthYear) {
        String sql = """
            SELECT b.id, b.user_id, b.category_id, c.name AS category_name, b.month_year, b.limit_amount,
                   b.created_at, b.updated_at
            FROM budgets b
            JOIN categories c ON c.id = b.category_id
            WHERE b.user_id = ? AND b.month_year = ?
            ORDER BY c.name
        """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setString(2, monthYear.toString());
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Budget> budgets = new ArrayList<>();
                while (resultSet.next()) {
                    budgets.add(map(resultSet));
                }
                return budgets;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to list budgets for month", e);
        }
    }

    @Override
    public List<Budget> findByUser(long userId) {
        String sql = """
            SELECT b.id, b.user_id, b.category_id, c.name AS category_name, b.month_year, b.limit_amount,
                   b.created_at, b.updated_at
            FROM budgets b
            JOIN categories c ON c.id = b.category_id
            WHERE b.user_id = ?
            ORDER BY b.month_year DESC, c.name
        """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Budget> budgets = new ArrayList<>();
                while (resultSet.next()) {
                    budgets.add(map(resultSet));
                }
                return budgets;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to list budgets", e);
        }
    }

    private Budget map(ResultSet resultSet) throws SQLException {
        return new Budget(
            resultSet.getLong("id"),
            resultSet.getLong("user_id"),
            resultSet.getLong("category_id"),
            resultSet.getString("category_name"),
            SqlValues.parseYearMonth(resultSet.getString("month_year")),
            resultSet.getBigDecimal("limit_amount"),
            SqlValues.parseDateTime(resultSet.getString("created_at")),
            SqlValues.parseDateTime(resultSet.getString("updated_at"))
        );
    }
}
