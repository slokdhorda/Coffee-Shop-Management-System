package com.coffeeshop.service;

import com.coffeeshop.dao.UserDAO;
import com.coffeeshop.model.User;
import com.coffeeshop.util.SessionContext;

import java.util.Optional;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public boolean login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return false;
        }

        Optional<User> userOpt = userDAO.authenticate(username, password);
        if (userOpt.isPresent()) {
            SessionContext.getInstance().initializeSession(userOpt.get());
            return true;
        }
        return false;
    }

    public void logout() {
        SessionContext.getInstance().clearSession();
    }
}
