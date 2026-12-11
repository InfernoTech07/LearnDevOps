package com.example.banking.transaction.service;


import com.example.banking.transaction.dto.TransactionResponse;

import java.util.List;

public interface TransactionService {

    List<TransactionResponse> getTransactionsByAccountId(Long accountId);

    List<TransactionResponse> getTransactionsByPaymentId(Long paymentId);
}

