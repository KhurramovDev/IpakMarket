package com.ipakmarkt.controller;

import com.ipakmarkt.entity.Address;
import com.ipakmarkt.entity.User;
import com.ipakmarkt.repository.AddressRepository;
import com.ipakmarkt.repository.UserRepository;
import com.ipakmarkt.security.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/addresses")
public class AddressController {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressController(AddressRepository addressRepository, UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<Address>> getAddresses(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(addressRepository.findByUserId(currentUser.getId()));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Address> addAddress(
            @RequestBody Address addressRequest,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // If this is set as default, unset all others
        if (addressRequest.isDefault()) {
            List<Address> existing = addressRepository.findByUserId(user.getId());
            for (Address a : existing) {
                if (a.isDefault()) {
                    a.setDefault(false);
                    addressRepository.save(a);
                }
            }
        }

        Address address = Address.builder()
                .user(user)
                .region(addressRequest.getRegion())
                .city(addressRequest.getCity())
                .street(addressRequest.getStreet())
                .house(addressRequest.getHouse())
                .isDefault(addressRequest.isDefault())
                .build();

        return ResponseEntity.ok(addressRepository.save(address));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Address> updateAddress(
            @PathVariable Long id,
            @RequestBody Address addressRequest,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Address not found"));

        if (!address.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(403).build();
        }

        address.setRegion(addressRequest.getRegion());
        address.setCity(addressRequest.getCity());
        address.setStreet(addressRequest.getStreet());
        address.setHouse(addressRequest.getHouse());

        if (addressRequest.isDefault()) {
            List<Address> existing = addressRepository.findByUserId(currentUser.getId());
            for (Address a : existing) {
                if (!a.getId().equals(id) && a.isDefault()) {
                    a.setDefault(false);
                    addressRepository.save(a);
                }
            }
            address.setDefault(true);
        }

        return ResponseEntity.ok(addressRepository.save(address));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<String> deleteAddress(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Address not found"));

        if (!address.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(403).body("Forbidden");
        }

        addressRepository.delete(address);
        return ResponseEntity.ok("Address deleted");
    }
}
