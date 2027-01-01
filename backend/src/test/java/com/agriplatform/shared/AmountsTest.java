package com.agriplatform.shared;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** docs/contracts.md, sections 2 and 7: every group gets the same sums. */
class AmountsTest {

    @Test
    void theSampleOrdersAddUpAsThePageSays() {
        long order1 = Amounts.times(2_500, new BigDecimal("500"));
        long order2 = Amounts.times(3_200, new BigDecimal("1000.000"));
        assertThat(order1).isEqualTo(1_250_000);
        assertThat(order2).isEqualTo(3_200_000);

        // INV-000001: the peas and 50,000 of freight, then 5% tax on that subtotal, once.
        BigDecimal tax = new BigDecimal("5.00");
        long subtotal = order1 + Amounts.times(50_000, BigDecimal.ONE);
        assertThat(subtotal).isEqualTo(1_300_000);
        assertThat(Amounts.percent(subtotal, tax)).isEqualTo(65_000);
        assertThat(subtotal + Amounts.percent(subtotal, tax)).isEqualTo(1_365_000);
        assertThat(1_365_000 - 500_000 + 0).isEqualTo(865_000);

        // ORD-000002, if it were invoiced with no freight.
        assertThat(order2 + Amounts.percent(order2, tax)).isEqualTo(3_360_000);
    }

    @Test
    void halfAPaisaGoesUp_lessGoesDown() {
        assertThat(Amounts.times(333, new BigDecimal("0.5"))).isEqualTo(167);      // 166.5
        assertThat(Amounts.times(2_500, new BigDecimal("0.001"))).isEqualTo(3);    // 2.5
        assertThat(Amounts.times(2_500, new BigDecimal("0.0004"))).isEqualTo(1);   // 1.0
        assertThat(Amounts.times(1_000, new BigDecimal("0.0014"))).isEqualTo(1);   // 1.4
        assertThat(Amounts.percent(10, new BigDecimal("5"))).isEqualTo(1);         // 0.5
        assertThat(Amounts.percent(9, new BigDecimal("5"))).isEqualTo(0);          // 0.45
        assertThat(Amounts.percent(1_999, new BigDecimal("12.5"))).isEqualTo(250); // 249.875
    }

    @Test
    void anAnswerTooLargeForALong_isRefused_notWrappedRound() {
        assertThatThrownBy(() -> Amounts.times(Long.MAX_VALUE, new BigDecimal("2"))).isInstanceOf(ArithmeticException.class);
        assertThatThrownBy(() -> Amounts.percent(Long.MAX_VALUE, new BigDecimal("200"))).isInstanceOf(ArithmeticException.class);
    }

    @Test
    void zeroStaysZero() {
        assertThat(Amounts.times(2_500, BigDecimal.ZERO)).isZero();
        assertThat(Amounts.percent(0, new BigDecimal("5"))).isZero();
    }
}
