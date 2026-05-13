-- ============================================
-- ONLINE BOOKSTORE - DATABASE SCHEMA
-- ============================================

-- Drop tables if they exist (for clean restarts)
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS users;

-- Users table
CREATE TABLE users (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    email      VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(20)  NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- Books table
CREATE TABLE books (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    author      VARCHAR(100) NOT NULL,
    description TEXT,
    price       DECIMAL(10,2) NOT NULL,
    cover_url   VARCHAR(500),
    genre       VARCHAR(50),
    stock       INT          NOT NULL DEFAULT 10,
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- Cart items table (session-based; user_id nullable for guests)
CREATE TABLE cart_items (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(100) NOT NULL,
    book_id    BIGINT       NOT NULL,
    quantity   INT          NOT NULL DEFAULT 1,
    added_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
);

-- Orders table
CREATE TABLE orders (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id   VARCHAR(100) NOT NULL,
    user_id      BIGINT,
    total_amount DECIMAL(10,2) NOT NULL,
    status       VARCHAR(30)  NOT NULL DEFAULT 'CONFIRMED',
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Order items table
CREATE TABLE order_items (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id  BIGINT        NOT NULL,
    book_id   BIGINT        NOT NULL,
    quantity  INT           NOT NULL,
    price     DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id)  REFERENCES books(id)  ON DELETE RESTRICT
);

-- Reviews table (bonus feature)
CREATE TABLE reviews (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id    BIGINT       NOT NULL,
    username   VARCHAR(50)  NOT NULL,
    rating     INT          CHECK (rating BETWEEN 1 AND 5),
    comment    TEXT,
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
);
