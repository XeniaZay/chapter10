package com.example.jpa.users;

import com.example.jpa.users.dto.RegisterRequest;
import com.example.jpa.users.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final RegistrationService service;

    public UserController(RegistrationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
}