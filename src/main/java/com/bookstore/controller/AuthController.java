package com.bookstore.controller;

import com.bookstore.model.User;
import com.bookstore.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

/**
 * REST API Controller for user authentication.
 *
 * Endpoints:
 *   POST /auth/signup → register a new user
 *   POST /auth/login  → login
 *   POST /auth/logout → logout
 *   GET  /auth/me     → get current session user
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // ── POST /auth/signup ──────────────────────────────────────────────────────

    @PostMapping("/signup")
    public ResponseEntity<?> signup(
            @RequestBody Map<String, String> body,
            HttpSession session) {

        String username = body.get("username");
        String email    = body.get("email");
        String password = body.get("password");

        // Basic validation
        if (username == null || username.isBlank())
            return ResponseEntity.badRequest().body(Map.of("error", "Username is required."));
        if (username.length() < 3)
            return ResponseEntity.badRequest().body(Map.of("error", "Username must be at least 3 characters."));
        if (email == null || !email.contains("@"))
            return ResponseEntity.badRequest().body(Map.of("error", "Valid email is required."));
        if (password == null || password.length() < 6)
            return ResponseEntity.badRequest().body(Map.of("error", "Password must be at least 6 characters."));

        try {
            User user = userService.register(username, email, password);
            session.setAttribute("userId",   user.getId());
            session.setAttribute("username", user.getUsername());
            return ResponseEntity.ok(Map.of(
                "message",  "Account created successfully!",
                "username", user.getUsername()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ── POST /auth/login ───────────────────────────────────────────────────────

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> body,
            HttpSession session) {

        String username = body.get("username");
        String password = body.get("password");

        if (username == null || password == null)
            return ResponseEntity.badRequest().body(Map.of("error", "Username and password are required."));

        Optional<User> user = userService.login(username, password);
        if (user.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid username or password."));
        }

        session.setAttribute("userId",   user.get().getId());
        session.setAttribute("username", user.get().getUsername());

        return ResponseEntity.ok(Map.of(
            "message",  "Login successful!",
            "username", user.get().getUsername()
        ));
    }

    // ── POST /auth/logout ──────────────────────────────────────────────────────

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }

    // ── GET /auth/me ───────────────────────────────────────────────────────────

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return ResponseEntity.ok(Map.of("loggedIn", false));
        }
        return ResponseEntity.ok(Map.of(
            "loggedIn", true,
            "username", username
        ));
    }
}
