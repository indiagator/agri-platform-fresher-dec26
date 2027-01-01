package com.agriplatform.core;

import com.agriplatform.core.SampleUsers.Person;
import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.core.api.Role;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.ErrorCode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, section 3.10) until Group 5's sign-in is merged: nobody signs in. The person is the owner of
 * Metro Fresh Traders; with {@code X-Company-Id} set to another sample company, that company's owner, so you can play both sides.
 * With {@code X-Sample-User} set to a sample person's id (section 7), that person: a staff member, a worker or the platform admin.
 * <b>Group 5: delete this class in the same pull request that adds the real {@link CurrentUser}. {@code X-Sample-User} goes with it.</b>
 */
@Component
class SampleCurrentUser implements CurrentUser {

    static final String COMPANY_HEADER = "X-Company-Id";
    static final String USER_HEADER = "X-Sample-User";

    private static final Map<UUID, UUID> OWNERS = Map.of(
            SampleCompanies.SUNNY_STEPPE, SampleUsers.FARM_OWNER,
            SampleCompanies.METRO_FRESH, SampleUsers.METRO_OWNER,
            SampleCompanies.STEPPE_MACHINES, SampleUsers.MACHINES_OWNER);

    /** What {@code GET /api/v1/core/me} answers (docs/contracts.md, section 5). */
    record Me(User user, List<Membership> companies) {
        record User(UUID id, String fullName, String email, boolean platformAdmin) {}
    }

    /** A header's id, or null when the request has none (or this runs outside a web request). */
    private static UUID header(String name) {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes web)) return null;
        String value = web.getRequest().getHeader(name);
        if (value == null || value.isBlank()) return null;
        try {
            return UUID.fromString(value.strip());
        } catch (IllegalArgumentException e) {
            throw ApiException.of(ErrorCode.VALIDATION_ERROR, name + " is not an id");
        }
    }

    private static Person person() {
        UUID sampleUser = header(USER_HEADER);
        if (sampleUser != null) {
            Person p = SampleUsers.PEOPLE.get(sampleUser);
            if (p == null) throw ApiException.unauthorized();
            return p;
        }
        UUID named = header(COMPANY_HEADER);
        UUID owner = named == null ? null : OWNERS.get(named);
        return SampleUsers.PEOPLE.get(owner == null ? SampleUsers.METRO_OWNER : owner);
    }

    Me me() {
        Person p = person();
        return new Me(new Me.User(p.id(), p.fullName(), p.email(), p.platformAdmin()), companies());
    }

    @Override public UUID userId() { return person().id(); }

    @Override public String fullName() { return person().fullName(); }

    @Override
    public List<Membership> companies() {
        Membership m = person().membership();
        return m == null ? List.of() : List.of(m);
    }

    @Override
    public UUID companyId() {
        UUID named = header(COMPANY_HEADER);
        if (named == null) throw ApiException.of(ErrorCode.COMPANY_REQUIRED, "Choose a company: this call needs " + COMPANY_HEADER);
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

    @Override public boolean platformAdmin() { return person().platformAdmin(); }

    @Override
    public void requirePlatformAdmin() {
        if (!platformAdmin()) throw ApiException.forbidden("Only a platform admin may read this");
    }
}
