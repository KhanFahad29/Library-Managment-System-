
package com.library.controller;

import com.library.model.Loan;
import com.library.service.LoanService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
@CrossOrigin(
        originPatterns = {
                "http://localhost:5173",
                "https://*.vercel.app"
        },
        allowCredentials = "true"
)
public class LoanController {

    private final LoanService loanService = new LoanService();

    private boolean isAdmin(HttpSession session) {
        return session.getAttribute("userId") != null
                && "ADMIN".equals(session.getAttribute("userRole"));
    }

    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("userId") != null;
    }

    @GetMapping
    public ResponseEntity<?> getAllLoans(HttpSession session) {

        if (!isLoggedIn(session)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first!");
        }

        if (isAdmin(session)) {
            return ResponseEntity.ok(loanService.getAllLoans());
        }

        Integer memberId =
                (Integer) session.getAttribute("memberId");

        if (memberId == null || memberId <= 0) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Student member account not found!");
        }

        return ResponseEntity.ok(
                loanService.getLoansByMemberId(memberId)
        );
    }

    @PostMapping("/issue")
    public ResponseEntity<String> issueBook(
            @RequestBody Loan loan,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first!");
        }

        if (!isAdmin(session)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Only Admin can issue books!");
        }

        if (loanService.issueBook(loan)) {
            return ResponseEntity.ok("Book issued successfully!");
        }

        return ResponseEntity.badRequest()
                .body("Failed to issue book!");
    }

    @PutMapping("/return/{id}")
    public ResponseEntity<String> returnBook(
            @PathVariable int id,
            @RequestParam String returnDate,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first!");
        }

        if (!isAdmin(session)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Only Admin can return books!");
        }

        if (loanService.returnBook(id, returnDate)) {
            return ResponseEntity.ok("Book returned successfully!");
        }

        return ResponseEntity.badRequest()
                .body("Failed to return book!");
    }
}
