package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.model.Review;
import com.bookstore.repository.ReviewRepository;
import com.bookstore.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST API Controller for Book resources.
 *
 * Endpoints:
 *   GET  /books            → list / search books
 *   GET  /books/:id        → book details
 *   GET  /books/:id/reviews → reviews for a book
 *   POST /books/:id/reviews → add a review
 */
@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final ReviewRepository reviewRepository;

    public BookController(BookService bookService, ReviewRepository reviewRepository) {
        this.bookService      = bookService;
        this.reviewRepository = reviewRepository;
    }

    // ── GET /books ─────────────────────────────────────────────────────────────

    /**
     * Fetch all books, optionally filtered by search keyword or genre.
     *
     * @param q     search keyword (title / author)
     * @param genre filter by genre
     */
    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String genre) {

        List<Book> books = bookService.searchBooks(q, genre);
        return ResponseEntity.ok(books);
    }

    // ── GET /books/:id ─────────────────────────────────────────────────────────

    /**
     * Fetch detailed info for a single book.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getBookById(@PathVariable Long id) {
        try {
            Book book = bookService.getBookById(id);
            double avgRating = reviewRepository.getAverageRating(id);

            Map<String, Object> response = new HashMap<>();
            response.put("book", book);
            response.put("avgRating", Math.round(avgRating * 10.0) / 10.0);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ── GET /books/:id/reviews ─────────────────────────────────────────────────

    @GetMapping("/{id}/reviews")
    public ResponseEntity<List<Review>> getReviews(@PathVariable Long id) {
        return ResponseEntity.ok(reviewRepository.findByBookId(id));
    }

    // ── POST /books/:id/reviews ────────────────────────────────────────────────

    @PostMapping("/{id}/reviews")
    public ResponseEntity<?> addReview(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {

        String username = (String) body.getOrDefault("username", "Anonymous");
        int    rating   = Integer.parseInt(body.getOrDefault("rating", "5").toString());
        String comment  = (String) body.getOrDefault("comment", "");

        if (rating < 1 || rating > 5) {
            return ResponseEntity.badRequest().body("Rating must be between 1 and 5.");
        }

        Review review = new Review(id, username, rating, comment);
        reviewRepository.save(review);
        return ResponseEntity.ok(Map.of("message", "Review added successfully"));
    }

    // ── GET /books/genres ──────────────────────────────────────────────────────

    @GetMapping("/genres/list")
    public ResponseEntity<List<String>> getGenres() {
        return ResponseEntity.ok(bookService.getAllGenres());
    }
}
