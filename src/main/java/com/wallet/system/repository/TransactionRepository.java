package com.wallet.system.repository;

import com.wallet.system.entity.Transaction;
import com.wallet.system.entity.Wallet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    @Query("""
        SELECT t FROM Transaction t
        WHERE t.fromWallet = :wallet OR t.toWallet = :wallet
    """)
    Page<Transaction> findAllByWallet(
            @Param("wallet") Wallet wallet,
            Pageable pageable
    );
}
