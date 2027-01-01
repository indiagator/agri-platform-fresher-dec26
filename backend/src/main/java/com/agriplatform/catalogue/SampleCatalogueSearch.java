package com.agriplatform.catalogue;

import com.agriplatform.catalogue.api.Products;
import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.SearchProvider;
import com.agriplatform.shared.SummaryProvider;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Sample search and dashboard figures for the catalogue (docs/contracts.md, section 2).
 * <b>Group 7: delete this class in the same pull request that adds the real ones.</b>
 */
@Component
class SampleCatalogueSearch implements SearchProvider, SummaryProvider {

    private final SampleProducts products;
    private final CurrentUser currentUser;

    SampleCatalogueSearch(SampleProducts products, CurrentUser currentUser) {
        this.products = products;
        this.currentUser = currentUser;
    }

    @Override
    public String module() { return "catalogue"; }

    @Override
    public List<Hit> search(String text, int limit) {
        if (text == null || text.isBlank()) return List.of();
        return products.matching(text, null, null).stream().limit(limit)
                .map(p -> new Hit("PRODUCT", p.id(), p.name(), p.category() + ", grade " + p.grade(), "/catalogue/products/" + p.id()))
                .toList();
    }

    @Override
    public List<Figure> summary() {
        try {
            currentUser.companyId();
        } catch (ApiException noCompany) {
            return List.of();
        }
        long onOffer = products.matching(null, null, null).stream().filter(p -> p.status() == Products.Status.ACTIVE).count();
        return List.of(new Figure("Products on offer", String.valueOf(onOffer), "/catalogue/products"));
    }
}
