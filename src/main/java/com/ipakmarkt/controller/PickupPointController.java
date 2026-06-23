package com.ipakmarkt.controller;

import com.ipakmarkt.entity.PickupPoint;
import com.ipakmarkt.repository.PickupPointRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pickup-points")
public class PickupPointController {

    private final PickupPointRepository pickupPointRepository;

    public PickupPointController(PickupPointRepository pickupPointRepository) {
        this.pickupPointRepository = pickupPointRepository;
    }

    @GetMapping
    public ResponseEntity<List<PickupPoint>> getAllPickupPoints() {
        return ResponseEntity.ok(pickupPointRepository.findAll());
    }

    @GetMapping("/by-city")
    public ResponseEntity<List<PickupPoint>> getByCity(@RequestParam String city) {
        return ResponseEntity.ok(pickupPointRepository.findByCity(city));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PickupPoint> getById(@PathVariable Long id) {
        return ResponseEntity.ok(
            pickupPointRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pickup point not found"))
        );
    }
}
