package com.bookstore.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a book in the bookstore.
 * Maps to the 'books' table in the database.
 */
public class Book {

    private Long id;
    private String title;
    private String author;
    private String description;
    private BigDecimal price;
    private String coverUrl;
    private String genre;
    private int stock;
    private LocalDateTime createdAt;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Book() {}

    public Book(Long id, String title, String author, String description,
                BigDecimal price, String coverUrl, String genre, int stock) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.description = description;
        this.price = price;
        this.coverUrl = coverUrl;
        this.genre = genre;
        this.stock = stock;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }

    public String getTitle()                   { return title; }
    public void setTitle(String title)         { this.title = title; }

    public String getAuthor()                  { return author; }
    public void setAuthor(String author)       { this.author = author; }

    public String getDescription()             { return description; }
    public void setDescription(String d)       { this.description = d; }

    public BigDecimal getPrice()               { return price; }
    public void setPrice(BigDecimal price)     { this.price = price; }

    public String getCoverUrl()                { return coverUrl; }
    public void setCoverUrl(String coverUrl)   { this.coverUrl = coverUrl; }

    public String getGenre()                   { return genre; }
    public void setGenre(String genre)         { this.genre = genre; }

    public int getStock()                      { return stock; }
    public void setStock(int stock)            { this.stock = stock; }

    public LocalDateTime getCreatedAt()        { return createdAt; }
    public void setCreatedAt(LocalDateTime t)  { this.createdAt = t; }

    @Override
    public String toString() {
        return "Book{id=" + id + ", title='" + title + "', author='" + author + "', price=" + price + "}";
    }
}
