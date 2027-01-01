package com.agriplatform.core;

import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.SearchProvider;
import com.agriplatform.shared.SummaryProvider;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Sample search and dashboard figures for Core (docs/contracts.md, section 2): companies by name, and unread notifications.
 * <b>Group 5: delete this class in the same pull request that adds the real ones.</b>
 */
@Component
class SampleCoreSearch implements SearchProvider, SummaryProvider {

    private final SampleCompanies companies;
    private final SampleNotifications notifications;
    private final CurrentUser currentUser;

    SampleCoreSearch(SampleCompanies companies, SampleNotifications notifications, CurrentUser currentUser) {
        this.companies = companies;
        this.notifications = notifications;
        this.currentUser = currentUser;
    }

    @Override
    public String module() { return "core"; }

    @Override
    public List<Hit> search(String text, int limit) {
        if (text == null || text.isBlank()) return List.of();
        return companies.matching(text).stream().limit(limit)
                .map(c -> new Hit("COMPANY", c.id(), c.name(), c.city() + ", " + c.country(), "/core/companies/" + c.id()))
                .toList();
    }

    @Override
    public List<Figure> summary() {
        try {
            currentUser.companyId();
        } catch (ApiException noCompany) {
            return List.of();
        }
        long unread = notifications.forUser(currentUser.userId()).stream().filter(n -> n.readAt() == null).count();
        return List.of(new Figure("Unread notifications", String.valueOf(unread), "/core/notifications"));
    }
}
