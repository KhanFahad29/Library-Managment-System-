
package com.library.controller;

import com.library.model.BookRequest;
import com.library.service.BookRequestService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
@CrossOrigin(
        originPatterns = {
                "http://localhost:5173",
                "https://*.vercel.app"
        },
        allowCredentials = "true"
)
public class BookRequestController {

    private final BookRequestService requestService;

    public BookRequestController() {
        requestService = new BookRequestService();
    }

    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("userId") != null;
    }

    private boolean isAdmin(HttpSession session) {
        return isLoggedIn(session)
                && "ADMIN".equals(session.getAttribute("userRole"));
    }

    @PostMapping
    public ResponseEntity<?> createRequest(
            @RequestBody BookRequest request,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first.");
        }

        if (!"STUDENT".equals(session.getAttribute("userRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only students can request books.");
        }

        Integer memberId = (Integer) session.getAttribute("memberId");

        if (memberId == null) {
            return ResponseEntity.badRequest().body("Member account not found.");
        }

        boolean created = requestService.createRequest(
                request.getBookId(),
                memberId
        );

        if (created) {
            return ResponseEntity.ok("Book request submitted successfully.");
        }

        return ResponseEntity.badRequest().body("Unable to submit book request.");
    }

    @GetMapping
    public ResponseEntity<?> getAllRequests(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Admin access required.");
        }

        ArrayList<BookRequest> requests = requestService.getAllRequests();

        return ResponseEntity.ok(requests);
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyRequests(HttpSession session) {

        if (!isLoggedIn(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first.");
        }

        if (!"STUDENT".equals(session.getAttribute("userRole"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Student access required.");
        }

        Integer memberId = (Integer) session.getAttribute("memberId");

        if (memberId == null) {
            return ResponseEntity.ok(new ArrayList<>());
        }

        return ResponseEntity.ok(
                requestService.getRequestsByMemberId(memberId)
        );
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveRequest(
            @PathVariable int id,
            @RequestBody Map<String, String> body,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Admin access required.");
        }

        String dueDate = body.get("dueDate");

        if (dueDate == null || dueDate.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Please select a due date.");
        }

        boolean approved = requestService.approveRequest(id, dueDate);

        if (approved) {
            return ResponseEntity.ok("Book request approved successfully.");
        }

        return ResponseEntity.badRequest()
                .body("Unable to approve request. Check the due date and book availability.");
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectRequest(
            @PathVariable int id,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Admin access required.");
        }

        boolean rejected = requestService.rejectRequest(id);

        if (rejected) {
            return ResponseEntity.ok("Book request rejected successfully.");
        }

        return ResponseEntity.badRequest()
                .body("Unable to reject request.");
    }
}
