package com.example.secondproject.api;

import com.example.secondproject.dto.SignupRequest;
import com.example.secondproject.dto.SignupResponse;
import com.example.secondproject.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthApiController {
    private final AuthService authService;

    @PostMapping("/api/auth/signup")
    public ResponseEntity<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
        SignupResponse created = authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
