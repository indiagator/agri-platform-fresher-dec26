package com.agriplatform.manpower;

import com.agriplatform.DatabaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** docs/contracts.md, section 6: Manpower's sample answers. Open jobs need no company. */
@DatabaseTest
class SampleManpowerWebTest {

    @Autowired private MockMvc web;

    @Test
    void theOpenJobs_andAWorkersNameFromCore() throws Exception {
        web.perform(get("/api/v1/manpower/jobs?country=RU"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2));
        web.perform(get("/api/v1/manpower/workers?skill=Irrigation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.items[0].fullName").value("Sample Worker 3"));
    }
}
