package com.expense.tracker.repository;

import com.expense.tracker.domain.UserProfile;

import java.util.Optional;

public interface UserRepository {
    UserProfile save(UserProfile user);

    Optional<UserProfile> findByUsername(String username);

    Optional<UserProfile> findById(long id);
}
