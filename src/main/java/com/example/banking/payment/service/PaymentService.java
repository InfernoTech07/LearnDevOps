package com.example.banking.payment.service;

import com.example.banking.payment.dto.PaymentRequest;
import com.example.banking.payment.dto.PaymentResponse;

public interface PaymentService {

    PaymentResponse transferPayment(PaymentRequest request);

}
