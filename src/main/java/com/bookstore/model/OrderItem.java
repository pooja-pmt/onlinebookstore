package com.bookstore.model;

import java.math.BigDecimal;

/**
 * A single line item within an Order.
 */
public class OrderItem {

    private Long id;
    private Long orderId;
    private Long bookId;
    private int quantity;
    private BigDecimal price;   // price at time of purchase

    private Book book;          // populated via JOIN

    public OrderItem() {}

    public OrderItem(Long orderId, Long bookId, int quantity, BigDecimal price) {
        this.orderId = orderId;
        this.bookId = bookId;
        this.quantity = quantity;
        this.price = price;
    }

    public BigDecimal getLineTotal() {
        if (price == null) return BigDecimal.ZERO;
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public Long getId()                      { return id; }
    public void setId(Long id)               { this.id = id; }

    public Long getOrderId()                 { return orderId; }
    public void setOrderId(Long orderId)     { this.orderId = orderId; }

    public Long getBookId()                  { return bookId; }
    public void setBookId(Long bookId)       { this.bookId = bookId; }

    public int getQuantity()                 { return quantity; }
    public void setQuantity(int q)           { this.quantity = q; }

    public BigDecimal getPrice()             { return price; }
    public void setPrice(BigDecimal price)   { this.price = price; }

    public Book getBook()                    { return book; }
    public void setBook(Book book)           { this.book = book; }
}
