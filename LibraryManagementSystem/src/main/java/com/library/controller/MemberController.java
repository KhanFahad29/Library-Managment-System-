
package com.library.controller;

import com.library.model.Member;
import com.library.service.MemberService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@CrossOrigin(
        originPatterns = {
                "http://localhost:5173",
                "https://*.vercel.app"
        },
        allowCredentials = "true"
)
public class MemberController {

    private final MemberService memberService = new MemberService();

    // Check Admin Login
    private boolean isAdmin(HttpSession session) {
        return session.getAttribute("userId") != null
                && "ADMIN".equals(session.getAttribute("userRole"));
    }

    // Get All Members (Admin Only)
    @GetMapping
    public ResponseEntity<?> getAllMembers(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity
                    .status(session.getAttribute("userId") == null
                            ? HttpStatus.UNAUTHORIZED
                            : HttpStatus.FORBIDDEN)
                    .body("Only Admin can access members!");
        }

        return ResponseEntity.ok(memberService.getAllMembers());
    }

    // Add Member (Admin Only)
    @PostMapping
    public ResponseEntity<String> addMember(
            @RequestBody Member member,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity
                    .status(session.getAttribute("userId") == null
                            ? HttpStatus.UNAUTHORIZED
                            : HttpStatus.FORBIDDEN)
                    .body("Only Admin can add members!");
        }

        if (memberService.addMember(member)) {
            return ResponseEntity.ok("Member added successfully!");
        }

        return ResponseEntity
                .badRequest()
                .body("Failed to add member!");
    }

    // Search Members (Admin Only)
    @GetMapping("/search")
    public ResponseEntity<?> searchMember(
            @RequestParam String keyword,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity
                    .status(session.getAttribute("userId") == null
                            ? HttpStatus.UNAUTHORIZED
                            : HttpStatus.FORBIDDEN)
                    .body("Only Admin can search members!");
        }

        return ResponseEntity.ok(memberService.searchMember(keyword));
    }

    // Update Member (Admin Only)
    @PutMapping("/{id}")
    public ResponseEntity<String> updateMember(
            @PathVariable int id,
            @RequestBody Member member,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity
                    .status(session.getAttribute("userId") == null
                            ? HttpStatus.UNAUTHORIZED
                            : HttpStatus.FORBIDDEN)
                    .body("Only Admin can update members!");
        }

        member.setId(id);

        if (memberService.updateMember(member)) {
            return ResponseEntity.ok("Member updated successfully!");
        }

        return ResponseEntity
                .badRequest()
                .body("Failed to update member!");
    }

    // Delete Member (Admin Only)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMember(
            @PathVariable int id,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity
                    .status(session.getAttribute("userId") == null
                            ? HttpStatus.UNAUTHORIZED
                            : HttpStatus.FORBIDDEN)
                    .body("Only Admin can delete members!");
        }

        if (memberService.deleteMember(id)) {
            return ResponseEntity.ok("Member deleted successfully!");
        }

        return ResponseEntity
                .badRequest()
                .body("Failed to delete member!");
    }
}
