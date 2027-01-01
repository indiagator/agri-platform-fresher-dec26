package com.agriplatform.integration;

import com.agriplatform.DatabaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** docs/contracts.md, section 6: search asks every module; the dashboard collects every module's figures. */
@DatabaseTest
class SearchAndDashboardWebTest {

    private static final String METRO = "00000005-0000-4000-8000-000000000202";

    @Autowired private MockMvc web;

    @Test
    void peas_isFoundInTheCatalogueAndInOrders() throws Exception {
        web.perform(get("/api/v1/integration/search?q=peas").header("X-Company-Id", METRO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groups[0].module").value("catalogue"))
                .andExpect(jsonPath("$.groups[0].hits[0].type").value("PRODUCT"))
                .andExpect(jsonPath("$.groups[1].module").value("orders"));
    }

    @Test
    void oneLetter_answersNoGroups() throws Exception {
        web.perform(get("/api/v1/integration/search?q=p"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.groups").isEmpty());
    }

    @Test
    void theDashboard_needsAChosenCompany() throws Exception {
        web.perform(get("/api/v1/integration/dashboard"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.groups").isEmpty());
        web.perform(get("/api/v1/integration/dashboard").header("X-Company-Id", METRO))
                .andExpect(status().isOk()).andExpect(jsonPath("$.groups[0].module").value("core"));
    }
}
