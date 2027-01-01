package com.agriplatform.core.api;

import java.util.UUID;

public interface ActivityLog {

    /** The person and company come from the request. Example: record("orders", "CONFIRMED", "ORDER", orderId). */
    void record(String module, String action, String recordType, UUID recordId);
}
