
package com.library.dao;

import com.library.model.User;
import com.library.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // Create a user
    public boolean createUser(User user) {

        String sql = """
                INSERT INTO users
                (name, email, password_hash, role, member_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setString(4, user.getRole());

            if (user.getMemberId() > 0) {
                pstmt.setInt(5, user.getMemberId());
            } else {
                pstmt.setNull(5, java.sql.Types.INTEGER);
            }

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("User creation error: " + e.getMessage());
            return false;
        }
    }

    // Find user by email
    public User getUserByEmail(String email) {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    User user = new User();

                    user.setId(rs.getInt("id"));
                    user.setName(rs.getString("name"));
                    user.setEmail(rs.getString("email"));
                    user.setPassword(rs.getString("password_hash"));
                    user.setRole(rs.getString("role"));
                    user.setMemberId(rs.getInt("member_id"));

                    return user;
                }
            }

        } catch (SQLException e) {
            System.out.println("User search error: " + e.getMessage());
        }

        return null;
    }

    // Register student with member record
    public boolean registerStudent(
            String name,
            String email,
            String passwordHash,
            String phone,
            String registrationDate) {

        String memberSQL = """
                INSERT INTO members
                (name, email, phone, registration_date)
                VALUES (?, ?, ?, ?)
                """;

        String userSQL = """
                INSERT INTO users
                (name, email, password_hash, role, member_id)
                VALUES (?, ?, ?, 'STUDENT', ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int memberId;

                try (PreparedStatement memberStatement =
                             conn.prepareStatement(memberSQL)) {

                    memberStatement.setString(1, name);
                    memberStatement.setString(2, email);
                    memberStatement.setString(3, phone);
                    memberStatement.setString(4, registrationDate);

                    memberStatement.executeUpdate();
                }

                try (PreparedStatement idStatement =
                             conn.prepareStatement(
                                     "SELECT last_insert_rowid()");
                     ResultSet rs = idStatement.executeQuery()) {

                    rs.next();
                    memberId = rs.getInt(1);
                }

                try (PreparedStatement userStatement =
                             conn.prepareStatement(userSQL)) {

                    userStatement.setString(1, name);
                    userStatement.setString(2, email);
                    userStatement.setString(3, passwordHash);
                    userStatement.setInt(4, memberId);

                    userStatement.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {

                conn.rollback();
                System.out.println("Student registration error: "
                        + e.getMessage());

                return false;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return false;
        }
    }
}
