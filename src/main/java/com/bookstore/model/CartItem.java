package com.bookstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents an item in a user's shopping cart.
 * Cart is session-based — no login required to use it.
 */
public class CartItem {

    private Long id;
    private String sessionId;
    private Long bookId;
    private int quantity;
    private LocalDateTime addedAt;

    // Populated via JOIN when fetching cart
    private Book book;

    // ── Constructors ──────────────────────────────────────────────────────────

    public CartItem() {}

    public CartItem(String sessionId, Long bookId, int quantity) {
        this.sessionId = sessionId;
        this.bookId = bookId;
        this.quantity = quantity;
    }

    // ── Convenience helper ────────────────────────────────────────────────────

    /**
     * Returns the line-total (price × quantity) when the book is loaded.
     */
    public BigDecimal getLineTotal() {
        if (book == null || book.getPrice() == null) return BigDecimal.ZERO;
        return book.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }

    public String getSessionId()               { return sessionId; }
    public void setSessionId(String s)         { this.sessionId = s; }

    public Long getBookId()                    { return bookId; }
    public void setBookId(Long bookId)         { this.bookId = bookId; }

    public int getQuantity()                   { return quantity; }
    public void setQuantity(int quantity)      { this.quantity = quantity; }

    public LocalDateTime getAddedAt()          { return addedAt; }
    public void setAddedAt(LocalDateTime t)    { this.addedAt = t; }

    public Book getBook()                      { return book; }
    public void setBook(Book book)             { this.book = book; }
}
