
package com.library.dao;

import com.library.model.BookRequest;
import com.library.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class BookRequestDAO {

    // Student sends a book request
    public boolean createRequest(BookRequest request) {

        String sql = """
                INSERT INTO book_requests
                (book_id, member_id, status, request_date)
                VALUES (?, ?, 'PENDING', ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, request.getBookId());
            statement.setInt(2, request.getMemberId());
            statement.setString(3, request.getRequestDate());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get all requests (Admin)
    public ArrayList<BookRequest> getAllRequests() {

        ArrayList<BookRequest> requests = new ArrayList<>();

        String sql = "SELECT * FROM book_requests ORDER BY id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                BookRequest request = new BookRequest();

                request.setId(result.getInt("id"));
                request.setBookId(result.getInt("book_id"));
                request.setMemberId(result.getInt("member_id"));
                request.setStatus(result.getString("status"));
                request.setRequestDate(result.getString("request_date"));
                request.setProcessedDate(result.getString("processed_date"));

                requests.add(request);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return requests;
    }

    // Get requests of a specific student
    public ArrayList<BookRequest> getRequestsByMemberId(int memberId) {

        ArrayList<BookRequest> requests = new ArrayList<>();

        String sql = """
                SELECT * FROM book_requests
                WHERE member_id = ?
                ORDER BY id DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, memberId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    BookRequest request = new BookRequest();

                    request.setId(result.getInt("id"));
                    request.setBookId(result.getInt("book_id"));
                    request.setMemberId(result.getInt("member_id"));
                    request.setStatus(result.getString("status"));
                    request.setRequestDate(result.getString("request_date"));
                    request.setProcessedDate(result.getString("processed_date"));

                    requests.add(request);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return requests;
    }

    // Admin approves a request
    public boolean approveRequest(
            int requestId,
            String issueDate,
            String dueDate,
            String processedDate) {

        String findRequest = """
                SELECT book_id, member_id
                FROM book_requests
                WHERE id = ? AND status = 'PENDING'
                """;

        String updateBook = """
                UPDATE books
                SET quantity = quantity - 1
                WHERE id = ? AND quantity > 0
                """;

        String insertLoan = """
                INSERT INTO loans
                (book_id, member_id, issue_date, due_date)
                VALUES (?, ?, ?, ?)
                """;

        String updateRequest = """
                UPDATE book_requests
                SET status = 'APPROVED', processed_date = ?
                WHERE id = ? AND status = 'PENDING'
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                int bookId;
                int memberId;

                try (PreparedStatement statement =
                             connection.prepareStatement(findRequest)) {

                    statement.setInt(1, requestId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }

                        bookId = result.getInt("book_id");
                        memberId = result.getInt("member_id");
                    }
                }

                // Decrease book quantity
                try (PreparedStatement statement =
                             connection.prepareStatement(updateBook)) {

                    statement.setInt(1, bookId);

                    if (statement.executeUpdate() == 0) {
                        connection.rollback();
                        return false;
                    }
                }

                // Create student loan
                try (PreparedStatement statement =
                             connection.prepareStatement(insertLoan)) {

                    statement.setInt(1, bookId);
                    statement.setInt(2, memberId);
                    statement.setString(3, issueDate);
                    statement.setString(4, dueDate);

                    statement.executeUpdate();
                }

                // Update request status
                try (PreparedStatement statement =
                             connection.prepareStatement(updateRequest)) {

                    statement.setString(1, processedDate);
                    statement.setInt(2, requestId);

                    if (statement.executeUpdate() == 0) {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Admin rejects a request
    public boolean rejectRequest(int requestId, String processedDate) {

        String sql = """
                UPDATE book_requests
                SET status = 'REJECTED', processed_date = ?
                WHERE id = ? AND status = 'PENDING'
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, processedDate);
            statement.setInt(2, requestId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
