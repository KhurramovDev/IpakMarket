package com.ipakmarkt.repository;

import com.ipakmarkt.entity.InstallmentPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InstallmentPlanRepository extends JpaRepository<InstallmentPlan, Long> {
    Optional<InstallmentPlan> findByOrderId(Long orderId);
}
