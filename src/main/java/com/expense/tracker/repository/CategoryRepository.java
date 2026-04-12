package com.expense.tracker.repository;

import com.expense.tracker.domain.Category;
import com.expense.tracker.domain.enums.TransactionType;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    Category save(Category category);

    Optional<Category> findById(long id);

    Optional<Category> findByUserAndNameAndType(long userId, String name, TransactionType type);

    List<Category> findByUserAndType(long userId, TransactionType type);

    List<Category> findAllByUser(long userId);
}
