
package com.library.service;

import com.library.dao.UserDAO;
import com.library.model.User;
import com.library.util.PasswordUtil;

import java.time.LocalDate;

public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        userDAO = new UserDAO();
    }

    // User Login
    public User login(String email, String password) {

        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        if (password == null || password.trim().isEmpty()) {
            return null;
        }

        User user = userDAO.getUserByEmail(email.trim());

        if (user == null) {
            return null;
        }

        if (PasswordUtil.verifyPassword(
                password,
                user.getPassword())) {

            return user;
        }

        return null;
    }

    // Student Registration
    public boolean registerStudent(
            String name,
            String email,
            String password,
            String phone) {

        if (name == null || name.trim().isEmpty()) {
            return false;
        }

        if (email == null || !email.contains("@")) {
            return false;
        }

        if (password == null || password.length() < 8) {
            return false;
        }

        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }

        if (userDAO.getUserByEmail(email.trim()) != null) {
            return false;
        }

        String passwordHash =
                PasswordUtil.hashPassword(password);

        String registrationDate =
                LocalDate.now().toString();

        return userDAO.registerStudent(
                name.trim(),
                email.trim(),
                passwordHash,
                phone.trim(),
                registrationDate
        );
    }
}
