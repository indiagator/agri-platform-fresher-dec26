package com.agriplatform.core;

import com.agriplatform.core.api.Companies;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, sections 3.5 and 7): the three sample companies, all invented.
 * <b>Group 5: delete this class in the same pull request that adds the real {@link Companies}.</b>
 */
@Component
class SampleCompanies implements Companies {

    static final UUID SUNNY_STEPPE = UUID.fromString("00000005-0000-4000-8000-000000000201");
    static final UUID METRO_FRESH = UUID.fromString("00000005-0000-4000-8000-000000000202");
    static final UUID STEPPE_MACHINES = UUID.fromString("00000005-0000-4000-8000-000000000203");

    private static final Map<UUID, CompanyView> ALL = Map.of(
            SUNNY_STEPPE, new CompanyView(SUNNY_STEPPE, "Sunny Steppe Farm", Set.of(Kind.SELLER, Kind.FARM), "Krasnodar", "Krasnodar Krai", "RU", "350000"),
            METRO_FRESH, new CompanyView(METRO_FRESH, "Metro Fresh Traders", Set.of(Kind.BUYER), "Noida", "Uttar Pradesh", "IN", "201301"),
            STEPPE_MACHINES, new CompanyView(STEPPE_MACHINES, "Steppe Machines", Set.of(Kind.MACHINE_OWNER), "Krasnodar", "Krasnodar Krai", "RU", "350000"));

    @Override
    public Optional<CompanyView> find(UUID companyId) {
        return Optional.ofNullable(companyId == null ? null : ALL.get(companyId));
    }
}
