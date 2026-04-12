package com.expense.tracker.service;

import com.expense.tracker.domain.UserProfile;

public interface AuthService {
    UserProfile register(String username, String password);

    UserProfile login(String username, String password);

    void logout();

    boolean isAuthenticated();
}
