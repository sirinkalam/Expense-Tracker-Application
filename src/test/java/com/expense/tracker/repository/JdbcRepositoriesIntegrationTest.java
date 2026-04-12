package com.expense.tracker.repository;

import com.expense.tracker.config.DatabaseManager;
import com.expense.tracker.domain.Budget;
import com.expense.tracker.domain.Category;
import com.expense.tracker.domain.Transaction;
import com.expense.tracker.domain.UserProfile;
import com.expense.tracker.domain.enums.TransactionType;
import com.expense.tracker.repository.jdbc.JdbcBudgetRepository;
import com.expense.tracker.repository.jdbc.JdbcCategoryRepository;
import com.expense.tracker.repository.jdbc.JdbcTransactionRepository;
import com.expense.tracker.repository.jdbc.JdbcUserRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcRepositoriesIntegrationTest {
    private Path tempDb;

    private UserRepository userRepository;
    private CategoryRepository categoryRepository;
    private TransactionRepository transactionRepository;
    private BudgetRepository budgetRepository;

    @BeforeEach
    void setUp() throws Exception {
        tempDb = Files.createTempFile("expense-tracker-test", ".db");
        DatabaseManager.setDatabaseUrl("jdbc:sqlite:" + tempDb);
        DatabaseManager.initialize();

        userRepository = new JdbcUserRepository();
        categoryRepository = new JdbcCategoryRepository();
        transactionRepository = new JdbcTransactionRepository();
        budgetRepository = new JdbcBudgetRepository();
    }

    @AfterEach
    void tearDown() throws Exception {
        DatabaseManager.resetDefaultDatabaseUrl();
        Files.deleteIfExists(tempDb);
    }

    @Test
    void supportsCrudAndFiltering() {
        UserProfile user = userRepository.save(new UserProfile(0, "tester", "hash", "salt", LocalDateTime.now()));

        Category food = categoryRepository.save(new Category(0, user.getId(), "Food", TransactionType.EXPENSE, LocalDateTime.now()));
        Category salary = categoryRepository.save(new Category(0, user.getId(), "Salary", TransactionType.INCOME, LocalDateTime.now()));

        Transaction t1 = new Transaction();
        t1.setUserId(user.getId());
        t1.setCategoryId(food.getId());
        t1.setType(TransactionType.EXPENSE);
        t1.setAmount(new BigDecimal("250.00"));
        t1.setTransactionDate(LocalDate.of(2026, 4, 5));
        t1.setDescription("Lunch");
        t1.setCreatedAt(LocalDateTime.now());
        transactionRepository.save(t1);

        Transaction t2 = new Transaction();
        t2.setUserId(user.getId());
        t2.setCategoryId(salary.getId());
        t2.setType(TransactionType.INCOME);
        t2.setAmount(new BigDecimal("5000.00"));
        t2.setTransactionDate(LocalDate.of(2026, 4, 2));
        t2.setDescription("April salary");
        t2.setCreatedAt(LocalDateTime.now());
        transactionRepository.save(t2);

        List<Transaction> all = transactionRepository.findByUser(user.getId());
        assertEquals(2, all.size());

        List<Transaction> expenses = transactionRepository.findByFilter(
            user.getId(), LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30), TransactionType.EXPENSE, null
        );
        assertEquals(1, expenses.size());
        assertEquals("Food", expenses.get(0).getCategoryName());

        Budget budget = new Budget();
        budget.setUserId(user.getId());
        budget.setCategoryId(food.getId());
        budget.setMonthYear(YearMonth.of(2026, 4));
        budget.setLimitAmount(new BigDecimal("1000.00"));

        Budget savedBudget = budgetRepository.upsert(budget);
        assertNotNull(savedBudget);
        assertEquals(0, new BigDecimal("1000.00").compareTo(savedBudget.getLimitAmount()));

        budget.setLimitAmount(new BigDecimal("1200.00"));
        Budget updatedBudget = budgetRepository.upsert(budget);
        assertEquals(0, new BigDecimal("1200.00").compareTo(updatedBudget.getLimitAmount()));

        double expenseSum = transactionRepository.sumByTypeAndMonth(user.getId(), TransactionType.EXPENSE, "2026-04");
        assertEquals(250.0, expenseSum, 0.001);
    }

    @Test
    void enforcesUniqueAndCheckConstraints() {
        UserProfile user = userRepository.save(new UserProfile(0, "sameuser", "hash", "salt", LocalDateTime.now()));

        assertThrows(RuntimeException.class,
            () -> userRepository.save(new UserProfile(0, "sameuser", "hash2", "salt2", LocalDateTime.now())));

        Category food = categoryRepository.save(new Category(0, user.getId(), "Food", TransactionType.EXPENSE, LocalDateTime.now()));

        Transaction invalidAmount = new Transaction();
        invalidAmount.setUserId(user.getId());
        invalidAmount.setCategoryId(food.getId());
        invalidAmount.setType(TransactionType.EXPENSE);
        invalidAmount.setAmount(new BigDecimal("-2"));
        invalidAmount.setTransactionDate(LocalDate.now());
        invalidAmount.setDescription("invalid");
        invalidAmount.setCreatedAt(LocalDateTime.now());

        assertThrows(RuntimeException.class, () -> transactionRepository.save(invalidAmount));

        Transaction invalidCategory = new Transaction();
        invalidCategory.setUserId(user.getId());
        invalidCategory.setCategoryId(99999L);
        invalidCategory.setType(TransactionType.EXPENSE);
        invalidCategory.setAmount(new BigDecimal("10"));
        invalidCategory.setTransactionDate(LocalDate.now());
        invalidCategory.setDescription("invalid fk");
        invalidCategory.setCreatedAt(LocalDateTime.now());

        assertThrows(RuntimeException.class, () -> transactionRepository.save(invalidCategory));
    }

    @Test
    void categoryLookupByTypeWorks() {
        UserProfile user = userRepository.save(new UserProfile(0, "lookup", "hash", "salt", LocalDateTime.now()));
        categoryRepository.save(new Category(0, user.getId(), "Food", TransactionType.EXPENSE, LocalDateTime.now()));
        categoryRepository.save(new Category(0, user.getId(), "Salary", TransactionType.INCOME, LocalDateTime.now()));

        List<Category> expenseCategories = categoryRepository.findByUserAndType(user.getId(), TransactionType.EXPENSE);
        List<Category> incomeCategories = categoryRepository.findByUserAndType(user.getId(), TransactionType.INCOME);

        assertEquals(1, expenseCategories.size());
        assertEquals("Food", expenseCategories.get(0).getName());
        assertEquals(1, incomeCategories.size());
        assertEquals("Salary", incomeCategories.get(0).getName());

        assertFalse(expenseCategories.isEmpty());
        assertTrue(incomeCategories.stream().allMatch(category -> category.getType() == TransactionType.INCOME));
    }
}
