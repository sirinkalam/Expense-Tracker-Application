package com.expense.tracker.service;

import com.expense.tracker.domain.Budget;
import com.expense.tracker.domain.BudgetEvaluation;
import com.expense.tracker.domain.Category;
import com.expense.tracker.domain.UserProfile;
import com.expense.tracker.domain.enums.BudgetStatus;
import com.expense.tracker.domain.enums.TransactionType;
import com.expense.tracker.repository.BudgetRepository;
import com.expense.tracker.repository.CategoryRepository;
import com.expense.tracker.repository.TransactionRepository;
import com.expense.tracker.security.SessionManager;
import com.expense.tracker.service.impl.BudgetServiceImpl;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BudgetServiceImplTest {
    @Test
    void evaluatesBudgetStatuses() {
        YearMonth month = YearMonth.of(2026, 4);

        SessionManager sessionManager = new SessionManager();
        sessionManager.login(new UserProfile(1L, "tester", "hash", "salt", LocalDateTime.now()));

        Budget budget = new Budget(1L, 1L, 10L, "Food", month,
            new BigDecimal("100.00"), LocalDateTime.now(), LocalDateTime.now());

        FakeBudgetRepository budgetRepository = new FakeBudgetRepository(List.of(budget));
        FakeCategoryRepository categoryRepository = new FakeCategoryRepository();
        categoryRepository.category = new Category(10L, 1L, "Food", TransactionType.EXPENSE, LocalDateTime.now());

        FakeTransactionRepository transactionRepository = new FakeTransactionRepository();
        transactionRepository.spentAmount = 85d;

        BudgetService service = new BudgetServiceImpl(budgetRepository, categoryRepository, transactionRepository, sessionManager);
        List<BudgetEvaluation> evaluations = service.evaluateOverspend(month);

        assertEquals(1, evaluations.size());
        assertEquals(BudgetStatus.NEAR_LIMIT, evaluations.get(0).getStatus());

        transactionRepository.spentAmount = 120d;
        evaluations = service.evaluateOverspend(month);
        assertEquals(BudgetStatus.OVER_LIMIT, evaluations.get(0).getStatus());
    }

    @Test
    void rejectsIncomeCategoryForBudget() {
        YearMonth month = YearMonth.of(2026, 4);

        SessionManager sessionManager = new SessionManager();
        sessionManager.login(new UserProfile(1L, "tester", "hash", "salt", LocalDateTime.now()));

        FakeBudgetRepository budgetRepository = new FakeBudgetRepository(List.of());
        FakeCategoryRepository categoryRepository = new FakeCategoryRepository();
        categoryRepository.category = new Category(20L, 1L, "Salary", TransactionType.INCOME, LocalDateTime.now());

        BudgetService service = new BudgetServiceImpl(
            budgetRepository,
            categoryRepository,
            new FakeTransactionRepository(),
            sessionManager
        );

        assertThrows(IllegalArgumentException.class,
            () -> service.setBudget(20L, month, new BigDecimal("1000")));
    }

    private static class FakeBudgetRepository implements BudgetRepository {
        private List<Budget> budgets;

        private FakeBudgetRepository(List<Budget> budgets) {
            this.budgets = budgets;
        }

        @Override
        public Budget upsert(Budget budget) {
            this.budgets = List.of(budget);
            return budget;
        }

        @Override
        public Optional<Budget> findByUserCategoryAndMonth(long userId, long categoryId, YearMonth monthYear) {
            return budgets.stream()
                .filter(b -> b.getUserId() == userId && b.getCategoryId() == categoryId && b.getMonthYear().equals(monthYear))
                .findFirst();
        }

        @Override
        public List<Budget> findByUserAndMonth(long userId, YearMonth monthYear) {
            return budgets.stream()
                .filter(b -> b.getUserId() == userId && b.getMonthYear().equals(monthYear))
                .toList();
        }

        @Override
        public List<Budget> findByUser(long userId) {
            return budgets.stream().filter(b -> b.getUserId() == userId).toList();
        }
    }

    private static class FakeCategoryRepository implements CategoryRepository {
        private Category category;

        @Override
        public Category save(Category category) {
            this.category = category;
            return category;
        }

        @Override
        public Optional<Category> findById(long id) {
            if (category != null && category.getId() == id) {
                return Optional.of(category);
            }
            return Optional.empty();
        }

        @Override
        public Optional<Category> findByUserAndNameAndType(long userId, String name, TransactionType type) {
            return Optional.empty();
        }

        @Override
        public List<Category> findByUserAndType(long userId, TransactionType type) {
            return List.of();
        }

        @Override
        public List<Category> findAllByUser(long userId) {
            return List.of();
        }
    }

    private static class FakeTransactionRepository implements TransactionRepository {
        private double spentAmount;

        @Override
        public double sumExpensesByCategoryAndMonth(long userId, long categoryId, String monthYear) {
            return spentAmount;
        }

        @Override
        public com.expense.tracker.domain.Transaction save(com.expense.tracker.domain.Transaction transaction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public com.expense.tracker.domain.Transaction update(com.expense.tracker.domain.Transaction transaction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void deleteById(long transactionId, long userId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<com.expense.tracker.domain.Transaction> findById(long transactionId, long userId) {
            return Optional.empty();
        }

        @Override
        public List<com.expense.tracker.domain.Transaction> findByUser(long userId) {
            return List.of();
        }

        @Override
        public List<com.expense.tracker.domain.Transaction> findByFilter(long userId, LocalDate from, LocalDate to,
                                                                          TransactionType type, Long categoryId) {
            return List.of();
        }

        @Override
        public double sumByTypeAndMonth(long userId, TransactionType type, String monthYear) {
            return 0;
        }
    }
}
