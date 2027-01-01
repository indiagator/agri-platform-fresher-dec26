package com.agriplatform.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** The only place money is rounded: to the nearest paisa or kopeck, half goes up (docs/contracts.md, section 2). */
public final class Amounts {

    private Amounts() {}

    /** A unit price times a quantity, for example a line total. Throws ArithmeticException if the answer does not fit a long. */
    public static long times(long unitPriceMinor, BigDecimal quantity) {
        return BigDecimal.valueOf(unitPriceMinor).multiply(quantity).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    /** A percent of an amount, for example 5% tax. Throws ArithmeticException if the answer does not fit a long. */
    public static long percent(long amountMinor, BigDecimal percent) {
        return BigDecimal.valueOf(amountMinor).multiply(percent).movePointLeft(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }
}
