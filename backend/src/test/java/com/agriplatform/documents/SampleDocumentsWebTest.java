package com.agriplatform.documents;

import com.agriplatform.DatabaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** docs/contracts.md, section 6: Documents' sample answers. */
@DatabaseTest
class SampleDocumentsWebTest {

    @Autowired private MockMvc web;

    @Test
    void ordTwosChecklist_hasOneUploadedAndFourMissing() throws Exception {
        web.perform(get("/api/v1/documents/trade-documents?orderId=00000004-0000-4000-8000-000000000302&status=MISSING")
                        .header("X-Company-Id", "00000005-0000-4000-8000-000000000201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.items[0].fileName").isEmpty());
    }

    @Test
    void theFiveDocumentTypes() throws Exception {
        web.perform(get("/api/v1/documents/document-types"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].code").value("PACKING_LIST"))
                .andExpect(jsonPath("$.total").value(5));
    }
}
