package com.agriplatform.integration;

import com.agriplatform.shared.SearchProvider;
import com.agriplatform.shared.SearchProvider.Hit;
import com.agriplatform.shared.SummaryProvider;
import com.agriplatform.shared.SummaryProvider.Figure;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Search and the dashboard (docs/contracts.md, sections 2 and 6). Spring hands us every module's {@link SearchProvider} and
 * {@link SummaryProvider}, so a module joins by adding a bean: nothing changes here.
 */
@Service
class IntegrationService {

    static final int MIN_LENGTH = 2;
    static final int HITS_PER_MODULE = 5;
    static final int FIGURES_PER_MODULE = 3;

    /** The menu's order; a module not on it comes last. */
    private static final List<String> ORDER =
            List.of("core", "catalogue", "orders", "documents", "logistics", "manpower", "machinery", "billing");

    record SearchAnswer(List<SearchGroup> groups) {}

    record SearchGroup(String module, List<Hit> hits) {}

    record DashboardAnswer(List<DashboardGroup> groups) {}

    record DashboardGroup(String module, List<Figure> figures) {}

    private final List<SearchProvider> searchProviders;
    private final List<SummaryProvider> summaryProviders;

    IntegrationService(List<SearchProvider> searchProviders, List<SummaryProvider> summaryProviders) {
        this.searchProviders = searchProviders.stream().sorted(Comparator.comparingInt(p -> rank(p.module()))).toList();
        this.summaryProviders = summaryProviders.stream().sorted(Comparator.comparingInt(p -> rank(p.module()))).toList();
    }

    private static int rank(String module) {
        int i = ORDER.indexOf(module);
        return i < 0 ? ORDER.size() : i;
    }

    /** Fewer than two characters answers no groups. A module with no hits is left out. */
    SearchAnswer search(String q) {
        String text = q == null ? "" : q.strip();
        if (text.length() < MIN_LENGTH) return new SearchAnswer(List.of());
        return new SearchAnswer(searchProviders.stream()
                .map(p -> new SearchGroup(p.module(), p.search(text, HITS_PER_MODULE).stream().limit(HITS_PER_MODULE).toList()))
                .filter(g -> !g.hits().isEmpty())
                .toList());
    }

    /** A module with no figures (for example when no company is chosen) is left out. */
    DashboardAnswer dashboard() {
        return new DashboardAnswer(summaryProviders.stream()
                .map(p -> new DashboardGroup(p.module(), p.summary().stream().limit(FIGURES_PER_MODULE).toList()))
                .filter(g -> !g.figures().isEmpty())
                .toList());
    }
}
