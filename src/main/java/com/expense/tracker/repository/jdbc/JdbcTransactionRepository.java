package com.expense.tracker.repository.jdbc;

import com.expense.tracker.config.DatabaseManager;
import com.expense.tracker.domain.Transaction;
import com.expense.tracker.domain.enums.TransactionType;
import com.expense.tracker.repository.TransactionRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcTransactionRepository implements TransactionRepository {
    @Override
    public Transaction save(Transaction transaction) {
        String sql = """
            INSERT INTO transactions(user_id, category_id, type, amount, transaction_date, description, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, transaction.getUserId());
            statement.setLong(2, transaction.getCategoryId());
            statement.setString(3, transaction.getType().name());
            statement.setBigDecimal(4, transaction.getAmount());
            statement.setString(5, transaction.getTransactionDate().toString());
            statement.setString(6, transaction.getDescription());
            statement.setString(7, transaction.getCreatedAt().toString());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    transaction.setId(keys.getLong(1));
                }
            }
            return transaction;
        } catch (SQLException e) {
            throw new RuntimeException("Unable to create transaction", e);
        }
    }

    @Override
    public Transaction update(Transaction transaction) {
        String sql = """
            UPDATE transactions
            SET category_id = ?, type = ?, amount = ?, transaction_date = ?, description = ?, updated_at = ?
            WHERE id = ? AND user_id = ?
        """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, transaction.getCategoryId());
            statement.setString(2, transaction.getType().name());
            statement.setBigDecimal(3, transaction.getAmount());
            statement.setString(4, transaction.getTransactionDate().toString());
            statement.setString(5, transaction.getDescription());
            statement.setString(6, SqlValues.now());
            statement.setLong(7, transaction.getId());
            statement.setLong(8, transaction.getUserId());
            int rows = statement.executeUpdate();
            if (rows == 0) {
                throw new RuntimeException("Transaction not found for update");
            }
            return transaction;
        } catch (SQLException e) {
            throw new RuntimeException("Unable to update transaction", e);
        }
    }

    @Override
    public void deleteById(long transactionId, long userId) {
        String sql = "DELETE FROM transactions WHERE id = ? AND user_id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, transactionId);
            statement.setLong(2, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Unable to delete transaction", e);
        }
    }

    @Override
    public Optional<Transaction> findById(long transactionId, long userId) {
        String sql = """
            SELECT t.id, t.user_id, t.category_id, c.name AS category_name, t.type, t.amount,
                   t.transaction_date, t.description, t.created_at, t.updated_at
            FROM transactions t
            JOIN categories c ON c.id = t.category_id
            WHERE t.id = ? AND t.user_id = ?
        """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, transactionId);
            statement.setLong(2, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to find transaction", e);
        }
    }

    @Override
    public List<Transaction> findByUser(long userId) {
        return findByFilter(userId, null, null, null, null);
    }

    @Override
    public List<Transaction> findByFilter(long userId, LocalDate from, LocalDate to, TransactionType type, Long categoryId) {
        StringBuilder sql = new StringBuilder("""
            SELECT t.id, t.user_id, t.category_id, c.name AS category_name, t.type, t.amount,
                   t.transaction_date, t.description, t.created_at, t.updated_at
            FROM transactions t
            JOIN categories c ON c.id = t.category_id
            WHERE t.user_id = ?
        """);

        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (from != null) {
            sql.append(" AND t.transaction_date >= ?");
            params.add(from.toString());
        }
        if (to != null) {
            sql.append(" AND t.transaction_date <= ?");
            params.add(to.toString());
        }
        if (type != null) {
            sql.append(" AND t.type = ?");
            params.add(type.name());
        }
        if (categoryId != null) {
            sql.append(" AND t.category_id = ?");
            params.add(categoryId);
        }
        sql.append(" ORDER BY t.transaction_date DESC, t.id DESC");

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                statement.setObject(i + 1, params.get(i));
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Transaction> transactions = new ArrayList<>();
                while (resultSet.next()) {
                    transactions.add(map(resultSet));
                }
                return transactions;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to filter transactions", e);
        }
    }

    @Override
    public double sumByTypeAndMonth(long userId, TransactionType type, String monthYear) {
        String sql = """
            SELECT COALESCE(SUM(amount), 0)
            FROM transactions
            WHERE user_id = ? AND type = ? AND strftime('%Y-%m', transaction_date) = ?
        """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setString(2, type.name());
            statement.setString(3, monthYear);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getDouble(1) : 0d;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to calculate sum by type and month", e);
        }
    }

    @Override
    public double sumExpensesByCategoryAndMonth(long userId, long categoryId, String monthYear) {
        String sql = """
            SELECT COALESCE(SUM(amount), 0)
            FROM transactions
            WHERE user_id = ? AND category_id = ?
              AND type = 'EXPENSE'
              AND strftime('%Y-%m', transaction_date) = ?
        """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, categoryId);
            statement.setString(3, monthYear);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getDouble(1) : 0d;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to calculate category expense for month", e);
        }
    }

    private Transaction map(ResultSet resultSet) throws SQLException {
        return new Transaction(
            resultSet.getLong("id"),
            resultSet.getLong("user_id"),
            resultSet.getLong("category_id"),
            resultSet.getString("category_name"),
            TransactionType.valueOf(resultSet.getString("type")),
            resultSet.getBigDecimal("amount"),
            SqlValues.parseDate(resultSet.getString("transaction_date")),
            resultSet.getString("description"),
            SqlValues.parseDateTime(resultSet.getString("created_at")),
            SqlValues.parseDateTime(resultSet.getString("updated_at"))
        );
    }
}
