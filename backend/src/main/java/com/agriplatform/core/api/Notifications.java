package com.agriplatform.core.api;

import java.util.UUID;

public interface Notifications {

    /** @param link the page in the React app, for example /orders/orders/{id} */
    void toUser(UUID userId, String title, String body, String link);

    /** To every OWNER and STAFF of the company. */
    void toCompany(UUID companyId, String title, String body, String link);
}
