package com.expense.tracker.config;

import com.expense.tracker.repository.BudgetRepository;
import com.expense.tracker.repository.CategoryRepository;
import com.expense.tracker.repository.TransactionRepository;
import com.expense.tracker.repository.UserRepository;
import com.expense.tracker.repository.jdbc.JdbcBudgetRepository;
import com.expense.tracker.repository.jdbc.JdbcCategoryRepository;
import com.expense.tracker.repository.jdbc.JdbcTransactionRepository;
import com.expense.tracker.repository.jdbc.JdbcUserRepository;
import com.expense.tracker.security.PasswordHasher;
import com.expense.tracker.security.SessionManager;
import com.expense.tracker.service.AuthService;
import com.expense.tracker.service.BudgetService;
import com.expense.tracker.service.ReportService;
import com.expense.tracker.service.TransactionService;
import com.expense.tracker.service.impl.AuthServiceImpl;
import com.expense.tracker.service.impl.BudgetServiceImpl;
import com.expense.tracker.service.impl.ReportServiceImpl;
import com.expense.tracker.service.impl.TransactionServiceImpl;

public class ApplicationContext {
    private final SessionManager sessionManager;
    private final AuthService authService;
    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final ReportService reportService;

    public ApplicationContext() {
        DatabaseManager.initialize();

        UserRepository userRepository = new JdbcUserRepository();
        CategoryRepository categoryRepository = new JdbcCategoryRepository();
        TransactionRepository transactionRepository = new JdbcTransactionRepository();
        BudgetRepository budgetRepository = new JdbcBudgetRepository();

        this.sessionManager = new SessionManager();
        PasswordHasher passwordHasher = new PasswordHasher();
        this.authService = new AuthServiceImpl(userRepository, categoryRepository, passwordHasher, sessionManager);
        this.transactionService = new TransactionServiceImpl(transactionRepository, categoryRepository, sessionManager);
        this.budgetService = new BudgetServiceImpl(budgetRepository, categoryRepository, transactionRepository, sessionManager);
        this.reportService = new ReportServiceImpl(transactionRepository, categoryRepository, budgetRepository, sessionManager);
    }

    public SessionManager sessionManager() {
        return sessionManager;
    }

    public AuthService authService() {
        return authService;
    }

    public TransactionService transactionService() {
        return transactionService;
    }

    public BudgetService budgetService() {
        return budgetService;
    }

    public ReportService reportService() {
        return reportService;
    }
}
