package com.atm.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;

/** Formats amounts consistently, e.g. "Rs. 25,000.00". */
public final class Money {

    private Money() {
    }

    public static String format(BigDecimal amount) {
        return "Rs. " + new DecimalFormat("#,##0.00").format(amount);
    }
}
