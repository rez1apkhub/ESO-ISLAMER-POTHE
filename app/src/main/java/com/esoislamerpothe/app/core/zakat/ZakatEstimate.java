package com.esoislamerpothe.app.core.zakat;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Arithmetic only: the user supplies eligible assets, deductible debts and chosen nisab. */
public final class ZakatEstimate {
    private static final BigDecimal RATE = new BigDecimal("0.025");
    private ZakatEstimate() {}

    public static BigDecimal parse(String input) {
        String value = input.trim();
        if (value.isEmpty()) return BigDecimal.ZERO;
        StringBuilder ascii = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c >= '০' && c <= '৯') ascii.append((char)('0' + c - '০'));
            else ascii.append(c);
        }
        // No scientific notation, grouping separators, negative values or more than two decimals.
        if (!ascii.toString().matches("[0-9]{1,15}(\\.[0-9]{1,2})?"))
            throw new IllegalArgumentException("Invalid amount");
        return new BigDecimal(ascii.toString());
    }

    public static BigDecimal net(BigDecimal assets, BigDecimal debts) {
        if (assets.signum() < 0 || debts.signum() < 0) throw new IllegalArgumentException("Negative amount");
        return assets.subtract(debts).max(BigDecimal.ZERO);
    }

    public static BigDecimal estimate(BigDecimal net, BigDecimal nisab, boolean confirmed) {
        if (net.signum() < 0 || nisab.signum() <= 0) throw new IllegalArgumentException("Invalid nisab/net");
        if (!confirmed || net.compareTo(nisab) < 0) return BigDecimal.ZERO.setScale(2);
        return net.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
    }
}
