package com.agriplatform.core;

import com.agriplatform.DatabaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** docs/contracts.md, sections 5 and 6: the sample answers of Core's web addresses. */
@DatabaseTest
class SampleCoreWebTest {

    @Autowired private MockMvc web;

    @Test
    void theCompaniesAreAPagedList() throws Exception {
        web.perform(get("/api/v1/core/companies?q=steppe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.items[0].name").value("Sunny Steppe Farm"));
    }

    @Test
    void me_saysWhetherThePersonIsAPlatformAdmin() throws Exception {
        web.perform(get("/api/v1/core/me").header("X-Sample-User", "00000005-0000-4000-8000-000000000110"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.platformAdmin").value(true))
                .andExpect(jsonPath("$.companies").isEmpty());
    }
}
