
package com.bank.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bank.enums.AccountType;
import com.bank.model.Account;
import com.bank.service.AccountService;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = "*")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Create Account
    @PostMapping("/create/{customerId}")
    public ResponseEntity<Account> createAccount(
            @PathVariable Long customerId,
            @RequestParam AccountType accountType) {

        return ResponseEntity.ok(
                accountService.createAccount(customerId, accountType));
    }

    // Get Customer Accounts
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Account>> getCustomerAccounts(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                accountService.getCustomerAccounts(customerId));
    }

    // Get Account By Number
    @GetMapping("/{accountNumber}")
    public ResponseEntity<Account> getAccount(
            @PathVariable String accountNumber) {

        return ResponseEntity.ok(
                accountService.getAccountByNumber(accountNumber));
    }

    // Get Account Balance
    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BigDecimal> getBalance(
            @PathVariable String accountNumber) {

        return ResponseEntity.ok(
                accountService.getBalance(accountNumber));
    }

    // Close Account
    @PutMapping("/close/{customerId}/{accountNumber}")
    public ResponseEntity<Account> closeAccount(
            @PathVariable Long customerId,
            @PathVariable String accountNumber) {

        return ResponseEntity.ok(
                accountService.closeAccount(customerId, accountNumber));
    }
}
