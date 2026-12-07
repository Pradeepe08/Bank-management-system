
package com.bank.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bank.dto.LoginRequest;
import com.bank.dto.RegisterRequest;
import com.bank.model.Customer;
import com.bank.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody RegisterRequest request) {

        return ResponseEntity.ok(
                authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody LoginRequest request) {

        Customer customer = authService.login(request);

        Map<String, Object> response = new HashMap<>();

        response.put("customerId", customer.getCustomerId());
        response.put("fullName", customer.getFullName());
        response.put("email", customer.getEmail());

        return ResponseEntity.ok(response);
    }
}
