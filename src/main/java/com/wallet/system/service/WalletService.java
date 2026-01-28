package com.wallet.system.service;

import com.wallet.system.dto.TransferRequest;
import com.wallet.system.entity.Transaction;
import com.wallet.system.entity.User;
import com.wallet.system.entity.Wallet;
import com.wallet.system.repository.TransactionRepository;
import com.wallet.system.repository.UserRepository;
import com.wallet.system.repository.WalletRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public WalletService(WalletRepository walletRepository,
                         UserRepository userRepository,
                         TransactionRepository transactionRepository) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public void addMoney(String idempotencyKey, BigDecimal amount) {

        // 1️⃣ Check idempotency
        transactionRepository.findByIdempotencyKey(idempotencyKey)
                .ifPresent(tx -> {
                    throw new RuntimeException("Duplicate request");
                });

        // 2️⃣ Get authenticated user email from JWT
        String email = (String) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 3️⃣ Get wallet
        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        // 4️⃣ Update balance
        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);

        // 5️⃣ Save transaction
        Transaction transaction = new Transaction();
        transaction.setFromWallet(null);
        transaction.setToWallet(wallet);
        transaction.setAmount(amount);
        transaction.setType("ADD");
        transaction.setStatus("SUCCESS");
        transaction.setIdempotencyKey(idempotencyKey);
        transaction.setCreatedAt(LocalDateTime.now());

        transactionRepository.save(transaction);
    }
    @Transactional
    public void transfer(String idempotencyKey, TransferRequest request) {

        // 1️⃣ Idempotency check
        transactionRepository.findByIdempotencyKey(idempotencyKey)
                .ifPresent(tx -> {
                    throw new RuntimeException("Duplicate transfer request");
                });

        // 2️⃣ Authenticated user (SENDER)
        String email = (String) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        User sender = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        // 3️⃣ Receiver
        User receiver = userRepository.findById(request.getToUserId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        if (sender.getId().equals(receiver.getId())) {
            throw new RuntimeException("Cannot transfer to self");
        }

        // 4️⃣ LOCK wallets (DB-level lock)
        Wallet senderWallet = walletRepository
                .findByIdForUpdate(
                        walletRepository.findByUserId(sender.getId())
                                .orElseThrow().getId()
                )
                .orElseThrow();

        Wallet receiverWallet = walletRepository
                .findByIdForUpdate(
                        walletRepository.findByUserId(receiver.getId())
                                .orElseThrow().getId()
                )
                .orElseThrow();

        // 5️⃣ Balance check
        if (senderWallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // 6️⃣ Update balances
        senderWallet.setBalance(
                senderWallet.getBalance().subtract(request.getAmount())
        );

        receiverWallet.setBalance(
                receiverWallet.getBalance().add(request.getAmount())
        );

        walletRepository.save(senderWallet);
        walletRepository.save(receiverWallet);

        // 7️⃣ Save transaction
        Transaction tx = new Transaction();
        tx.setFromWallet(senderWallet);
        tx.setToWallet(receiverWallet);
        tx.setAmount(request.getAmount());
        tx.setType("TRANSFER");
        tx.setStatus("SUCCESS");
        tx.setIdempotencyKey(idempotencyKey);
        tx.setCreatedAt(LocalDateTime.now());

        transactionRepository.save(tx);
    }

    
    public Wallet getMyWallet() {

        String email = (String) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
    }
    
    public Page<Transaction> getMyTransactions(Pageable pageable) {

        String email = (String) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        return transactionRepository
                .findAllByWallet(wallet, pageable);


    }


}
