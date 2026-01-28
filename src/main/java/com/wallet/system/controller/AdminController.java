package com.wallet.system.controller;

import com.wallet.system.repository.TransactionRepository;
import com.wallet.system.repository.WalletRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public AdminController(WalletRepository walletRepository,
                           TransactionRepository transactionRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/wallets")
    public Object getAllWallets() {
        return walletRepository.findAll();
    }

    @GetMapping("/transactions")
    public Object getAllTransactions() {
        return transactionRepository.findAll();
    }
}
