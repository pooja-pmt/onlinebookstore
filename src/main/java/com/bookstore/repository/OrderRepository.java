package com.bookstore.repository;

import com.bookstore.model.Order;
import com.bookstore.model.OrderItem;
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
 * Data Access Object for Order and OrderItem entities.
 */
@Repository
public class OrderRepository {

    private final JdbcTemplate jdbc;

    private final RowMapper<Order> orderMapper = (rs, rowNum) -> {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setSessionId(rs.getString("session_id"));
        long uid = rs.getLong("user_id");
        o.setUserId(rs.wasNull() ? null : uid);
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setStatus(rs.getString("status"));
        o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return o;
    };

    private final RowMapper<OrderItem> itemMapper = (rs, rowNum) -> {
        OrderItem i = new OrderItem();
        i.setId(rs.getLong("id"));
        i.setOrderId(rs.getLong("order_id"));
        i.setBookId(rs.getLong("book_id"));
        i.setQuantity(rs.getInt("quantity"));
        i.setPrice(rs.getBigDecimal("price"));
        return i;
    };

    public OrderRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Save a new order and return it with generated ID. */
    public Order save(Order order) {
        String sql = "INSERT INTO orders (session_id, user_id, total_amount, status) VALUES (?, ?, ?, ?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, order.getSessionId());
            if (order.getUserId() != null) ps.setLong(2, order.getUserId());
            else ps.setNull(2, java.sql.Types.BIGINT);
            ps.setBigDecimal(3, order.getTotalAmount());
            ps.setString(4, order.getStatus());
            return ps;
        }, kh);
        order.setId(kh.getKey().longValue());
        return order;
    }

    /** Save an order item. */
    public void saveItem(OrderItem item) {
        jdbc.update(
            "INSERT INTO order_items (order_id, book_id, quantity, price) VALUES (?, ?, ?, ?)",
            item.getOrderId(), item.getBookId(), item.getQuantity(), item.getPrice());
    }

    /** Find order by ID. */
    public Optional<Order> findById(Long id) {
        List<Order> result = jdbc.query("SELECT * FROM orders WHERE id = ?", orderMapper, id);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    /** Find items for an order. */
    public List<OrderItem> findItemsByOrderId(Long orderId) {
        return jdbc.query("SELECT * FROM order_items WHERE order_id = ?", itemMapper, orderId);
    }
}
