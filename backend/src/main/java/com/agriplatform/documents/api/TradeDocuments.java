package com.agriplatform.documents.api;

import java.util.List;
import java.util.UUID;

public interface TradeDocuments {

    /** The order's checklist, in the order of document_types. Empty when the order has none yet. */
    List<DocumentView> checklist(UUID orderId);

    enum Status { MISSING, UPLOADED, ACCEPTED, REJECTED }

    /** @param fileName null while MISSING; @param reason set only when REJECTED */
    record DocumentView(UUID id, UUID orderId, String typeCode, String typeName, Status status, String fileName, String reason) {}
}
