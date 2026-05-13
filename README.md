# 📖 Folio — Online Bookstore

A full-stack online bookstore built with **Java Spring Boot** (backend) and **HTML/CSS/JavaScript** (frontend).

---

## 🗂 Project Structure

```
bookstore/
├── pom.xml                                    # Maven dependencies
├── src/main/
│   ├── java/com/bookstore/
│   │   ├── BookstoreApplication.java          # ▶ Main entry point
│   │   ├── config/
│   │   │   └── SecurityConfig.java            # Spring Security (BCrypt)
│   │   ├── controller/
│   │   │   ├── BookController.java            # GET/POST /books
│   │   │   ├── CartController.java            # GET/POST/DELETE /cart
│   │   │   ├── CheckoutController.java        # POST /checkout
│   │   │   └── AuthController.java            # POST /auth/login, /signup
│   │   ├── model/
│   │   │   ├── Book.java
│   │   │   ├── CartItem.java
│   │   │   ├── Order.java
│   │   │   ├── OrderItem.java
│   │   │   ├── User.java
│   │   │   └── Review.java
│   │   ├── repository/
│   │   │   ├── BookRepository.java            # JDBC queries for books
│   │   │   ├── CartRepository.java            # JDBC queries for cart
│   │   │   ├── OrderRepository.java           # JDBC queries for orders
│   │   │   ├── UserRepository.java            # JDBC queries for users
│   │   │   └── ReviewRepository.java          # JDBC queries for reviews
│   │   └── service/
│   │       ├── BookService.java               # Business logic
│   │       ├── CartService.java
│   │       ├── OrderService.java
│   │       └── UserService.java
│   └── resources/
│       ├── application.properties             # App config & H2 DB
│       ├── schema.sql                         # DDL (tables)
│       ├── data.sql                           # Seed data (12 books)
│       └── static/
│           ├── index.html                     # Single-page frontend
│           ├── css/style.css                  # All styles
│           └── js/app.js                      # All frontend JS
```

---

## 🚀 How to Run

### Prerequisites
- **Java 17+** — [download](https://adoptium.net/)
- **Maven 3.8+** — [download](https://maven.apache.org/download.cgi)

### Steps

```bash
# 1. Clone or unzip the project
cd bookstore

# 2. Build & run
mvn spring-boot:run

# 3. Open in browser
http://localhost:8080
```

That's it! The H2 in-memory database is **auto-seeded** with 12 books.

---

## 🔌 API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| `GET`  | `/books` | Fetch all books (supports `?q=keyword&genre=X`) |
| `GET`  | `/books/:id` | Fetch book details + avg rating |
| `GET`  | `/books/:id/reviews` | Get reviews for a book |
| `POST` | `/books/:id/reviews` | Add a review |
| `GET`  | `/books/genres/list` | List all genres |
| `GET`  | `/cart` | Get cart items + total |
| `POST` | `/cart` | Add book to cart `{"bookId":1,"quantity":1}` |
| `DELETE`| `/cart/:id` | Remove item from cart |
| `DELETE`| `/cart` | Clear entire cart |
| `POST` | `/checkout` | Place order from cart |
| `GET`  | `/checkout/order/:id` | Get order details |
| `POST` | `/auth/signup` | Register `{"username","email","password"}` |
| `POST` | `/auth/login` | Login `{"username","password"}` |
| `POST` | `/auth/logout` | Logout |
| `GET`  | `/auth/me` | Current session user |

---

## 🗄 Database (H2 Console)

Access the H2 database console at:
**http://localhost:8080/h2-console**

- JDBC URL: `jdbc:h2:mem:bookstoredb`
- Username: `sa`
- Password: *(empty)*

---

## 🔐 Test Credentials

| Username | Password | Role |
|----------|----------|------|
| `admin` | `password123` | ADMIN |
| `john` | `password123` | USER |
| `alice` | `password123` | USER |

---

## ✨ Features Implemented

- ✅ **Homepage** with book grid and hero banner
- ✅ **Search** by title or author
- ✅ **Genre filter** pills
- ✅ **Book Detail Page** with description and ratings
- ✅ **Add to Cart** (session-based, no login required)
- ✅ **Cart Page** with remove items + total
- ✅ **Checkout** with order confirmation page
- ✅ **User Authentication** (signup / login / logout)
- ✅ **Book Reviews** with star ratings (bonus!)
- ✅ **JDBC** with H2 in-memory database
- ✅ **BCrypt** password hashing
- ✅ **Spring Web MVC** REST architecture

---

## 🔄 Switching to MySQL/PostgreSQL

In `application.properties`, replace:
```properties
# H2 (default)
spring.datasource.url=jdbc:h2:mem:bookstoredb
spring.datasource.driverClassName=org.h2.Driver
```
With:
```properties
# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/bookstoredb
spring.datasource.driverClassName=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=yourpassword
```
And add the MySQL driver to `pom.xml`:
```xml
<dependency>
  <groupId>com.mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
</dependency>
```

---

## 🧠 Learning Outcomes Covered

| Concept | Where |
|---------|-------|
| HTML/CSS/JS UI design | `static/index.html`, `style.css`, `app.js` |
| Spring Web MVC + REST | `*Controller.java` |
| JDBC with JdbcTemplate | `*Repository.java` |
| Service layer pattern | `*Service.java` |
| Session management | `CartController`, `AuthController` |
| BCrypt password hashing | `SecurityConfig`, `UserService` |
| SQL schema design | `schema.sql` |
| Data seeding | `data.sql` |
