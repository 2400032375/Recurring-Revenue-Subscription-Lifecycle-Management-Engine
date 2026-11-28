package com.klu.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.klu.entity.SubscriptionPlan;
import com.klu.repository.SubscriptionPlanRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final SubscriptionPlanRepository subscriptionPlanRepository;

    public DataInitializer(SubscriptionPlanRepository subscriptionPlanRepository) {
        this.subscriptionPlanRepository = subscriptionPlanRepository;
    }

    @Override
    public void run(String... args) {

        if (subscriptionPlanRepository.count() == 0) {

            subscriptionPlanRepository.save(
                new SubscriptionPlan("Basic", 299.0, 30)
            );

            subscriptionPlanRepository.save(
                new SubscriptionPlan("Pro", 599.0, 30)
            );

            subscriptionPlanRepository.save(
                new SubscriptionPlan("Premium", 999.0, 90)
            );

            System.out.println("======================================");
            System.out.println("Subscription plans initialized");
            System.out.println("Basic   - Rs.299 - 30 days");
            System.out.println("Pro     - Rs.599 - 30 days");
            System.out.println("Premium - Rs.999 - 90 days");
            System.out.println("======================================");
        }
    }
}