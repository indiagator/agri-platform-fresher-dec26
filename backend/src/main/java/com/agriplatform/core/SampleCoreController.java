package com.agriplatform.core;

import com.agriplatform.core.SampleNotifications.NotificationView;
import com.agriplatform.core.api.Companies.CompanyView;
import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Sample web addresses (docs/contracts.md, section 6), answered from the sample records. Thin: each calls one method.
 * <b>Group 5: replace it with the real controller, calling the real services.</b>
 */
@RestController
@RequestMapping("/api/v1/core")
class SampleCoreController {

    private final SampleCurrentUser currentUser;
    private final SampleCompanies companies;
    private final SampleNotifications notifications;

    SampleCoreController(SampleCurrentUser currentUser, SampleCompanies companies, SampleNotifications notifications) {
        this.currentUser = currentUser;
        this.companies = companies;
        this.notifications = notifications;
    }

    @GetMapping("/me")
    SampleCurrentUser.Me me() {
        return currentUser.me();
    }

    @GetMapping("/companies")
    PageResponse<CompanyView> companies(@RequestParam(required = false) String q,
                                        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return companies.list(q, page, size);
    }

    @GetMapping("/companies/{id}")
    CompanyView company(@PathVariable UUID id) {
        return companies.find(id).orElseThrow(() -> ApiException.notFound("Company"));
    }

    @GetMapping("/notifications")
    PageResponse<NotificationView> notifications(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return notifications.list(currentUser.userId(), page, size);
    }
}
