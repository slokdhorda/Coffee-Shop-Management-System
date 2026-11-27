package com.coffeeshop.util;

import com.coffeeshop.model.User;
import java.time.Instant;

public final class SessionContext {
    private static volatile SessionContext instance;
    private User currentUser;
    private Instant loginTime;

    private SessionContext() {}

    public static SessionContext getInstance() {
        if (instance == null) {
            synchronized (SessionContext.class) {
                if (instance == null) {
                    instance = new SessionContext();
                }
            }
        }
        return instance;
    }

    public synchronized void initializeSession(User user) {
        this.currentUser = user;
        this.loginTime = Instant.now();
    }

    public synchronized void clearSession() {
        this.currentUser = null;
        this.loginTime = null;
    }

    public synchronized boolean isAuthenticated() {
        return currentUser != null;
    }

    public synchronized boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public synchronized User getCurrentUser() {
        return currentUser;
    }

    public synchronized Instant getLoginTime() {
        return loginTime;
    }
}
