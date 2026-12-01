
package com.library.controller;

import com.library.model.LoginRequest;
import com.library.model.LoginResponse;
import com.library.model.RegisterRequest;
import com.library.model.User;
import com.library.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(
        originPatterns = {
                "http://localhost:5173",
                "https://*.vercel.app"
        },
        allowCredentials = "true"
)
public class LoginController {

    private final UserService userService = new UserService();

    // Login API
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpSession session) {

        User user = userService.login(
                request.getEmail(),
                request.getPassword()
        );

        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password!");
        }

        session.setAttribute("userId", user.getId());
        session.setAttribute("userRole", user.getRole());
        session.setAttribute("memberId", user.getMemberId());
        session.setAttribute("userName", user.getName());
        session.setAttribute("userEmail", user.getEmail());

        LoginResponse response = new LoginResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getMemberId()
        );

        return ResponseEntity.ok(response);
    }

    // Student Registration API
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody RegisterRequest request) {

        boolean registered = userService.registerStudent(
                request.getName(),
                request.getEmail(),
                request.getPassword(),
                request.getPhone()
        );

        if (registered) {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body("Student registered successfully!");
        }

        return ResponseEntity
                .badRequest()
                .body("Registration failed! Check your details or email.");
    }

    // Check Current Login Session
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpSession session) {

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first!");
        }

        LoginResponse response = new LoginResponse(
                userId,
                (String) session.getAttribute("userName"),
                (String) session.getAttribute("userEmail"),
                (String) session.getAttribute("userRole"),
                (Integer) session.getAttribute("memberId")
        );

        return ResponseEntity.ok(response);
    }

    // Logout API
    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok("Logged out successfully!");
    }
}
