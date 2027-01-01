package com.agriplatform.core;

import com.agriplatform.core.api.CurrentUser.Membership;
import com.agriplatform.core.api.Role;
import com.agriplatform.core.api.Users;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, sections 3.10 and 7): the ten sample people, all invented, with {@code @example.com} addresses.
 * <b>Group 5: delete this class in the same pull request that adds the real {@link Users}.</b>
 */
@Component
class SampleUsers implements Users {

    /** One sample person. {@code membership} is null for a worker or the platform admin, who belong to no company. */
    record Person(UUID id, String fullName, String email, boolean platformAdmin, Membership membership) {}

    static final UUID FARM_OWNER = id(1);
    static final UUID METRO_OWNER = id(3);
    static final UUID MACHINES_OWNER = id(5);
    static final UUID PLATFORM_ADMIN = id(10);

    static final Map<UUID, Person> PEOPLE = people();

    private static UUID id(int n) {
        return UUID.fromString("00000005-0000-4000-8000-0000000001%02d".formatted(n));
    }

    private static Map<UUID, Person> people() {
        var farm = SampleCompanies.SUNNY_STEPPE;
        var metro = SampleCompanies.METRO_FRESH;
        var machines = SampleCompanies.STEPPE_MACHINES;
        var all = new LinkedHashMap<UUID, Person>();
        add(all, 1, "Sunny Steppe Owner", "owner.farm@example.com", new Membership(farm, "Sunny Steppe Farm", Role.OWNER));
        add(all, 2, "Sunny Steppe Staff", "staff.farm@example.com", new Membership(farm, "Sunny Steppe Farm", Role.STAFF));
        add(all, 3, "Metro Fresh Owner", "owner.metro@example.com", new Membership(metro, "Metro Fresh Traders", Role.OWNER));
        add(all, 4, "Metro Fresh Staff", "staff.metro@example.com", new Membership(metro, "Metro Fresh Traders", Role.STAFF));
        add(all, 5, "Steppe Machines Owner", "owner.machines@example.com", new Membership(machines, "Steppe Machines", Role.OWNER));
        add(all, 6, "Steppe Machines Staff", "staff.machines@example.com", new Membership(machines, "Steppe Machines", Role.STAFF));
        for (int w = 1; w <= 3; w++) add(all, 6 + w, "Sample Worker " + w, "worker" + w + "@example.com", null);
        all.put(PLATFORM_ADMIN, new Person(PLATFORM_ADMIN, "Platform Admin", "admin@example.com", true, null));
        return Map.copyOf(all);
    }

    private static void add(Map<UUID, Person> all, int n, String name, String email, Membership membership) {
        all.put(id(n), new Person(id(n), name, email, false, membership));
    }

    @Override
    public Optional<UserView> find(UUID userId) {
        return Optional.ofNullable(userId == null ? null : PEOPLE.get(userId)).map(p -> new UserView(p.id(), p.fullName()));
    }
}
