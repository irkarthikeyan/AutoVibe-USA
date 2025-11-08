package com.autovibe;

import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;

public class StripeCharger {
    static {
        Stripe.apiKey = "sk_test_51..."; // REPLACE WITH YOUR STRIPE SECRET KEY
    }

    public static void charge(String plate) {
        String customerId = Database.getCustomerId(plate);
        if (customerId == null) {
            System.out.println("No saved card for " + plate);
            return;
        }

        try {
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(1500L) // $15.00
                .setCurrency("usd")
                .setCustomer(customerId)
                .setPaymentMethod(Database.getPaymentMethodId(plate))
                .setOffSession(true)
                .setConfirm(true)
                .build();

            PaymentIntent intent = PaymentIntent.create(params);
            System.out.println("CHARGED $15 → " + plate + " | " + intent.getId());
        } catch (Exception e) {
            System.out.println("Charge failed: " + e.getMessage());
        }
    }
}
