package com.agriplatform.integration;

import com.agriplatform.integration.IntegrationService.DashboardAnswer;
import com.agriplatform.integration.IntegrationService.SearchAnswer;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The search box and the home page's figures (docs/contracts.md, section 6). Thin: each calls one method. */
@RestController
@RequestMapping("/api/v1/integration")
class IntegrationController {

    private final IntegrationService service;

    IntegrationController(IntegrationService service) { this.service = service; }

    @GetMapping("/search")
    SearchAnswer search(@RequestParam(required = false) String q) {
        return service.search(q);
    }

    @GetMapping("/dashboard")
    DashboardAnswer dashboard() {
        return service.dashboard();
    }
}
