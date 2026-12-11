package com.example.banking.payment.repository;

import com.example.banking.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Find payment using transaction reference
    Optional<Payment> findByTransactionReference(String transactionReference);

    // Get all payments sent from an account
    List<Payment> findBySenderAccountId(Long senderAccountId);

    // Get all payments received by an account
    List<Payment> findByReceiverAccountId(Long receiverAccountId);

}
