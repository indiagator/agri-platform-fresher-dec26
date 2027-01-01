package com.agriplatform.documents;

import com.agriplatform.documents.api.TradeDocuments.Status;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.SearchProvider;
import com.agriplatform.shared.SummaryProvider;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Sample search and dashboard figures for Documents (docs/contracts.md, section 2): only the chosen company's documents.
 * <b>Group 1: delete this class in the same pull request that adds the real ones.</b>
 */
@Component
class SampleDocumentsSearch implements SearchProvider, SummaryProvider {

    private final SampleTradeDocuments documents;

    SampleDocumentsSearch(SampleTradeDocuments documents) { this.documents = documents; }

    @Override
    public String module() { return "documents"; }

    @Override
    public List<Hit> search(String text, int limit) {
        if (text == null || text.isBlank()) return List.of();
        String q = text.strip().toLowerCase();
        try {
            return documents.myDocuments(null, null).stream()
                    .map(d -> new Hit("TRADE_DOCUMENT", d.id(), documents.title(d), d.status().name(), "/documents/trade-documents/" + d.id()))
                    .filter(h -> h.title().toLowerCase().contains(q)).limit(limit).toList();
        } catch (ApiException noCompany) {
            return List.of();
        }
    }

    @Override
    public List<Figure> summary() {
        try {
            int missing = documents.myDocuments(null, Status.MISSING).size();
            int toReview = documents.myDocuments(null, Status.UPLOADED).size();
            return List.of(new Figure("Documents missing", String.valueOf(missing), "/documents/trade-documents?status=MISSING"),
                    new Figure("Documents to review", String.valueOf(toReview), "/documents/trade-documents?status=UPLOADED"));
        } catch (ApiException noCompany) {
            return List.of();
        }
    }
}
