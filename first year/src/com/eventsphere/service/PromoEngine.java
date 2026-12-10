package com.eventsphere.service;

import com.eventsphere.exception.InvalidPromoCodeException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Validates and calculates promotional discounts using a lookup table.
 */
public final class PromoEngine {
    private static final Map<String, Double> PROMO_RATES;

    static {
        Map<String, Double> map = new LinkedHashMap<>();
        map.put("CAMPUS20", 0.20);
        map.put("EARLY15", 0.15);
        map.put("JAVA10", 0.10);
        map.put("VIP25", 0.25);
        PROMO_RATES = Collections.unmodifiableMap(map);
    }

    private PromoEngine() {}

    public static double resolveDiscountRate(String promoCode) throws InvalidPromoCodeException {
        if (promoCode == null || promoCode.trim().isEmpty()) {
            return 0.0;
        }
        String normalized = promoCode.trim().toUpperCase();
        Double rate = PROMO_RATES.get(normalized);
        if (rate == null) {
            throw new InvalidPromoCodeException(promoCode);
        }
        return rate;
    }

    public static Map<String, Double> getAvailablePromos() {
        return PROMO_RATES;
    }
}
