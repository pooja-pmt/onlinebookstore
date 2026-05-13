package com.bookstore.controller;

import com.bookstore.model.CartItem;
import com.bookstore.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST API Controller for Cart operations.
 *
 * Uses HTTP session ID to identify the user's cart (no login required).
 *
 * Endpoints:
 *   GET    /cart        → view cart
 *   POST   /cart        → add item to cart
 *   DELETE /cart/:id    → remove item from cart
 *   DELETE /cart        → clear entire cart
 */
@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // ── GET /cart ──────────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<Map<String, Object>> getCart(HttpSession session) {
        String sessionId = session.getId();
        List<CartItem> items = cartService.getCartItems(sessionId);
        BigDecimal total     = cartService.getCartTotal(sessionId);

        Map<String, Object> response = new HashMap<>();
        response.put("items", items);
        response.put("total", total);
        response.put("count", cartService.getCartCount(sessionId));

        return ResponseEntity.ok(response);
    }

    // ── POST /cart ─────────────────────────────────────────────────────────────

    /**
     * Add a book to the cart.
     * Body: { "bookId": 1, "quantity": 1 }
     */
    @PostMapping
    public ResponseEntity<?> addToCart(
            @RequestBody Map<String, Object> body,
            HttpSession session) {

        try {
            Long bookId  = Long.parseLong(body.get("bookId").toString());
            int  qty     = body.containsKey("quantity")
                               ? Integer.parseInt(body.get("quantity").toString())
                               : 1;

            cartService.addToCart(session.getId(), bookId, qty);

            int count = cartService.getCartCount(session.getId());
            return ResponseEntity.ok(Map.of(
                "message", "Book added to cart",
                "cartCount", count
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── DELETE /cart/:id ───────────────────────────────────────────────────────

    @DeleteMapping("/{id}")
    public ResponseEntity<?> removeFromCart(
            @PathVariable Long id,
            HttpSession session) {

        cartService.removeFromCart(id);
        int count = cartService.getCartCount(session.getId());
        return ResponseEntity.ok(Map.of(
            "message", "Item removed",
            "cartCount", count
        ));
    }

    // ── DELETE /cart ───────────────────────────────────────────────────────────

    @DeleteMapping
    public ResponseEntity<?> clearCart(HttpSession session) {
        cartService.clearCart(session.getId());
        return ResponseEntity.ok(Map.of("message", "Cart cleared"));
    }
}
