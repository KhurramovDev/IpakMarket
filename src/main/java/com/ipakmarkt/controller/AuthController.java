package com.ipakmarkt.controller;

import com.ipakmarkt.dto.AdminLoginRequest;
import com.ipakmarkt.dto.JwtAuthenticationResponse;
import com.ipakmarkt.dto.SendOtpRequest;
import com.ipakmarkt.dto.VerifyOtpRequest;
import com.ipakmarkt.entity.User;
import com.ipakmarkt.entity.UserRole;
import com.ipakmarkt.repository.UserRepository;
import com.ipakmarkt.security.CustomUserDetails;
import com.ipakmarkt.security.JwtTokenProvider;
import com.ipakmarkt.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthController(AuthService authService, UserRepository userRepository,
                          PasswordEncoder passwordEncoder, JwtTokenProvider tokenProvider) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@Valid @RequestBody SendOtpRequest request) {
        authService.sendOtp(request);
        return ResponseEntity.ok("OTP sent successfully");
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<JwtAuthenticationResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        JwtAuthenticationResponse response = authService.verifyOtp(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin-login")
    public ResponseEntity<?> adminLogin(@Valid @RequestBody AdminLoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(401).body("Login yoki parol noto'g'ri");
        }

        if (user.getRole() != UserRole.ADMIN && user.getRole() != UserRole.MANAGER) {
            return ResponseEntity.status(403).body("Sizda admin huquqi yo'q");
        }

        CustomUserDetails userDetails = new CustomUserDetails(user);
        String accessToken = tokenProvider.generateAccessToken(userDetails);
        String refreshToken = tokenProvider.generateRefreshToken(userDetails);

        return ResponseEntity.ok(new JwtAuthenticationResponse(accessToken, refreshToken));
    }

    @GetMapping("/me")
    public ResponseEntity<User> getMe(@AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            return ResponseEntity.status(401).build();
        }
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(user);
    }
}
