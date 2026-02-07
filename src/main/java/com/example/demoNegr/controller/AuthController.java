package com.example.demoNegr.controller;


import com.example.demoNegr.entity.UserEntity;
import com.example.demoNegr.exception.UserAlreadyExistException;
import com.example.demoNegr.model.LoginRequest;
import com.example.demoNegr.model.RegisterRequest;
import com.example.demoNegr.security.BearerTokenGenerator;
import com.example.demoNegr.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "API для аутентификации и регистрации пользователей")
public class AuthController {

    private final BearerTokenGenerator bearerTokenGenerator;
    private final AuthService authService;

    @PostMapping("/token")
    public ResponseEntity <?> generateBearerToken(@RequestBody UserEntity user) {
        String token = bearerTokenGenerator.generateToken(user.getUsername());
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("tokenType", "Bearer");
        response.put("username", user.getUsername());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/validate")
    public ResponseEntity <?> validateBearerToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body(Map.of("valid", false, "message", "No token provided"));
        }

        String token = authHeader.substring(7);
        boolean valid = bearerTokenGenerator.validateToken(token);
        String username = bearerTokenGenerator.getUsernameFromToken(token);

        Map<String, Object> response = new HashMap<>();
        response.put("valid", valid);
        response.put("username", username);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Map<String, Object>  response = authService.authenticate(
                    request.getUsername(),
                    request.getPassword()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Invalid username or password");
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) throws UserAlreadyExistException {
        try {
            Map<String, Object> response = authService.register(
                    request.getUsername(),
                    request.getPassword()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
}
