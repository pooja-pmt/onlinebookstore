package com.bookstore.model;

import java.time.LocalDateTime;

/**
 * A user review/rating for a book. (Bonus feature)
 */
public class Review {

    private Long id;
    private Long bookId;
    private String username;
    private int rating;         // 1–5
    private String comment;
    private LocalDateTime createdAt;

    public Review() {}

    public Review(Long bookId, String username, int rating, String comment) {
        this.bookId = bookId;
        this.username = username;
        this.rating = rating;
        this.comment = comment;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }

    public Long getBookId()                    { return bookId; }
    public void setBookId(Long bookId)         { this.bookId = bookId; }

    public String getUsername()                { return username; }
    public void setUsername(String u)          { this.username = u; }

    public int getRating()                     { return rating; }
    public void setRating(int rating)          { this.rating = rating; }

    public String getComment()                 { return comment; }
    public void setComment(String comment)     { this.comment = comment; }

    public LocalDateTime getCreatedAt()        { return createdAt; }
    public void setCreatedAt(LocalDateTime t)  { this.createdAt = t; }
}
