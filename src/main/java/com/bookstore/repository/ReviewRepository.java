package com.bookstore.repository;

import com.bookstore.model.Review;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Data Access Object for Review entities.
 */
@Repository
public class ReviewRepository {

    private final JdbcTemplate jdbc;

    private final RowMapper<Review> reviewMapper = (rs, rowNum) -> {
        Review r = new Review();
        r.setId(rs.getLong("id"));
        r.setBookId(rs.getLong("book_id"));
        r.setUsername(rs.getString("username"));
        r.setRating(rs.getInt("rating"));
        r.setComment(rs.getString("comment"));
        r.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return r;
    };

    public ReviewRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Get all reviews for a book, newest first. */
    public List<Review> findByBookId(Long bookId) {
        return jdbc.query(
            "SELECT * FROM reviews WHERE book_id = ? ORDER BY created_at DESC",
            reviewMapper, bookId);
    }

    /** Calculate average rating for a book. */
    public double getAverageRating(Long bookId) {
        Double avg = jdbc.queryForObject(
            "SELECT AVG(CAST(rating AS DOUBLE)) FROM reviews WHERE book_id = ?",
            Double.class, bookId);
        return avg != null ? avg : 0.0;
    }

    /** Save a new review. */
    public void save(Review review) {
        jdbc.update(
            "INSERT INTO reviews (book_id, username, rating, comment) VALUES (?, ?, ?, ?)",
            review.getBookId(), review.getUsername(), review.getRating(), review.getComment());
    }
}
