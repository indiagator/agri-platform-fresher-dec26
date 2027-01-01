package com.agriplatform.manpower.api;

import com.agriplatform.shared.CurrencyCode;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface Jobs {

    Optional<JobView> find(UUID jobId);

    enum PayPer { DAY, MONTH }

    enum Status { OPEN, CLOSED }

    record JobView(UUID id, UUID companyId, String title, String skill, String city, String state, String country,
                   LocalDate startsOn, LocalDate endsOn, int peopleNeeded, long payMinor, CurrencyCode currency, PayPer payPer,
                   Status status) {}
}
