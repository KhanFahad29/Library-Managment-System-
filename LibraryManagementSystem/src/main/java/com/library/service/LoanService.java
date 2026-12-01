
package com.library.service;

import com.library.dao.LoanDAO;
import com.library.model.Loan;

import java.util.ArrayList;

public class LoanService {

    private LoanDAO loanDAO;

    public LoanService() {
        loanDAO = new LoanDAO();
    }

    // Issue a book
    public boolean issueBook(Loan loan) {

        if (loan.getBookId() <= 0) {
            System.out.println("Invalid book ID!");
            return false;
        }

        if (loan.getMemberId() <= 0) {
            System.out.println("Invalid member ID!");
            return false;
        }

        if (loan.getIssueDate() == null || loan.getIssueDate().trim().isEmpty()) {
            System.out.println("Issue date is required!");
            return false;
        }

        if (loan.getDueDate() == null || loan.getDueDate().trim().isEmpty()) {
            System.out.println("Due date is required!");
            return false;
        }

        return loanDAO.issueBook(loan);
    }

    // Get all loans (Admin)
    public ArrayList<Loan> getAllLoans() {
        return loanDAO.getAllLoans();
    }

    // Get loans of a specific student
    public ArrayList<Loan> getLoansByMemberId(int memberId) {

        if (memberId <= 0) {
            return new ArrayList<>();
        }

        return loanDAO.getLoansByMemberId(memberId);
    }

    // Return a book
    public boolean returnBook(int loanId, String returnDate) {

        if (loanId <= 0) {
            System.out.println("Invalid loan ID!");
            return false;
        }

        if (returnDate == null || returnDate.trim().isEmpty()) {
            System.out.println("Return date is required!");
            return false;
        }

        return loanDAO.returnBook(loanId, returnDate);
    }
}
