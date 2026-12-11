package com.example.banking.account.service;

import com.example.banking.account.dto.AccountRequest;
import com.example.banking.account.dto.AccountResponse;

import java.util.List;

public interface AccountService {

    AccountResponse createAccount(AccountRequest request);

    AccountResponse getAccountById(Long id);

    List<AccountResponse> getAccountsByCustomerId(Long customerId);

    AccountResponse getAccountByNumber(String accountNumber);

    AccountResponse checkBalance(String accountNumber);

}
