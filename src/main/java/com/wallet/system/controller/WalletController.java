package com.wallet.system.controller;

import com.wallet.system.dto.TransferRequest;
import com.wallet.system.service.WalletService;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/add")
    public ResponseEntity<String> addMoney(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestParam BigDecimal amount
    ) {
        walletService.addMoney(idempotencyKey, amount);
        return ResponseEntity.ok("Money added successfully");
    }
    @PostMapping("/transfer")
    public ResponseEntity<String> transferMoney(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody TransferRequest request
    ) {
        walletService.transfer(idempotencyKey, request);
        return ResponseEntity.ok("Transfer successful");
    }
    
    @GetMapping
    public ResponseEntity<?> getWallet() {
        return ResponseEntity.ok(walletService.getMyWallet());
    }
    
    @GetMapping("/transactions")
    public ResponseEntity<?> getTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return ResponseEntity.ok(
                walletService.getMyTransactions(PageRequest.of(page, size))
        );
    }



}
