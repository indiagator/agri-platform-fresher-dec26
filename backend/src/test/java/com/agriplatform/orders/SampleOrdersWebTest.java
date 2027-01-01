package com.agriplatform.orders;

import com.agriplatform.DatabaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** docs/contracts.md, section 6: Orders' sample answers, for the chosen company only. */
@DatabaseTest
class SampleOrdersWebTest {

    private static final String METRO = "00000005-0000-4000-8000-000000000202";
    private static final String MACHINES = "00000005-0000-4000-8000-000000000203";

    @Autowired private MockMvc web;

    @Test
    void theBuyerSeesBothOrders_newestFirst() throws Exception {
        web.perform(get("/api/v1/orders/orders").header("X-Company-Id", METRO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.items[0].orderNumber").value("ORD-000002"))
                .andExpect(jsonPath("$.items[1].createdAt").value("2026-12-01T06:30:00Z"));
    }

    @Test
    void withNoCompany_itIsCompanyRequired_andSomeoneElsesOrderIsNotFound() throws Exception {
        web.perform(get("/api/v1/orders/orders"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("COMPANY_REQUIRED"));
        web.perform(get("/api/v1/orders/orders/00000004-0000-4000-8000-000000000301").header("X-Company-Id", MACHINES))
                .andExpect(status().isNotFound());
    }
}
