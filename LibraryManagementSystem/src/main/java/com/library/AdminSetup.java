
package com.library;

import com.library.dao.UserDAO;
import com.library.model.User;
import com.library.util.PasswordUtil;

public class AdminSetup {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();

        String email = "admin@library.com";

        if (userDAO.getUserByEmail(email) != null) {
            System.out.println("Admin account already exists!");
            return;
        }

        User admin = new User();

        admin.setName("Library Admin");
        admin.setEmail(email);
        admin.setPassword(
                PasswordUtil.hashPassword("Admin@12345")
        );
        admin.setRole("ADMIN");
        admin.setMemberId(0);

        boolean created = userDAO.createUser(admin);

        if (created) {
            System.out.println("Admin account created successfully!");
        } else {
            System.out.println("Admin account creation failed!");
        }
    }
}

