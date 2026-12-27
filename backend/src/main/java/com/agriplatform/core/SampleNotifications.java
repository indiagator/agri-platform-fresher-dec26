package com.agriplatform.core;

import com.agriplatform.core.api.Notifications;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, section 3.5): writes a line to the console.
 * <b>Group 5: delete this class in the same pull request that adds the real {@link Notifications}.</b>
 */
@Component
class SampleNotifications implements Notifications {

    private static final Logger log = LoggerFactory.getLogger(SampleNotifications.class);

    @Override
    public void toUser(UUID userId, String title, String body, String link) {
        log.info("Sample notification to user {}: {} | {} | {}", userId, title, body, link);
    }

    @Override
    public void toCompany(UUID companyId, String title, String body, String link) {
        log.info("Sample notification to company {}: {} | {} | {}", companyId, title, body, link);
    }
}
