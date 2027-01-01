package com.agriplatform.machinery;

import com.agriplatform.DatabaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** docs/contracts.md, section 6: Machinery's sample answers. Bookings are seen by the renter and the machine's owner. */
@DatabaseTest
class SampleMachineryWebTest {

    @Autowired private MockMvc web;

    @Test
    void theMachines_andTheOwnersRequestToAnswer() throws Exception {
        web.perform(get("/api/v1/machinery/machines"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2));
        web.perform(get("/api/v1/machinery/bookings?status=REQUESTED").header("X-Company-Id", "00000005-0000-4000-8000-000000000203"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].totalMinor").value(15000000));
    }
}
