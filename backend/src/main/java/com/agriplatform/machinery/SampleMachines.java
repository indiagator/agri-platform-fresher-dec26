package com.agriplatform.machinery;

import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.machinery.api.Machines;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.PageResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, sections 3.10 and 7): Steppe Machines' tractor and combine harvester, and Sunny Steppe Farm's
 * two bookings (the tractor ACCEPTED, the combine REQUESTED).
 * <b>Group 6: delete this class (and the other {@code Sample*} classes here) in the pull request that adds the real {@link Machines}.</b>
 */
@Component
class SampleMachines implements Machines {

    static final UUID TRACTOR = UUID.fromString("00000006-0000-4000-8000-000000000101");
    static final UUID COMBINE = UUID.fromString("00000006-0000-4000-8000-000000000102");
    private static final UUID STEPPE_MACHINES = UUID.fromString("00000005-0000-4000-8000-000000000203");
    private static final UUID SUNNY_STEPPE = UUID.fromString("00000005-0000-4000-8000-000000000201");

    private static final List<MachineView> MACHINES = List.of(
            new MachineView(TRACTOR, STEPPE_MACHINES, "Tractor, 80 hp", "Tractor", "Good", "Krasnodar", "RU", 900_000, CurrencyCode.RUB, Status.ACTIVE),
            new MachineView(COMBINE, STEPPE_MACHINES, "Combine harvester", "Combine", "Good", "Krasnodar", "RU", 2_500_000, CurrencyCode.RUB, Status.ACTIVE));

    private static final List<BookingView> BOOKINGS = List.of(
            booking(1, TRACTOR, 900_000, "2027-03-01", "2027-03-05", BookingStatus.ACCEPTED),
            booking(2, COMBINE, 2_500_000, "2027-07-15", "2027-07-20", BookingStatus.REQUESTED));

    private final CurrentUser currentUser;

    SampleMachines(CurrentUser currentUser) { this.currentUser = currentUser; }

    /** The first and last day both count: 1 to 5 March is 5 days. */
    private static BookingView booking(int n, UUID machine, long perDayMinor, String from, String to, BookingStatus status) {
        LocalDate start = LocalDate.parse(from);
        LocalDate end = LocalDate.parse(to);
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        return new BookingView(UUID.fromString("00000006-0000-4000-8000-0000000003%02d".formatted(n)), machine, SUNNY_STEPPE, start, end,
                perDayMinor * days, CurrencyCode.RUB, status);
    }

    @Override
    public Optional<MachineView> find(UUID machineId) {
        return MACHINES.stream().filter(m -> m.id().equals(machineId)).findFirst();
    }

    @Override
    public Optional<BookingView> findBooking(UUID bookingId) {
        return BOOKINGS.stream().filter(b -> b.id().equals(bookingId)).findFirst();
    }

    private Optional<UUID> chosenCompany() {
        try {
            return Optional.of(currentUser.companyId());
        } catch (ApiException noCompany) {
            return Optional.empty();
        }
    }

    /** Everyone sees ACTIVE machines; a HIDDEN one only its owner. */
    private boolean visible(MachineView m) {
        return m.status() == Status.ACTIVE || chosenCompany().filter(m.companyId()::equals).isPresent();
    }

    List<MachineView> matchingMachines(String q, String country) {
        String text = q == null ? "" : q.strip().toLowerCase();
        return MACHINES.stream().filter(this::visible)
                .filter(m -> (m.name() + " " + m.type()).toLowerCase().contains(text))
                .filter(m -> country == null || m.country().equalsIgnoreCase(country))
                .toList();
    }

    PageResponse<MachineView> listMachines(String q, String country, int page, int size) {
        return PageResponse.fromList(matchingMachines(q, country), page, size);
    }

    MachineView getMachine(UUID id) {
        return find(id).filter(this::visible).orElseThrow(() -> ApiException.notFound("Machine"));
    }

    /** The chosen company sees the bookings it made (renter) and the bookings of its machines (owner). */
    private boolean mine(BookingView b) {
        UUID company = currentUser.companyId();
        return company.equals(b.renterCompanyId()) || find(b.machineId()).filter(m -> company.equals(m.companyId())).isPresent();
    }

    List<BookingView> myBookings(UUID machineId, BookingStatus status) {
        return BOOKINGS.stream().filter(this::mine)
                .filter(b -> machineId == null || b.machineId().equals(machineId))
                .filter(b -> status == null || b.status() == status)
                .toList();
    }

    PageResponse<BookingView> listBookings(UUID machineId, BookingStatus status, int page, int size) {
        return PageResponse.fromList(myBookings(machineId, status), page, size);
    }

    BookingView getBooking(UUID id) {
        return findBooking(id).filter(this::mine).orElseThrow(() -> ApiException.notFound("Booking"));
    }

    String machineName(UUID machineId) {
        return find(machineId).map(MachineView::name).orElse("Machine");
    }
}
