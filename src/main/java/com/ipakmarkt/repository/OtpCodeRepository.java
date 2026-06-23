package com.ipakmarkt.repository;

import com.ipakmarkt.entity.OtpCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {
    Optional<OtpCode> findTopByEmailAndCodeAndIsUsedFalseOrderByExpiresAtDesc(String email, String code);
}
