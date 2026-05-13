package com.bookstore.service;

import com.bookstore.model.Book;
import com.bookstore.model.CartItem;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CartRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Business logic for cart operations.
 */
@Service
public class CartService {

    private final CartRepository cartRepository;
    private final BookRepository bookRepository;

    public CartService(CartRepository cartRepository, BookRepository bookRepository) {
        this.cartRepository = cartRepository;
        this.bookRepository = bookRepository;
    }

    /**
     * Get all items in the session cart, with book details populated.
     */
    public List<CartItem> getCartItems(String sessionId) {
        List<CartItem> items = cartRepository.findBySession(sessionId);
        // Enrich each item with its Book
        for (CartItem item : items) {
            bookRepository.findById(item.getBookId()).ifPresent(item::setBook);
        }
        return items;
    }

    /**
     * Add a book to cart (or increment quantity if already present).
     * @throws IllegalArgumentException if book not found or out of stock
     */
    public void addToCart(String sessionId, Long bookId, int quantity) {
        Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));

        if (book.getStock() < quantity) {
            throw new IllegalStateException("Not enough stock for: " + book.getTitle());
        }
        cartRepository.addOrIncrement(sessionId, bookId, quantity);
    }

    /**
     * Remove one item from the cart.
     */
    public void removeFromCart(Long cartItemId) {
        cartRepository.deleteById(cartItemId);
    }

    /**
     * Calculate the grand total for a session's cart.
     */
    public BigDecimal getCartTotal(String sessionId) {
        return getCartItems(sessionId).stream()
            .map(CartItem::getLineTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Clear entire cart (called after successful checkout).
     */
    public void clearCart(String sessionId) {
        cartRepository.clearCart(sessionId);
    }

    /** Number of items (sum of quantities) in cart. */
    public int getCartCount(String sessionId) {
        return cartRepository.countItems(sessionId);
    }
}
