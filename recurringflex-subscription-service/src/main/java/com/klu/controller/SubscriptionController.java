package com.klu.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.klu.entity.SubscriptionPlan;
import com.klu.service.SubscriptionService;
import com.klu.service.SubscriptionService.SubscriptionResponse;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(
            SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    // --------------------------------------------------
    // GET ALL PLANS
    // --------------------------------------------------

    @GetMapping("/plans")
    public List<SubscriptionPlan> getPlans() {

        return subscriptionService.getPlans();
    }

    // --------------------------------------------------
    // CREATE SUBSCRIPTION
    // --------------------------------------------------

    @PostMapping
    public SubscriptionResponse createSubscription(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody CreateSubscriptionRequest request) {

        Long userId = Long.valueOf(jwt.getSubject());

        return subscriptionService.createSubscription(
                userId,
                request.planId(),
                request.autoRenew()
        );
    }

    // --------------------------------------------------
    // GET MY SUBSCRIPTIONS
    // --------------------------------------------------

    @GetMapping("/my")
    public List<SubscriptionResponse> getMySubscriptions(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.valueOf(jwt.getSubject());

        return subscriptionService.getUserSubscriptions(userId);
    }

    // --------------------------------------------------
    // GET ONE SUBSCRIPTION
    // --------------------------------------------------

    @GetMapping("/{id}")
    public SubscriptionResponse getSubscription(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id) {

        Long userId = Long.valueOf(jwt.getSubject());

        return subscriptionService.getSubscription(
                id,
                userId
        );
    }

    // --------------------------------------------------
    // RENEW
    // --------------------------------------------------

    @PostMapping("/{id}/renew")
    public SubscriptionResponse renew(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id) {

        Long userId = Long.valueOf(jwt.getSubject());

        return subscriptionService.renew(
                id,
                userId
        );
    }

    // --------------------------------------------------
    // CANCEL
    // --------------------------------------------------

    @PostMapping("/{id}/cancel")
    public SubscriptionResponse cancel(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id) {

        Long userId = Long.valueOf(jwt.getSubject());

        return subscriptionService.cancel(
                id,
                userId
        );
    }

    // --------------------------------------------------
    // FORCE EXPIRE
    // --------------------------------------------------

    @PostMapping("/{id}/force-expire")
    public SubscriptionResponse forceExpire(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id) {

        Long userId = Long.valueOf(jwt.getSubject());

        return subscriptionService.forceExpire(
                id,
                userId
        );
    }

    // --------------------------------------------------
    // REQUEST DTO
    // --------------------------------------------------

    public record CreateSubscriptionRequest(
            Long planId,
            Boolean autoRenew
    ) {
    }
}