package com.eventsphere.model.ticket;

/**
 * Immutable pricing breakdown record for transparent checkout summaries.
 */
public record PriceBreakdown(
        double baseAmount,
        double discountAmount,
        double gatewayFee,
        double finalAmount,
        String pricingStrategyName) {}
