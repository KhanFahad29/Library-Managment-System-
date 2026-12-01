
package com.library.controller;

import com.library.model.Book;
import com.library.service.BookService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(
        originPatterns = {
                "http://localhost:5173",
                "https://*.vercel.app"
        },
        allowCredentials = "true"
)
public class BookController {

    private final BookService bookService = new BookService();

    // Check if user is logged in
    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("userId") != null;
    }

    // Check if logged-in user is Admin
    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("userRole"));
    }

    // Get All Books (Admin + Student)
    @GetMapping
    public ResponseEntity<?> getAllBooks(HttpSession session) {

        if (!isLoggedIn(session)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first!");
        }

        return ResponseEntity.ok(bookService.getAllBooks());
    }

    // Add Book (Admin Only)
    @PostMapping
    public ResponseEntity<String> addBook(
            @RequestBody Book book,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first!");
        }

        if (!isAdmin(session)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Only Admin can add books!");
        }

        if (bookService.addBook(book)) {
            return ResponseEntity.ok("Book added successfully!");
        }

        return ResponseEntity
                .badRequest()
                .body("Failed to add book!");
    }

    // Search Books (Admin + Student)
    @GetMapping("/search")
    public ResponseEntity<?> searchBook(
            @RequestParam String keyword,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first!");
        }

        return ResponseEntity.ok(bookService.searchBook(keyword));
    }

    // Update Book (Admin Only)
    @PutMapping("/{id}")
    public ResponseEntity<String> updateBook(
            @PathVariable int id,
            @RequestBody Book book,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first!");
        }

        if (!isAdmin(session)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Only Admin can update books!");
        }

        book.setId(id);

        if (bookService.updateBook(book)) {
            return ResponseEntity.ok("Book updated successfully!");
        }

        return ResponseEntity
                .badRequest()
                .body("Failed to update book!");
    }

    // Delete Book (Admin Only)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBook(
            @PathVariable int id,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Please login first!");
        }

        if (!isAdmin(session)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Only Admin can delete books!");
        }

        if (bookService.deleteBook(id)) {
            return ResponseEntity.ok("Book deleted successfully!");
        }

        return ResponseEntity
                .badRequest()
                .body("Failed to delete book!");
    }
}
