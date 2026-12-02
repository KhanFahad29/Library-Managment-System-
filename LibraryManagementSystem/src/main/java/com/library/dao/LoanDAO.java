
package com.library.dao;

import com.library.model.Loan;
import com.library.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;

public class LoanDAO {

    public boolean issueBook(Loan loan) {

        String bookSql =
                "SELECT title, quantity FROM books WHERE id=?";

        String memberSql =
                "SELECT name FROM members WHERE id=?";

        String updateSql = """
                UPDATE books SET quantity=quantity-1
                WHERE id=? AND quantity>0
                """;

        String insertSql = """
                INSERT INTO loans
                (book_id, member_id, book_title, member_name,
                 issue_date, due_date, return_date)
                VALUES (?, ?, ?, ?, ?, ?, NULL)
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                String bookTitle;
                String memberName;

                try (PreparedStatement ps = con.prepareStatement(bookSql)) {
                    ps.setInt(1, loan.getBookId());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || rs.getInt("quantity") <= 0) {
                            con.rollback();
                            return false;
                        }

                        bookTitle = rs.getString("title");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(memberSql)) {
                    ps.setInt(1, loan.getMemberId());

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        memberName = rs.getString("name");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setInt(1, loan.getBookId());

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                    ps.setInt(1, loan.getBookId());
                    ps.setInt(2, loan.getMemberId());
                    ps.setString(3, bookTitle);
                    ps.setString(4, memberName);
                    ps.setString(5, loan.getIssueDate());
                    ps.setString(6, loan.getDueDate());

                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Loan> getAllLoans() {

        ArrayList<Loan> loans = new ArrayList<>();

        String sql = "SELECT * FROM loans ORDER BY id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                loans.add(mapLoan(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return loans;
    }

    public ArrayList<Loan> getLoansByMemberId(int memberId) {

        ArrayList<Loan> loans = new ArrayList<>();

        String sql = """
                SELECT * FROM loans
                WHERE member_id=? ORDER BY id DESC
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapLoan(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return loans;
    }

    private Loan mapLoan(ResultSet rs) throws SQLException {

        Loan loan = new Loan();

        loan.setId(rs.getInt("id"));

        int bookId = rs.getInt("book_id");
        loan.setBookId(rs.wasNull() ? null : bookId);

        int memberId = rs.getInt("member_id");
        loan.setMemberId(rs.wasNull() ? null : memberId);

        loan.setBookTitle(rs.getString("book_title"));
        loan.setMemberName(rs.getString("member_name"));
        loan.setIssueDate(rs.getString("issue_date"));
        loan.setDueDate(rs.getString("due_date"));
        loan.setReturnDate(rs.getString("return_date"));

        return loan;
    }

    public boolean returnBook(int loanId, String returnDate) {

        String findSql = """
                SELECT book_id, return_date
                FROM loans WHERE id=?
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                Integer bookId = null;

                try (PreparedStatement ps = con.prepareStatement(findSql)) {

                    ps.setInt(1, loanId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next() || rs.getString("return_date") != null) {
                            con.rollback();
                            return false;
                        }

                        int id = rs.getInt("book_id");

                        if (!rs.wasNull()) {
                            bookId = id;
                        }
                    }
                }

                String updateLoanSql =
                        "UPDATE loans SET return_date=? WHERE id=? AND return_date IS NULL";

                try (PreparedStatement ps = con.prepareStatement(updateLoanSql)) {

                    ps.setString(1, returnDate);
                    ps.setInt(2, loanId);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                // Deleted book ki quantity update nahi hogi.
                if (bookId != null) {

                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE books SET quantity=quantity+1 WHERE id=?")) {

                        ps.setInt(1, bookId);
                        ps.executeUpdate();
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
