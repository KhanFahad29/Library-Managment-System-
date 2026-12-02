
package com.library.dao;

import com.library.model.BookRequest;
import com.library.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;

public class BookRequestDAO {

    public boolean createRequest(BookRequest request) {

        String sql = """
            INSERT INTO book_requests
            (book_id, member_id, book_title, member_name,
             status, request_date)
            SELECT b.id, m.id, b.title, m.name, ?, ?
            FROM books b, members m
            WHERE b.id=? AND m.id=?
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, request.getStatus());
            ps.setString(2, request.getRequestDate());
            ps.setInt(3, request.getBookId());
            ps.setInt(4, request.getMemberId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<BookRequest> getAllRequests() {

        ArrayList<BookRequest> requests = new ArrayList<>();

        String sql = "SELECT * FROM book_requests ORDER BY id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                requests.add(mapRequest(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return requests;
    }

    public ArrayList<BookRequest> getRequestsByMemberId(int memberId) {

        ArrayList<BookRequest> requests = new ArrayList<>();

        String sql = """
            SELECT * FROM book_requests
            WHERE member_id=? ORDER BY id DESC
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapRequest(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return requests;
    }

    private BookRequest mapRequest(ResultSet rs) throws SQLException {

        BookRequest request = new BookRequest();

        request.setId(rs.getInt("id"));

        int bookId = rs.getInt("book_id");
        request.setBookId(rs.wasNull() ? null : bookId);

        int memberId = rs.getInt("member_id");
        request.setMemberId(rs.wasNull() ? null : memberId);

        request.setBookTitle(rs.getString("book_title"));
        request.setMemberName(rs.getString("member_name"));
        request.setStatus(rs.getString("status"));
        request.setRequestDate(rs.getString("request_date"));
        request.setProcessedDate(rs.getString("processed_date"));

        return request;
    }

    public boolean approveRequest(
            int requestId,
            String issueDate,
            String dueDate,
            String processedDate) {

        String findSql = """
            SELECT book_id, member_id, book_title, member_name
            FROM book_requests
            WHERE id=? AND status='PENDING'
        """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                Integer bookId;
                Integer memberId;
                String bookTitle;
                String memberName;

                try (PreparedStatement ps = con.prepareStatement(findSql)) {

                    ps.setInt(1, requestId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        int b = rs.getInt("book_id");
                        bookId = rs.wasNull() ? null : b;

                        int m = rs.getInt("member_id");
                        memberId = rs.wasNull() ? null : m;

                        bookTitle = rs.getString("book_title");
                        memberName = rs.getString("member_name");
                    }
                }

                if (bookId == null || memberId == null) {
                    con.rollback();
                    return false;
                }

                String updateBookSql = """
                    UPDATE books
                    SET quantity = quantity - 1
                    WHERE id=? AND quantity>0
                """;

                try (PreparedStatement ps =
                             con.prepareStatement(updateBookSql)) {

                    ps.setInt(1, bookId);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                String insertLoanSql = """
                    INSERT INTO loans
                    (book_id, member_id, book_title, member_name,
                     issue_date, due_date, return_date)
                    VALUES (?, ?, ?, ?, ?, ?, NULL)
                """;

                try (PreparedStatement ps =
                             con.prepareStatement(insertLoanSql)) {

                    ps.setInt(1, bookId);
                    ps.setInt(2, memberId);
                    ps.setString(3, bookTitle);
                    ps.setString(4, memberName);
                    ps.setString(5, issueDate);
                    ps.setString(6, dueDate);

                    ps.executeUpdate();
                }

                String updateRequestSql = """
                    UPDATE book_requests
                    SET status='APPROVED', processed_date=?
                    WHERE id=? AND status='PENDING'
                """;

                try (PreparedStatement ps =
                             con.prepareStatement(updateRequestSql)) {

                    ps.setString(1, processedDate);
                    ps.setInt(2, requestId);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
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

    public boolean rejectRequest(int requestId, String processedDate) {

        String sql = """
            UPDATE book_requests
            SET status='REJECTED', processed_date=?
            WHERE id=? AND status='PENDING'
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, processedDate);
            ps.setInt(2, requestId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
