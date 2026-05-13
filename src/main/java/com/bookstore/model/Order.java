package com.bookstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a placed order.
 */
public class Order {

    private Long id;
    private String sessionId;
    private Long userId;
    private BigDecimal totalAmount;
    private String status;          // CONFIRMED, SHIPPED, DELIVERED, CANCELLED
    private LocalDateTime createdAt;

    private List<OrderItem> items;  // populated when needed

    // ── Constructors ──────────────────────────────────────────────────────────

    public Order() {}

    public Order(String sessionId, Long userId, BigDecimal totalAmount) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.status = "CONFIRMED";
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public Long getId()                           { return id; }
    public void setId(Long id)                    { this.id = id; }

    public String getSessionId()                  { return sessionId; }
    public void setSessionId(String s)            { this.sessionId = s; }

    public Long getUserId()                       { return userId; }
    public void setUserId(Long userId)            { this.userId = userId; }

    public BigDecimal getTotalAmount()            { return totalAmount; }
    public void setTotalAmount(BigDecimal t)      { this.totalAmount = t; }

    public String getStatus()                     { return status; }
    public void setStatus(String status)          { this.status = status; }

    public LocalDateTime getCreatedAt()           { return createdAt; }
    public void setCreatedAt(LocalDateTime t)     { this.createdAt = t; }

    public List<OrderItem> getItems()             { return items; }
    public void setItems(List<OrderItem> items)   { this.items = items; }
}
