package com.agriplatform.billing;

import com.agriplatform.DatabaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** docs/contracts.md, sections 3.8 and 6: Billing's sample answers, the statement and the platform admin's audit view. */
@DatabaseTest
class SampleBillingWebTest {

    private static final String METRO = "00000005-0000-4000-8000-000000000202";

    @Autowired private MockMvc web;

    @Test
    void theBuyerSeesTheInvoice_andOwes865000() throws Exception {
        web.perform(get("/api/v1/billing/invoices").header("X-Company-Id", METRO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].totalMinor").value(1365000))
                .andExpect(jsonPath("$.items[0].paymentStatus").value("PART_PAID"));
        web.perform(get("/api/v1/billing/statement").header("X-Company-Id", METRO))
                .andExpect(status().isOk()).andExpect(jsonPath("$.balanceMinor").value(865000));
    }

    @Test
    void onlyThePlatformAdmin_readsTheAudit() throws Exception {
        web.perform(get("/api/v1/billing/audit/invoices"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.error").value("FORBIDDEN"));
        web.perform(get("/api/v1/billing/audit/invoices/00000008-0000-4000-8000-000000000101")
                        .header("X-Sample-User", "00000005-0000-4000-8000-000000000110"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(2))
                .andExpect(jsonPath("$.payments[0].reference").value("SAMPLE-UPI-0001"));
    }
}
