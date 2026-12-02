
package com.library.service;

import com.library.dao.LoanDAO;
import com.library.model.Loan;

import java.util.ArrayList;

public class LoanService {

    private final LoanDAO loanDAO;

    public LoanService() {
        loanDAO = new LoanDAO();
    }

    public boolean issueBook(Loan loan) {

        if (loan == null ||
                loan.getBookId() == null || loan.getBookId() <= 0 ||
                loan.getMemberId() == null || loan.getMemberId() <= 0) {
            return false;
        }

        if (loan.getIssueDate() == null ||
                loan.getIssueDate().trim().isEmpty()) {
            return false;
        }

        if (loan.getDueDate() == null ||
                loan.getDueDate().trim().isEmpty()) {
            return false;
        }

        return loanDAO.issueBook(loan);
    }

    public ArrayList<Loan> getAllLoans() {
        return loanDAO.getAllLoans();
    }

    public ArrayList<Loan> getLoansByMemberId(int memberId) {

        if (memberId <= 0) {
            return new ArrayList<>();
        }

        return loanDAO.getLoansByMemberId(memberId);
    }

    public boolean returnBook(int loanId, String returnDate) {

        if (loanId <= 0 ||
                returnDate == null ||
                returnDate.trim().isEmpty()) {
            return false;
        }

        return loanDAO.returnBook(loanId, returnDate);
    }
}
