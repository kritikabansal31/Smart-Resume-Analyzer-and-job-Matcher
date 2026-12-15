package com.resumeanalyzer.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.web.bind.annotation.*;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private JdbcTemplate db;

    // ── POST /api/auth/register ──────────────────────────────────────────────
    @PostMapping("/register")
    public ResponseEntity<Map<String,Object>> register(@RequestBody Map<String,String> body) {
        String name     = orEmpty(body.get("name")).trim();
        String email    = orEmpty(body.get("email")).trim();
        String password = orEmpty(body.get("password")).trim();

        // Validate name
        if (name.isEmpty())
            return bad("Full name cannot be empty.");

        // Validate email format
        if (!email.contains("@") || !email.contains("."))
            return bad("Invalid email format.");

        // Validate password strength
        if (password.length() < 5)
            return bad("Password must be at least 5 characters.");
        if (!password.chars().anyMatch(Character::isUpperCase))
            return bad("Password must contain at least 1 uppercase letter.");
        if (!password.chars().anyMatch(Character::isDigit))
            return bad("Password must contain at least 1 number.");
        if (!password.chars().anyMatch(c -> !Character.isLetterOrDigit(c)))
            return bad("Password must contain at least 1 special character.");

        // Check duplicate email
        Integer count = db.queryForObject(
            "SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, email);
        if (count != null && count > 0)
            return bad("This email is already registered.");

        // Insert into users
        KeyHolder userKeys = new GeneratedKeyHolder();
        db.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, 'candidate')",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setString(2, password);
            ps.setString(3, email);
            return ps;
        }, userKeys);

        int userId = userKeys.getKey().intValue();

        // Insert into candidates
        KeyHolder candKeys = new GeneratedKeyHolder();
        db.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO candidates (user_id, full_name) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, userId);
            ps.setString(2, name);
            return ps;
        }, candKeys);

        int candidateId = candKeys.getKey().intValue();

        return ok(Map.of(
            "message",     "Registration successful! You may now log in.",
            "candidateId", candidateId,
            "name",        name,
            "email",       email
        ));
    }

    // ── POST /api/auth/login ─────────────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<Map<String,Object>> login(@RequestBody Map<String,String> body) {
        String email    = orEmpty(body.get("email")).trim();
        String password = orEmpty(body.get("password")).trim();

        if (email.isEmpty())
            return bad("Email cannot be empty.");
        if (!email.contains("@") || !email.contains("."))
            return bad("Invalid email format.");

        var rows = db.queryForList(
            "SELECT c.candidate_id, c.full_name, u.email " +
            "FROM users u JOIN candidates c ON u.user_id = c.user_id " +
            "WHERE u.email = ? AND u.password = ? AND u.role = 'candidate'",
            email, password);

        if (rows.isEmpty())
            return bad("Invalid email or password.");

        var row = rows.get(0);
        return ok(Map.of(
            "message",     "Login successful. Welcome, " + row.get("full_name") + "!",
            "candidateId", row.get("candidate_id"),
            "name",        row.get("full_name"),
            "email",       row.get("email")
        ));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private String orEmpty(String s) { return s == null ? "" : s; }

    private ResponseEntity<Map<String,Object>> ok(Map<String,Object> data) {
        return ResponseEntity.ok(data);
    }

    private ResponseEntity<Map<String,Object>> bad(String msg) {
        return ResponseEntity.badRequest().body(Map.of("error", msg));
    }
}
