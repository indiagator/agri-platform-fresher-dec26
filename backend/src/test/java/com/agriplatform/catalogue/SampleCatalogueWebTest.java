package com.agriplatform.catalogue;

import com.agriplatform.DatabaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** docs/contracts.md, section 6: the catalogue's sample answers. A HIDDEN product is seen only by its seller. */
@DatabaseTest
class SampleCatalogueWebTest {

    private static final String FARM = "00000005-0000-4000-8000-000000000201";

    @Autowired private MockMvc web;

    @Test
    void aBuyerSeesTheThreeActiveProducts_theSellerAllFour() throws Exception {
        web.perform(get("/api/v1/catalogue/products"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(3));
        web.perform(get("/api/v1/catalogue/products").header("X-Company-Id", FARM))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(4));
    }

    @Test
    void aHiddenProductIsNotFound_forABuyer() throws Exception {
        web.perform(get("/api/v1/catalogue/products/00000007-0000-4000-8000-000000000104"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }
}
