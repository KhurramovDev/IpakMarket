package com.ipakmarkt.repository;

import com.ipakmarkt.entity.BonusTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BonusTransactionRepository extends JpaRepository<BonusTransaction, Long> {
    List<BonusTransaction> findByWalletIdOrderByCreatedAtDesc(Long walletId);
}
