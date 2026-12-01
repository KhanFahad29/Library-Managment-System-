
package com.library.dao;

import com.library.model.Member;
import com.library.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class MemberDAO {

    // Add new member
    public boolean addMember(Member member) {

        String sql = "INSERT INTO members (name, email, phone, registration_date) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, member.getName());
            pstmt.setString(2, member.getEmail());
            pstmt.setString(3, member.getPhone());
            pstmt.setString(4, member.getRegistrationDate());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    // Get all members
    public ArrayList<Member> getAllMembers() {

        ArrayList<Member> members = new ArrayList<>();

        String sql = "SELECT * FROM members";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                Member member = new Member();

                member.setId(rs.getInt("id"));
                member.setName(rs.getString("name"));
                member.setEmail(rs.getString("email"));
                member.setPhone(rs.getString("phone"));
                member.setRegistrationDate(rs.getString("registration_date"));

                members.add(member);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return members;
    }

    // Search member
    public ArrayList<Member> searchMember(String keyword) {

        ArrayList<Member> members = new ArrayList<>();

        String sql = "SELECT * FROM members WHERE name LIKE ? OR email LIKE ? OR phone LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            pstmt.setString(1, search);
            pstmt.setString(2, search);
            pstmt.setString(3, search);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    Member member = new Member();

                    member.setId(rs.getInt("id"));
                    member.setName(rs.getString("name"));
                    member.setEmail(rs.getString("email"));
                    member.setPhone(rs.getString("phone"));
                    member.setRegistrationDate(rs.getString("registration_date"));

                    members.add(member);
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return members;
    }

    // Update member
    public boolean updateMember(Member member) {

        String sql = "UPDATE members SET name=?, email=?, phone=?, registration_date=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, member.getName());
            pstmt.setString(2, member.getEmail());
            pstmt.setString(3, member.getPhone());
            pstmt.setString(4, member.getRegistrationDate());
            pstmt.setInt(5, member.getId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    // Delete member
    public boolean deleteMember(int id) {

        String sql = "DELETE FROM members WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
}
