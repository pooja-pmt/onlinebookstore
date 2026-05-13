package com.bookstore.repository;

import com.bookstore.model.CartItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for CartItem entities.
 */
@Repository
public class CartRepository {

    private final JdbcTemplate jdbc;

    private final RowMapper<CartItem> cartMapper = (rs, rowNum) -> {
        CartItem item = new CartItem();
        item.setId(rs.getLong("id"));
        item.setSessionId(rs.getString("session_id"));
        item.setBookId(rs.getLong("book_id"));
        item.setQuantity(rs.getInt("quantity"));
        return item;
    };

    public CartRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Get all items in a cart for the given session. */
    public List<CartItem> findBySession(String sessionId) {
        return jdbc.query(
            "SELECT * FROM cart_items WHERE session_id = ? ORDER BY added_at",
            cartMapper, sessionId);
    }

    /** Get a specific cart item by ID. */
    public Optional<CartItem> findById(Long id) {
        List<CartItem> result = jdbc.query(
            "SELECT * FROM cart_items WHERE id = ?", cartMapper, id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    /** Find an existing entry for this session + book. */
    public Optional<CartItem> findBySessionAndBook(String sessionId, Long bookId) {
        List<CartItem> result = jdbc.query(
            "SELECT * FROM cart_items WHERE session_id = ? AND book_id = ?",
            cartMapper, sessionId, bookId);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    /**
     * Add a book to the cart. If it already exists, increment quantity.
     * Returns the item ID.
     */
    public void addOrIncrement(String sessionId, Long bookId, int qty) {
        Optional<CartItem> existing = findBySessionAndBook(sessionId, bookId);
        if (existing.isPresent()) {
            jdbc.update(
                "UPDATE cart_items SET quantity = quantity + ? WHERE id = ?",
                qty, existing.get().getId());
        } else {
            jdbc.update(
                "INSERT INTO cart_items (session_id, book_id, quantity) VALUES (?, ?, ?)",
                sessionId, bookId, qty);
        }
    }

    /** Update quantity. */
    public void updateQuantity(Long cartItemId, int newQty) {
        jdbc.update("UPDATE cart_items SET quantity = ? WHERE id = ?", newQty, cartItemId);
    }

    /** Remove one cart item by its ID. */
    public void deleteById(Long id) {
        jdbc.update("DELETE FROM cart_items WHERE id = ?", id);
    }

    /** Remove all items for a session (after checkout). */
    public void clearCart(String sessionId) {
        jdbc.update("DELETE FROM cart_items WHERE session_id = ?", sessionId);
    }

    /** Count total items in cart for a session. */
    public int countItems(String sessionId) {
        Integer count = jdbc.queryForObject(
            "SELECT COALESCE(SUM(quantity), 0) FROM cart_items WHERE session_id = ?",
            Integer.class, sessionId);
        return count != null ? count : 0;
    }
}
