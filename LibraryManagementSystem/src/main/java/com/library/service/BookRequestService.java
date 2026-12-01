
package com.library.service;

import com.library.dao.BookRequestDAO;
import com.library.model.BookRequest;

import java.time.LocalDate;
import java.util.ArrayList;

public class BookRequestService {

    private final BookRequestDAO bookRequestDAO;

    public BookRequestService() {
        bookRequestDAO = new BookRequestDAO();
    }

    public boolean createRequest(int bookId, int memberId) {
        if (bookId <= 0 || memberId <= 0) {
            return false;
        }

        BookRequest request = new BookRequest();
        request.setBookId(bookId);
        request.setMemberId(memberId);
        request.setStatus("PENDING");
        request.setRequestDate(LocalDate.now().toString());

        return bookRequestDAO.createRequest(request);
    }

    public ArrayList<BookRequest> getAllRequests() {
        return bookRequestDAO.getAllRequests();
    }

    public ArrayList<BookRequest> getRequestsByMemberId(int memberId) {
        if (memberId <= 0) {
            return new ArrayList<>();
        }

        return bookRequestDAO.getRequestsByMemberId(memberId);
    }

    public boolean approveRequest(int requestId, String dueDate) {
        if (requestId <= 0 || dueDate == null || dueDate.trim().isEmpty()) {
            return false;
        }

        try {
            LocalDate selectedDueDate = LocalDate.parse(dueDate);
            LocalDate issueDate = LocalDate.now();

            if (!selectedDueDate.isAfter(issueDate)) {
                return false;
            }

            String processedDate = issueDate.toString();

            return bookRequestDAO.approveRequest(
                    requestId,
                    issueDate.toString(),
                    selectedDueDate.toString(),
                    processedDate
            );

        } catch (Exception e) {
            return false;
        }
    }

    public boolean rejectRequest(int requestId) {
        if (requestId <= 0) {
            return false;
        }

        String processedDate = LocalDate.now().toString();

        return bookRequestDAO.rejectRequest(requestId, processedDate);
    }
}
