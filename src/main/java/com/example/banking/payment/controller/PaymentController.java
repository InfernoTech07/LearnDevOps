package com.example.banking.payment.controller;


import com.example.banking.payment.dto.PaymentRequest;
import com.example.banking.payment.dto.PaymentResponse;
import com.example.banking.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
//added payment feature
    @Autowired
    private PaymentService paymentService;

    // Transfer money between two accounts which will be debit and credit feature
    @PostMapping("/transfer")
    public ResponseEntity<PaymentResponse> transferPayment(
            @Valid @RequestBody PaymentRequest request) {

        PaymentResponse response =
                paymentService.transferPayment(request);

        return new ResponseEntity<>(
                response, HttpStatus.CREATED);
    }
}

