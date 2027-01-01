package com.agriplatform.shared;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

/** docs/contracts.md, section 6: a shared code comes out with its agreed status. */
class ErrorCodeTest {

    @Test
    void theBillingCodes_are409() {
        ApiException e = ApiException.of(ErrorCode.INVOICE_ALREADY_ISSUED, "The invoice is already issued");
        assertThat(e.status()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(e.error()).isEqualTo("INVOICE_ALREADY_ISSUED");
        assertThat(ErrorCode.CURRENCY_MISMATCH.status()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(ErrorCode.COMPANY_REQUIRED.status()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
