package com.agriplatform.core;

import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.core.api.Role;
import com.agriplatform.shared.ApiException;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, section 3.5) until Group 5's sign-in is merged: nobody signs in. The person is the owner of
 * Metro Fresh Traders; with {@code X-Company-Id} set to another sample company, that company's owner, so you can play both sides.
 * <b>Group 5: delete this class in the same pull request that adds the real {@link CurrentUser}.</b>
 */
@Component
class SampleCurrentUser implements CurrentUser {

    static final String HEADER = "X-Company-Id";

    private record Owner(UUID userId, String fullName, String companyName) {}

    private static final UUID METRO = SampleCompanies.METRO_FRESH;

    private static final Map<UUID, Owner> OWNERS = Map.of(
            SampleCompanies.SUNNY_STEPPE, new Owner(UUID.fromString("00000005-0000-4000-8000-000000000101"), "Sunny Steppe Owner", "Sunny Steppe Farm"),
            METRO, new Owner(UUID.fromString("00000005-0000-4000-8000-000000000103"), "Metro Fresh Owner", "Metro Fresh Traders"),
            SampleCompanies.STEPPE_MACHINES, new Owner(UUID.fromString("00000005-0000-4000-8000-000000000105"), "Steppe Machines Owner", "Steppe Machines"));

    /** The company the request names, or null when it names none (or runs outside a web request). */
    private static UUID named() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes web)) return null;
        String value = web.getRequest().getHeader(HEADER);
        if (value == null || value.isBlank()) return null;
        try {
            return UUID.fromString(value.strip());
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest("VALIDATION_ERROR", HEADER + " is not a company id");
        }
    }

    private static Map.Entry<UUID, Owner> me() {
        UUID named = named();
        UUID company = named != null && OWNERS.containsKey(named) ? named : METRO;
        return Map.entry(company, OWNERS.get(company));
    }

    @Override public UUID userId() { return me().getValue().userId(); }

    @Override public String fullName() { return me().getValue().fullName(); }

    @Override
    public List<Membership> companies() {
        var me = me();
        return List.of(new Membership(me.getKey(), me.getValue().companyName(), Role.OWNER));
    }

    @Override
    public UUID companyId() {
        UUID named = named();
        if (named == null) throw ApiException.badRequest("COMPANY_REQUIRED", "Choose a company: this call needs " + HEADER);
        if (companies().stream().noneMatch(m -> m.companyId().equals(named))) {
            throw ApiException.forbidden("You do not belong to that company");
        }
        return named;
    }

    @Override
    public void require(Role atLeast) {
        UUID company = companyId();
        Role mine = companies().stream().filter(m -> m.companyId().equals(company)).findFirst().orElseThrow().role();
        if (mine.compareTo(atLeast) < 0) throw ApiException.forbidden("This needs the " + atLeast + " role in this company");
    }
}
