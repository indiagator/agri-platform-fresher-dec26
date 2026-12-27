package com.agriplatform.shared;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

/** docs/contracts.md, section 6: 401 UNAUTHORIZED comes out in the agreed error shape. */
class ApiExceptionTest {

    @Test
    void unauthorized_isA401_inTheAgreedShape() {
        ApiException e = ApiException.unauthorized();
        assertThat(e.status()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(e.error()).isEqualTo("UNAUTHORIZED");

        var answer = new ErrorHandler().handle(e);
        assertThat(answer.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(answer.getBody().error()).isEqualTo("UNAUTHORIZED");
        assertThat(answer.getBody().message()).isNotBlank();
        assertThat(answer.getBody().timestamp()).isNotNull();
    }
}
