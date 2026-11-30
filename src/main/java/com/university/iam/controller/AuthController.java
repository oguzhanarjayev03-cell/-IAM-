package com.university.iam.controller;

import com.university.iam.model.Role;
import com.university.iam.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> req) {
        try {
            Role role = req.containsKey("role") ? Role.valueOf(req.get("role")) : Role.ROLE_STUDENT;
            String msg = authService.register(req.get("username"), req.get("password"), role);
            return ResponseEntity.ok(Map.of("message", msg));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
        try {
            String token = authService.login(req.get("username"), req.get("password"));
            return ResponseEntity.ok(Map.of("token", token));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/user/profile")
    public ResponseEntity<?> profile(Authentication auth) {
        return ResponseEntity.ok(Map.of("username", auth.getName(), "roles", auth.getAuthorities()));
    }

    @GetMapping("/admin/dashboard")
    public ResponseEntity<?> adminOnly() {
        return ResponseEntity.ok(Map.of("message", "Тек ADMIN рөліне арналған құпия бет!"));
    }
}
