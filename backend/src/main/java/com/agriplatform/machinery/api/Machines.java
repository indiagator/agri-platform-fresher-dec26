package com.agriplatform.machinery.api;

import com.agriplatform.shared.CurrencyCode;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface Machines {

    Optional<MachineView> find(UUID machineId);

    Optional<BookingView> findBooking(UUID bookingId);

    enum Status { ACTIVE, HIDDEN }

    enum BookingStatus { REQUESTED, ACCEPTED, DECLINED, CANCELLED }

    record MachineView(UUID id, UUID companyId, String name, String type, String condition, String city, String country,
                       long pricePerDayMinor, CurrencyCode currency, Status status) {}

    /** @param totalMinor the price per day times the days, the first and last day both counted */
    record BookingView(UUID id, UUID machineId, UUID renterCompanyId, LocalDate startsOn, LocalDate endsOn, long totalMinor,
                       CurrencyCode currency, BookingStatus status) {}
}
