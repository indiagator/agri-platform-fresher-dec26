package com.agriplatform.core;

import com.agriplatform.core.api.Companies;
import com.agriplatform.shared.PageResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, sections 3.10 and 7): the three sample companies, all invented.
 * <b>Group 5: delete this class in the same pull request that adds the real {@link Companies}.</b>
 */
@Component
class SampleCompanies implements Companies {

    static final UUID SUNNY_STEPPE = UUID.fromString("00000005-0000-4000-8000-000000000201");
    static final UUID METRO_FRESH = UUID.fromString("00000005-0000-4000-8000-000000000202");
    static final UUID STEPPE_MACHINES = UUID.fromString("00000005-0000-4000-8000-000000000203");

    static final List<CompanyView> ALL = List.of(
            new CompanyView(SUNNY_STEPPE, "Sunny Steppe Farm", Set.of(Kind.SELLER, Kind.FARM), "Krasnodar", "Krasnodar Krai", "RU", "350000"),
            new CompanyView(METRO_FRESH, "Metro Fresh Traders", Set.of(Kind.BUYER), "Noida", "Uttar Pradesh", "IN", "201301"),
            new CompanyView(STEPPE_MACHINES, "Steppe Machines", Set.of(Kind.MACHINE_OWNER), "Krasnodar", "Krasnodar Krai", "RU", "350000"));

    @Override
    public Optional<CompanyView> find(UUID companyId) {
        return ALL.stream().filter(c -> c.id().equals(companyId)).findFirst();
    }

    /** Every company can be seen by everyone: pages show a company's name. {@code q} matches the name. */
    PageResponse<CompanyView> list(String q, int page, int size) {
        return PageResponse.fromList(matching(q), page, size);
    }

    List<CompanyView> matching(String q) {
        String text = q == null ? "" : q.strip().toLowerCase();
        return ALL.stream().filter(c -> c.name().toLowerCase().contains(text)).toList();
    }
}
