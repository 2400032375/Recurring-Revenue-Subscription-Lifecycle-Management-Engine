package com.klu.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
    name = "PAYMENT-SERVICE",
    configuration = com.klu.config.FeignConfig.class
)
public interface PaymentClient {

    @PostMapping("/api/payments/charge")
    PaymentResponse charge(@RequestBody PaymentRequest request);

    record PaymentRequest(
            Long userId,
            Double amount
    ) {
    }

    record PaymentResponse(
            String paymentId,
            String status,
            Double amount,
            String message
    ) {
    }
}