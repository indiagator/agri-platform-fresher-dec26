package com.agriplatform.core;

import com.agriplatform.core.api.ActivityLog;
import com.agriplatform.core.api.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, section 3.5): writes a line to the console.
 * <b>Group 5: delete this class in the same pull request that adds the real {@link ActivityLog}.</b>
 */
@Component
class SampleActivityLog implements ActivityLog {

    private static final Logger log = LoggerFactory.getLogger(SampleActivityLog.class);

    private final CurrentUser currentUser;

    SampleActivityLog(CurrentUser currentUser) { this.currentUser = currentUser; }

    @Override
    public void record(String module, String action, String recordType, UUID recordId) {
        log.info("Sample activity by user {}: {} {} {} {}", currentUser.userId(), module, action, recordType, recordId);
    }
}
