package com.bookstore.controller;

import com.bookstore.model.Order;
import com.bookstore.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST API Controller for checkout.
 *
 * Endpoints:
 *   POST /checkout → place an order from the current cart
 *   GET  /checkout/order/:id → fetch a placed order
 */
@RestController
@RequestMapping("/checkout")
public class CheckoutController {

    private final OrderService orderService;

    public CheckoutController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ── POST /checkout ─────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<?> checkout(HttpSession session) {
        try {
            // User ID from session if logged in (optional)
            Long userId = (Long) session.getAttribute("userId");

            Order order = orderService.placeOrder(session.getId(), userId);
            return ResponseEntity.ok(Map.of(
                "message", "Order placed successfully!",
                "orderId", order.getId(),
                "total",   order.getTotalAmount(),
                "status",  order.getStatus()
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── GET /checkout/order/:id ────────────────────────────────────────────────

    @GetMapping("/order/{id}")
    public ResponseEntity<?> getOrder(@PathVariable Long id) {
        return orderService.getOrderById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
