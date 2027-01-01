package com.agriplatform.catalogue.api;

import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.Unit;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface Products {

    /** Also answers for a HIDDEN product: Orders refuses a new enquiry on one. */
    Optional<ProductView> find(UUID productId);

    enum Status { ACTIVE, HIDDEN }

    record ProductView(UUID id, UUID companyId, String name, String category, String grade, Unit unit,
                       BigDecimal quantityAvailable, long priceMinor, CurrencyCode currency, Status status) {}
}
