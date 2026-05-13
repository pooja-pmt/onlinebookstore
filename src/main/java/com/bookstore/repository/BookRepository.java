package com.bookstore.repository;

import com.bookstore.model.Book;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Book entities using Spring JDBC.
 */
@Repository
public class BookRepository {

    private final JdbcTemplate jdbc;

    // ── RowMapper ─────────────────────────────────────────────────────────────

    private final RowMapper<Book> bookMapper = (rs, rowNum) -> {
        Book b = new Book();
        b.setId(rs.getLong("id"));
        b.setTitle(rs.getString("title"));
        b.setAuthor(rs.getString("author"));
        b.setDescription(rs.getString("description"));
        b.setPrice(rs.getBigDecimal("price"));
        b.setCoverUrl(rs.getString("cover_url"));
        b.setGenre(rs.getString("genre"));
        b.setStock(rs.getInt("stock"));
        return b;
    };

    public BookRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    /** Fetch all books ordered by title. */
    public List<Book> findAll() {
        return jdbc.query("SELECT * FROM books ORDER BY title", bookMapper);
    }

    /** Search books by title or author (case-insensitive). */
    public List<Book> search(String keyword) {
        String like = "%" + keyword.toLowerCase() + "%";
        String sql  = "SELECT * FROM books WHERE LOWER(title) LIKE ? OR LOWER(author) LIKE ? ORDER BY title";
        return jdbc.query(sql, bookMapper, like, like);
    }

    /** Find books by genre. */
    public List<Book> findByGenre(String genre) {
        return jdbc.query("SELECT * FROM books WHERE genre = ? ORDER BY title", bookMapper, genre);
    }

    /** Fetch a single book by ID. */
    public Optional<Book> findById(Long id) {
        List<Book> result = jdbc.query("SELECT * FROM books WHERE id = ?", bookMapper, id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    /** Insert a new book and return it with the generated ID. */
    public Book save(Book book) {
        String sql = "INSERT INTO books (title, author, description, price, cover_url, genre, stock) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getDescription());
            ps.setBigDecimal(4, book.getPrice());
            ps.setString(5, book.getCoverUrl());
            ps.setString(6, book.getGenre());
            ps.setInt(7, book.getStock());
            return ps;
        }, keyHolder);
        book.setId(keyHolder.getKey().longValue());
        return book;
    }

    /** Update stock after order. */
    public void decreaseStock(Long bookId, int qty) {
        jdbc.update("UPDATE books SET stock = stock - ? WHERE id = ?", qty, bookId);
    }

    /** Get all distinct genres. */
    public List<String> findAllGenres() {
        return jdbc.queryForList("SELECT DISTINCT genre FROM books ORDER BY genre", String.class);
    }
}
