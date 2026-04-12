package com.expense.tracker.security;

import com.expense.tracker.domain.UserProfile;

public class SessionManager {
    private UserProfile currentUser;

    public void login(UserProfile user) {
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }

    public UserProfile currentUser() {
        return currentUser;
    }

    public long requireUserId() {
        if (currentUser == null) {
            throw new IllegalStateException("User is not authenticated");
        }
        return currentUser.getId();
    }
}
