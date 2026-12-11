package com.example.banking.account.service;


import com.example.banking.account.dto.AccountRequest;
import com.example.banking.account.dto.AccountResponse;
import com.example.banking.account.entity.Account;
import com.example.banking.account.repository.AccountRepository;
import com.example.banking.customer.entity.Customer;
import com.example.banking.customer.reppository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.math.BigDecimal;

@Service
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    // 1. Create Account
    @Override
    @Transactional
    public AccountResponse createAccount(AccountRequest request) {

        // Check customer exists
        Customer customer = customerRepository
                .findById(request.getCustomerId())
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        // Validate initial balance
        if (request.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Balance cannot be negative");
        }

        // Generate unique account number
        String accountNumber =
                UUID.randomUUID().toString().replace("-", "").toUpperCase();

        Account account = new Account();

        account.setAccountNumber(accountNumber);
        account.setCustomer(customer);
        account.setAccountType(request.getAccountType());
        account.setBalance(request.getBalance());
        account.setStatus("ACTIVE");

        Account savedAccount = accountRepository.save(account);

        return convertToResponse(savedAccount);
    }

    // 2. Get Account By ID
    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long id) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Account not found"));

        return convertToResponse(account);
    }

    // 3. Get Accounts By Customer ID
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByCustomerId(Long customerId) {

        // Verify customer exists
        customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        List<Account> accounts =
                accountRepository.findByCustomerId(customerId);

        return accounts.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // 4. Get Account By Account Number
    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountByNumber(String accountNumber) {

        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new RuntimeException("Account not found"));

        return convertToResponse(account);
    }

    // 5. Check Account Balance
    @Override
    @Transactional(readOnly = true)
    public AccountResponse checkBalance(String accountNumber) {

        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new RuntimeException("Account not found"));

        return convertToResponse(account);
    }

    // Entity to Response DTO conversion
    private AccountResponse convertToResponse(Account account) {

        AccountResponse response = new AccountResponse();

        response.setId(account.getId());
        response.setAccountNumber(account.getAccountNumber());
        response.setCustomerId(account.getCustomer().getId());
        response.setAccountType(account.getAccountType());
        response.setBalance(account.getBalance());
        response.setStatus(account.getStatus());
        response.setCreatedAt(account.getCreatedAt());

        return response;
    }
}

