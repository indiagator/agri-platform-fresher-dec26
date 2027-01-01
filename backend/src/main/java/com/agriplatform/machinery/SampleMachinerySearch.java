package com.agriplatform.machinery;

import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.machinery.api.Machines.BookingStatus;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.SearchProvider;
import com.agriplatform.shared.SummaryProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Sample search and dashboard figures for Machinery (docs/contracts.md, section 2).
 * <b>Group 6: delete this class in the same pull request that adds the real ones.</b>
 */
@Component
class SampleMachinerySearch implements SearchProvider, SummaryProvider {

    private final SampleMachines machines;
    private final CurrentUser currentUser;

    SampleMachinerySearch(SampleMachines machines, CurrentUser currentUser) {
        this.machines = machines;
        this.currentUser = currentUser;
    }

    @Override
    public String module() { return "machinery"; }

    @Override
    public List<Hit> search(String text, int limit) {
        if (text == null || text.isBlank()) return List.of();
        String q = text.strip().toLowerCase();
        Stream<Hit> machineHits = machines.matchingMachines(null, null).stream()
                .map(m -> new Hit("MACHINE", m.id(), m.name(), m.type() + " · " + m.city() + ", " + m.country(), "/machinery/machines/" + m.id()));
        Stream<Hit> bookingHits;
        try {
            bookingHits = machines.myBookings(null, null).stream()
                    .map(b -> new Hit("BOOKING", b.id(), "Booking: " + machines.machineName(b.machineId()),
                            b.startsOn() + " to " + b.endsOn() + " · " + b.status(), "/machinery/bookings/" + b.id()));
        } catch (ApiException noCompany) {
            bookingHits = Stream.empty();
        }
        return Stream.concat(machineHits, bookingHits).filter(h -> h.title().toLowerCase().contains(q)).limit(limit).toList();
    }

    @Override
    public List<Figure> summary() {
        UUID company;
        try {
            company = currentUser.companyId();
        } catch (ApiException noCompany) {
            return List.of();
        }
        long toAnswer = machines.myBookings(null, BookingStatus.REQUESTED).stream()
                .filter(b -> !b.renterCompanyId().equals(company)).count();
        return List.of(new Figure("Booking requests to answer", String.valueOf(toAnswer), "/machinery/bookings?status=REQUESTED"));
    }
}
