package com.klu.controller;

import java.util.UUID;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @PostMapping("/charge")
    public PaymentResponse charge(
            @RequestBody PaymentRequest request) {

        String paymentId =
                "PAY-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();

        return new PaymentResponse(
                paymentId,
                "SUCCESS",
                request.amount(),
                "Mock payment processed successfully"
        );
    }

    public record PaymentRequest(
            Long userId,
            Double amount
    ) {}

    public record PaymentResponse(
            String paymentId,
            String status,
            Double amount,
            String message
    ) {}
}