package com.ipakmarkt.controller;

import com.ipakmarkt.dto.UpdateProfileRequest;
import com.ipakmarkt.entity.*;
import com.ipakmarkt.repository.UserRepository;
import com.ipakmarkt.security.CustomUserDetails;
import com.ipakmarkt.service.ProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/profile")
public class ProfileController {

    private final ProfileService profileService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfileController(ProfileService profileService, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.profileService = profileService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getMyOrders(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(profileService.getMyOrders(currentUser.getId()));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Order> getOrderById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(profileService.getOrderById(currentUser.getId(), id));
    }

    @GetMapping("/wallet")
    public ResponseEntity<BonusWallet> getWallet(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(profileService.getWallet(currentUser.getId()));
    }

    @GetMapping("/wallet/transactions")
    public ResponseEntity<List<BonusTransaction>> getWalletTransactions(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(profileService.getWalletTransactions(currentUser.getId()));
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<Notification>> getNotifications(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(profileService.getNotifications(currentUser.getId()));
    }

    @PostMapping("/notifications/read-all")
    public ResponseEntity<String> markAllRead(@AuthenticationPrincipal CustomUserDetails currentUser) {
        profileService.markNotificationsRead(currentUser.getId());
        return ResponseEntity.ok("All notifications marked as read");
    }

    @PutMapping("/settings")
    public ResponseEntity<User> updateSettings(
            @RequestBody UpdateProfileRequest request,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            user.setEmail(request.getEmail());
        }
        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        }

        return ResponseEntity.ok(userRepository.save(user));
    }
}
