package com.agriplatform.logistics;

import com.agriplatform.DatabaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** docs/contracts.md, section 6: Logistics' sample answers; the detail adds the steps. */
@DatabaseTest
class SampleLogisticsWebTest {

    private static final String METRO = "00000005-0000-4000-8000-000000000202";

    @Autowired private MockMvc web;

    @Test
    void theBuyerSeesTheShipment_withItsFreight() throws Exception {
        web.perform(get("/api/v1/logistics/shipments").header("X-Company-Id", METRO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].freightMinor").value(50000));
    }

    @Test
    void theDetail_hasTheShipmentsFieldsAndSixSteps() throws Exception {
        web.perform(get("/api/v1/logistics/shipments/00000002-0000-4000-8000-000000000101").header("X-Company-Id", METRO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deliveryCity").value("Noida"))
                .andExpect(jsonPath("$.steps.length()").value(6))
                .andExpect(jsonPath("$.steps[3].status").value("AT_CUSTOMS"));
    }
}
