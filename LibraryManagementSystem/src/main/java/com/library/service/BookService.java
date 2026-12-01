
package com.library.service;

import com.library.dao.BookDAO;
import com.library.model.Book;

import java.util.ArrayList;

public class BookService {

    private BookDAO bookDAO;

    public BookService() {
        bookDAO = new BookDAO();
    }

    public boolean addBook(Book book) {

        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            System.out.println("Book title is required!");
            return false;
        }

        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            System.out.println("Author name is required!");
            return false;
        }

        if (book.getQuantity() < 0) {
            System.out.println("Quantity cannot be negative!");
            return false;
        }

        return bookDAO.addBook(book);
    }

    public ArrayList<Book> getAllBooks() {
        return bookDAO.getAllBooks();
    }

    public ArrayList<Book> searchBook(String keyword) {
        return bookDAO.searchBook(keyword);
    }

    public boolean updateBook(Book book) {
        return bookDAO.updateBook(book);
    }

    public boolean deleteBook(int id) {
        return bookDAO.deleteBook(id);
    }
}

