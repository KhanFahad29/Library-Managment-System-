
package com.library.dao;

import com.library.model.Loan;
import com.library.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class LoanDAO {

    // Issue a book
    public boolean issueBook(Loan loan) {

        String checkAndUpdateBook =
                "UPDATE books SET quantity = quantity - 1 WHERE id = ? AND quantity > 0";

        String insertLoan =
                "INSERT INTO loans (book_id, member_id, issue_date, due_date, return_date) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement bookStatement =
                         conn.prepareStatement(checkAndUpdateBook);
                 PreparedStatement loanStatement =
                         conn.prepareStatement(insertLoan)) {

                bookStatement.setInt(1, loan.getBookId());

                int updatedBooks = bookStatement.executeUpdate();

                if (updatedBooks == 0) {
                    conn.rollback();
                    return false;
                }

                loanStatement.setInt(1, loan.getBookId());
                loanStatement.setInt(2, loan.getMemberId());
                loanStatement.setString(3, loan.getIssueDate());
                loanStatement.setString(4, loan.getDueDate());
                loanStatement.setString(5, loan.getReturnDate());

                loanStatement.executeUpdate();

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                System.out.println(e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    // Get all loans (Admin)
    public ArrayList<Loan> getAllLoans() {

        ArrayList<Loan> loans = new ArrayList<>();

        String sql = "SELECT * FROM loans";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                Loan loan = new Loan();

                loan.setId(rs.getInt("id"));
                loan.setBookId(rs.getInt("book_id"));
                loan.setMemberId(rs.getInt("member_id"));
                loan.setIssueDate(rs.getString("issue_date"));
                loan.setDueDate(rs.getString("due_date"));
                loan.setReturnDate(rs.getString("return_date"));

                loans.add(loan);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return loans;
    }

    // Get loans of a specific student
    public ArrayList<Loan> getLoansByMemberId(int memberId) {

        ArrayList<Loan> loans = new ArrayList<>();

        String sql = "SELECT * FROM loans WHERE member_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, memberId);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    Loan loan = new Loan();

                    loan.setId(rs.getInt("id"));
                    loan.setBookId(rs.getInt("book_id"));
                    loan.setMemberId(rs.getInt("member_id"));
                    loan.setIssueDate(rs.getString("issue_date"));
                    loan.setDueDate(rs.getString("due_date"));
                    loan.setReturnDate(rs.getString("return_date"));

                    loans.add(loan);
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return loans;
    }

    // Return a book
    public boolean returnBook(int loanId, String returnDate) {

        String findLoan =
                "SELECT book_id, return_date FROM loans WHERE id = ?";

        String updateLoan =
                "UPDATE loans SET return_date = ? WHERE id = ? AND return_date IS NULL";

        String updateBook =
                "UPDATE books SET quantity = quantity + 1 WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement findStatement =
                         conn.prepareStatement(findLoan)) {

                findStatement.setInt(1, loanId);

                int bookId;

                try (ResultSet rs = findStatement.executeQuery()) {

                    if (!rs.next() || rs.getString("return_date") != null) {
                        conn.rollback();
                        return false;
                    }

                    bookId = rs.getInt("book_id");
                }

                try (PreparedStatement loanStatement =
                             conn.prepareStatement(updateLoan);
                     PreparedStatement bookStatement =
                             conn.prepareStatement(updateBook)) {

                    loanStatement.setString(1, returnDate);
                    loanStatement.setInt(2, loanId);

                    if (loanStatement.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }

                    bookStatement.setInt(1, bookId);
                    bookStatement.executeUpdate();

                    conn.commit();
                    return true;
                }

            } catch (SQLException e) {
                conn.rollback();
                System.out.println(e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
}
