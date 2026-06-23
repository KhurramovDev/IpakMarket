package com.ipakmarkt.repository;

import com.ipakmarkt.entity.Comparison;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ComparisonRepository extends JpaRepository<Comparison, Long> {
    List<Comparison> findByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<Comparison> findByUserIdAndProductId(UUID userId, Long productId);
    boolean existsByUserIdAndProductId(UUID userId, Long productId);
    void deleteByUserIdAndProductId(UUID userId, Long productId);
}
