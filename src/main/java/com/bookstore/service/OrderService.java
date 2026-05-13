package com.bookstore.service;

import com.bookstore.model.CartItem;
import com.bookstore.model.Order;
import com.bookstore.model.OrderItem;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for placing and retrieving orders.
 */
@Service
public class OrderService {

    private final OrderRepository  orderRepository;
    private final CartRepository   cartRepository;
    private final BookRepository   bookRepository;
    private final CartService      cartService;

    public OrderService(OrderRepository orderRepository,
                        CartRepository cartRepository,
                        BookRepository bookRepository,
                        CartService cartService) {
        this.orderRepository = orderRepository;
        this.cartRepository  = cartRepository;
        this.bookRepository  = bookRepository;
        this.cartService     = cartService;
    }

    /**
     * Place an order from the current cart.
     * - Persists order + order_items
     * - Decreases stock for each book
     * - Clears the cart
     *
     * @return the saved Order with generated ID
     */
    @Transactional
    public Order placeOrder(String sessionId, Long userId) {
        List<CartItem> cartItems = cartService.getCartItems(sessionId);

        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cart is empty — cannot place order.");
        }

        BigDecimal total = cartService.getCartTotal(sessionId);

        // 1. Create and save the order
        Order order = new Order(sessionId, userId, total);
        orderRepository.save(order);

        // 2. Save each order item and reduce stock
        for (CartItem ci : cartItems) {
            OrderItem item = new OrderItem(
                order.getId(),
                ci.getBookId(),
                ci.getQuantity(),
                ci.getBook().getPrice()
            );
            orderRepository.saveItem(item);
            bookRepository.decreaseStock(ci.getBookId(), ci.getQuantity());
        }

        // 3. Fetch items back and attach to order for response
        List<OrderItem> savedItems = orderRepository.findItemsByOrderId(order.getId());
        for (OrderItem oi : savedItems) {
            bookRepository.findById(oi.getBookId()).ifPresent(oi::setBook);
        }
        order.setItems(savedItems);

        // 4. Clear cart
        cartService.clearCart(sessionId);

        return order;
    }

    public Optional<Order> getOrderById(Long id) {
        Optional<Order> order = orderRepository.findById(id);
        order.ifPresent(o -> {
            List<OrderItem> items = orderRepository.findItemsByOrderId(o.getId());
            for (OrderItem oi : items) {
                bookRepository.findById(oi.getBookId()).ifPresent(oi::setBook);
            }
            o.setItems(items);
        });
        return order;
    }
}
