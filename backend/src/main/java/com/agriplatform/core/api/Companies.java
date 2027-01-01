package com.agriplatform.core.api;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface Companies {

    Optional<CompanyView> find(UUID companyId);

    enum Kind { BUYER, SELLER, FARM, MACHINE_OWNER }

    record CompanyView(UUID id, String name, Set<Kind> kinds, String city, String state, String country, String pincode) {}
}
