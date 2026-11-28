package com.klu.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.klu.client.PaymentClient;
import com.klu.entity.Subscription;
import com.klu.entity.SubscriptionPlan;
import com.klu.repository.SubscriptionPlanRepository;
import com.klu.repository.SubscriptionRepository;

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final PaymentClient paymentClient;

    public SubscriptionService(
            SubscriptionRepository subscriptionRepository,
            SubscriptionPlanRepository subscriptionPlanRepository,
            PaymentClient paymentClient) {

        this.subscriptionRepository = subscriptionRepository;
        this.subscriptionPlanRepository = subscriptionPlanRepository;
        this.paymentClient = paymentClient;
    }

    // --------------------------------------------------
    // GET ALL SUBSCRIPTION PLANS
    // --------------------------------------------------

    public List<SubscriptionPlan> getPlans() {

        return subscriptionPlanRepository.findAll();
    }

    // --------------------------------------------------
    // CREATE SUBSCRIPTION
    // --------------------------------------------------

    public SubscriptionResponse createSubscription(
            Long userId,
            Long planId,
            Boolean autoRenew) {

        // Find the selected plan
        SubscriptionPlan plan = subscriptionPlanRepository
                .findById(planId)
                .orElseThrow(() ->
                        new RuntimeException("Subscription plan not found"));

        // Make payment
        PaymentClient.PaymentRequest paymentRequest =
                new PaymentClient.PaymentRequest(
                        userId,
                        plan.getPrice()
                );

        PaymentClient.PaymentResponse paymentResponse =
                paymentClient.charge(paymentRequest);

        // Check payment status
        if (!"SUCCESS".equalsIgnoreCase(paymentResponse.status())) {

            throw new RuntimeException(
                    "Payment failed: " + paymentResponse.message()
            );
        }

        // Create subscription
        LocalDate startDate = LocalDate.now();

        LocalDate endDate = startDate.plusDays(
                plan.getDurationDays()
        );

        Subscription subscription = new Subscription();

        subscription.setUserId(userId);
        subscription.setPlanId(planId);
        subscription.setStartDate(startDate);
        subscription.setEndDate(endDate);
        subscription.setStatus("ACTIVE");
        subscription.setAutoRenew(
                autoRenew != null && autoRenew
        );

        // Save subscription
        Subscription savedSubscription =
                subscriptionRepository.save(subscription);

        return toResponse(
                savedSubscription,
                plan,
                paymentResponse.paymentId()
        );
    }

    // --------------------------------------------------
    // GET USER SUBSCRIPTIONS
    // --------------------------------------------------

    public List<SubscriptionResponse> getUserSubscriptions(
            Long userId) {

        return subscriptionRepository
                .findByUserId(userId)
                .stream()
                .map(subscription -> {

                    SubscriptionPlan plan =
                            subscriptionPlanRepository
                                    .findById(subscription.getPlanId())
                                    .orElse(null);

                    return toResponse(
                            subscription,
                            plan,
                            null
                    );
                })
                .toList();
    }

    // --------------------------------------------------
    // RENEW SUBSCRIPTION
    // --------------------------------------------------

    public SubscriptionResponse renew(
            Long subscriptionId,
            Long userId) {

        Subscription subscription =
                getOwnedSubscription(
                        subscriptionId,
                        userId
                );

        SubscriptionPlan plan =
                subscriptionPlanRepository
                        .findById(subscription.getPlanId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Subscription plan not found"
                                ));

        // Make renewal payment
        PaymentClient.PaymentRequest paymentRequest =
                new PaymentClient.PaymentRequest(
                        userId,
                        plan.getPrice()
                );

        PaymentClient.PaymentResponse paymentResponse =
                paymentClient.charge(paymentRequest);

        if (!"SUCCESS".equalsIgnoreCase(paymentResponse.status())) {

            throw new RuntimeException(
                    "Renewal payment failed: "
                    + paymentResponse.message()
            );
        }

        // Extend from the later of:
        // current end date OR today

        LocalDate baseDate = subscription.getEndDate()
                .isAfter(LocalDate.now())
                    ? subscription.getEndDate()
                    : LocalDate.now();

        LocalDate newEndDate =
                baseDate.plusDays(plan.getDurationDays());

        subscription.setEndDate(newEndDate);
        subscription.setStatus("ACTIVE");

        Subscription savedSubscription =
                subscriptionRepository.save(subscription);

        return toResponse(
                savedSubscription,
                plan,
                paymentResponse.paymentId()
        );
    }

    // --------------------------------------------------
    // CANCEL SUBSCRIPTION
    // --------------------------------------------------

    public SubscriptionResponse cancel(
            Long subscriptionId,
            Long userId) {

        Subscription subscription =
                getOwnedSubscription(
                        subscriptionId,
                        userId
                );

        subscription.setStatus("CANCELLED");
        subscription.setAutoRenew(false);

        Subscription savedSubscription =
                subscriptionRepository.save(subscription);

        SubscriptionPlan plan =
                subscriptionPlanRepository
                        .findById(subscription.getPlanId())
                        .orElse(null);

        return toResponse(
                savedSubscription,
                plan,
                null
        );
    }

    // --------------------------------------------------
    // FORCE EXPIRE
    // --------------------------------------------------

    public SubscriptionResponse forceExpire(
            Long subscriptionId,
            Long userId) {

        Subscription subscription =
                getOwnedSubscription(
                        subscriptionId,
                        userId
                );

        /*
         * We intentionally set the end date to yesterday.
         *
         * The scheduler will detect that the subscription
         * has expired and will either:
         *
         * 1. Auto-renew it
         * 2. Mark it as EXPIRED
         */

        subscription.setEndDate(
                LocalDate.now().minusDays(1)
        );

        subscription.setStatus("ACTIVE");

        Subscription savedSubscription =
                subscriptionRepository.save(subscription);

        SubscriptionPlan plan =
                subscriptionPlanRepository
                        .findById(subscription.getPlanId())
                        .orElse(null);

        return toResponse(
                savedSubscription,
                plan,
                null
        );
    }

    // --------------------------------------------------
    // GET ONE SUBSCRIPTION
    // --------------------------------------------------

    public SubscriptionResponse getSubscription(
            Long subscriptionId,
            Long userId) {

        Subscription subscription =
                getOwnedSubscription(
                        subscriptionId,
                        userId
                );

        SubscriptionPlan plan =
                subscriptionPlanRepository
                        .findById(subscription.getPlanId())
                        .orElse(null);

        return toResponse(
                subscription,
                plan,
                null
        );
    }

    // --------------------------------------------------
    // CHECK OWNERSHIP
    // --------------------------------------------------

    private Subscription getOwnedSubscription(
            Long subscriptionId,
            Long userId) {

        Subscription subscription =
                subscriptionRepository
                        .findById(subscriptionId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Subscription not found"
                                ));

        if (!subscription.getUserId().equals(userId)) {

            throw new RuntimeException(
                    "You are not allowed to access this subscription"
            );
        }

        return subscription;
    }

    // --------------------------------------------------
    // CONVERT ENTITY TO RESPONSE
    // --------------------------------------------------

    private SubscriptionResponse toResponse(
            Subscription subscription,
            SubscriptionPlan plan,
            String paymentId) {

        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getUserId(),
                plan != null ? plan.getName() : null,
                plan != null ? plan.getPrice() : null,
                subscription.getStartDate(),
                subscription.getEndDate(),
                subscription.getStatus(),
                subscription.getAutoRenew(),
                paymentId
        );
    }

    // --------------------------------------------------
    // RESPONSE DTO
    // --------------------------------------------------

    public record SubscriptionResponse(
            Long id,
            Long userId,
            String planName,
            Double price,
            LocalDate startDate,
            LocalDate endDate,
            String status,
            Boolean autoRenew,
            String paymentId
    ) {
    }
}