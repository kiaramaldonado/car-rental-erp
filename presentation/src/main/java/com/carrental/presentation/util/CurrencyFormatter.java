package com.carrental.presentation.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class CurrencyFormatter {

    public static final Locale ES_ES = new Locale("es", "ES");

    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(ES_ES);

    private CurrencyFormatter() {}

    public static String format(BigDecimal amount) {
        if (amount == null) return CURRENCY_FORMAT.format(0);
        return CURRENCY_FORMAT.format(amount);
    }

    public static String format(double amount) {
        return CURRENCY_FORMAT.format(amount);
    }
}
