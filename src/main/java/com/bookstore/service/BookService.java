package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Business logic layer for Book operations.
 */
@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /** Return all books. */
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    /**
     * Search books by keyword. If keyword is blank, returns all books.
     * Optionally filter by genre.
     */
    public List<Book> searchBooks(String keyword, String genre) {
        List<Book> books;

        if (keyword != null && !keyword.isBlank()) {
            books = bookRepository.search(keyword.trim());
        } else if (genre != null && !genre.isBlank() && !genre.equals("All")) {
            books = bookRepository.findByGenre(genre);
        } else {
            books = bookRepository.findAll();
        }
        return books;
    }

    /** Get a book by ID, throws if not found. */
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
    }

    /** Get all genres for filtering. */
    public List<String> getAllGenres() {
        return bookRepository.findAllGenres();
    }

    /** Save a new book. */
    public Book saveBook(Book book) {
        return bookRepository.save(book);
    }
}
