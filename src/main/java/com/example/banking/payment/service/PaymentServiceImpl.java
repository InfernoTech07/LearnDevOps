package com.example.banking.payment.service;


import com.example.banking.account.entity.Account;
import com.example.banking.account.repository.AccountRepository;
import com.example.banking.payment.dto.PaymentRequest;
import com.example.banking.payment.dto.PaymentResponse;
import com.example.banking.payment.entity.Payment;
import com.example.banking.payment.repository.PaymentRepository;
import com.example.banking.transaction.entity.BankTransaction;
import com.example.banking.transaction.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final AccountRepository accountRepository;
    private final PaymentRepository paymentRepository;
    private final TransactionRepository transactionRepository;

    public PaymentServiceImpl(
            AccountRepository accountRepository,
            PaymentRepository paymentRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.paymentRepository = paymentRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional
    public PaymentResponse transferPayment(PaymentRequest request) {

        // 1. Validate payment
        if (request.getAmount() == null ||
                request.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than zero");
        }

        if (request.getSenderAccountId().equals(request.getReceiverAccountId())) {
            throw new RuntimeException("Sender and receiver cannot be the same");
        }

        // 2. Lock accounts in ascending ID order
        Long firstId = Math.min(
                request.getSenderAccountId(),
                request.getReceiverAccountId());

        Long secondId = Math.max(
                request.getSenderAccountId(),
                request.getReceiverAccountId());

        Account firstAccount = accountRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + firstId));

        Account secondAccount = accountRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + secondId));

        Account sender;
        Account receiver;

        if (firstAccount.getId().equals(request.getSenderAccountId())) {
            sender = firstAccount;
            receiver = secondAccount;
        } else {
            sender = secondAccount;
            receiver = firstAccount;
        }

        // 3. Validate account status
        if (!"ACTIVE".equalsIgnoreCase(sender.getStatus())) {
            throw new RuntimeException("Sender account is not active");
        }

        if (!"ACTIVE".equalsIgnoreCase(receiver.getStatus())) {
            throw new RuntimeException("Receiver account is not active");
        }

        // 4. Check sufficient balance
        if (sender.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // 5. Debit sender and credit receiver
        sender.setBalance(sender.getBalance().subtract(request.getAmount()));
        receiver.setBalance(receiver.getBalance().add(request.getAmount()));

        accountRepository.save(sender);
        accountRepository.save(receiver);

        // 6. Create payment
        Payment payment = new Payment();

        payment.setTransactionReference(
                "PAY-" + UUID.randomUUID().toString()
                        .replace("-", "").toUpperCase());

        payment.setSenderAccount(sender);
        payment.setReceiverAccount(receiver);
        payment.setAmount(request.getAmount());
        payment.setStatus("SUCCESS");
        payment.setDescription(request.getDescription());

        Payment savedPayment = paymentRepository.save(payment);

        // 7. Create sender DEBIT transaction
        BankTransaction debit = new BankTransaction();

        debit.setAccount(sender);
        debit.setPayment(savedPayment);
        debit.setTransactionType("DEBIT");
        debit.setAmount(request.getAmount());
        debit.setBalanceAfter(sender.getBalance());
        debit.setStatus("SUCCESS");
        debit.setDescription(request.getDescription());

        // 8. Create receiver CREDIT transaction
        BankTransaction credit = new BankTransaction();

        credit.setAccount(receiver);
        credit.setPayment(savedPayment);
        credit.setTransactionType("CREDIT");
        credit.setAmount(request.getAmount());
        credit.setBalanceAfter(receiver.getBalance());
        credit.setStatus("SUCCESS");
        credit.setDescription(request.getDescription());

        // 9. Save both ledger entries
        transactionRepository.save(debit);
        transactionRepository.save(credit);

        // 10. Prepare response
        PaymentResponse response = new PaymentResponse();

        response.setId(savedPayment.getId());
        response.setTransactionReference(
                savedPayment.getTransactionReference());
        response.setSenderAccountId(sender.getId());
        response.setReceiverAccountId(receiver.getId());
        response.setAmount(savedPayment.getAmount());
        response.setStatus(savedPayment.getStatus());
        response.setDescription(savedPayment.getDescription());
        response.setCreatedAt(savedPayment.getCreatedAt());

        return response;
    }
}
