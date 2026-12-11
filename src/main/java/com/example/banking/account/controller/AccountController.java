package com.example.banking.account.controller;



import com.example.banking.account.dto.AccountRequest;
import com.example.banking.account.dto.AccountResponse;
import com.example.banking.account.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class   AccountController {

    @Autowired
    private AccountService accountService;

    // 1. Create Account
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody AccountRequest request) {

        AccountResponse response = accountService.createAccount(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 2. Get Account By ID
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccountById(
            @PathVariable Long id) {

        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    // 3. Get Accounts By Customer ID
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<AccountResponse>> getAccountsByCustomerId(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                accountService.getAccountsByCustomerId(customerId));
    }

    // 4. Get Account By Account Number
    @GetMapping("/number/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccountByNumber(
            @PathVariable String accountNumber) {

        return ResponseEntity.ok(
                accountService.getAccountByNumber(accountNumber));
    }

    // 5. Check Account Balance
    @GetMapping("/number/{accountNumber}/balance")
    public ResponseEntity<AccountResponse> checkBalance(
            @PathVariable String accountNumber) {

        return ResponseEntity.ok(
                accountService.checkBalance(accountNumber));
    }
}

