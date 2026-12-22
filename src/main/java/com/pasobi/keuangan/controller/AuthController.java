package com.pasobi.keuangan.controller;

import com.pasobi.keuangan.service.AuthService;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Endpoint Login
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> payload) {

        String username = payload.get("username");
        String password = payload.get("password");

        return authService.authenticate(username, password)
                .<ResponseEntity<?>>map(user ->
                        ResponseEntity.ok(Map.of(
                                "status", "success",
                                "username", user.getUsername(),
                                "namaLengkap", user.getNamaLengkap(),
                                "role", user.getRole()
                        ))
                )
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(Map.of(
                                        "status", "error",
                                        "message", "Username atau password salah"
                                ))
                );
    }

    // Endpoint Logout
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {

        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Berhasil logout"
        ));
    }
}
