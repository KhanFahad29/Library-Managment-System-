
package com.library.model;

public class BookRequest {

    private int id;
    private int bookId;
    private int memberId;
    private String status;
    private String requestDate;
    private String processedDate;

    public BookRequest() {
    }

    public BookRequest(
            int id,
            int bookId,
            int memberId,
            String status,
            String requestDate,
            String processedDate) {

        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.status = status;
        this.requestDate = requestDate;
        this.processedDate = processedDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(String requestDate) {
        this.requestDate = requestDate;
    }

    public String getProcessedDate() {
        return processedDate;
    }

    public void setProcessedDate(String processedDate) {
        this.processedDate = processedDate;
    }
}

