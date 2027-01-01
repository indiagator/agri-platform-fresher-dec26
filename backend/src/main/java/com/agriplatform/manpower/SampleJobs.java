package com.agriplatform.manpower;

import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.core.api.Users;
import com.agriplatform.manpower.api.Jobs;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.PageResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, sections 3.10 and 7): Sunny Steppe Farm's two jobs and the three workers' profiles. A worker's
 * name comes from Core's {@link Users}. The deployment (table 03) is Manpower's own table and is not shown here.
 * <b>Group 3: delete this class (and the other {@code Sample*} classes here) in the pull request that adds the real {@link Jobs}.</b>
 */
@Component
class SampleJobs implements Jobs {

    private static final UUID SUNNY_STEPPE = UUID.fromString("00000005-0000-4000-8000-000000000201");

    /** A worker's profile as stored: the name is not here, it is Core's. */
    private record Profile(UUID id, UUID userId, List<String> skills, List<String> languages, String city, String state,
                           LocalDate availableFrom, LocalDate availableTo) {}

    /** What {@code GET /api/v1/manpower/workers} answers for each one. */
    record WorkerView(UUID id, UUID userId, String fullName, List<String> skills, List<String> languages, String city, String state,
                      String country, LocalDate availableFrom, LocalDate availableTo) {}

    private static final List<JobView> JOBS = List.of(
            new JobView(UUID.fromString("00000003-0000-4000-8000-000000000101"), SUNNY_STEPPE, "Tractor driver", "Tractor driving",
                    "Krasnodar", "Krasnodar Krai", "RU", LocalDate.parse("2027-03-01"), LocalDate.parse("2027-08-31"), 2, 4_000_000,
                    CurrencyCode.RUB, PayPer.MONTH, Status.OPEN),
            new JobView(UUID.fromString("00000003-0000-4000-8000-000000000102"), SUNNY_STEPPE, "Harvest helper", "Harvesting",
                    "Krasnodar", "Krasnodar Krai", "RU", LocalDate.parse("2027-07-01"), LocalDate.parse("2027-09-30"), 5, 150_000,
                    CurrencyCode.RUB, PayPer.DAY, Status.OPEN));

    private static final List<Profile> PROFILES = List.of(
            profile(1, List.of("Tractor driving", "Harvesting"), List.of("Hindi", "English"), "Ludhiana", "Punjab", "2027-02-15", "2027-12-31"),
            profile(2, List.of("Harvesting"), List.of("Hindi"), "Lucknow", "Uttar Pradesh", "2027-06-01", "2027-10-31"),
            profile(3, List.of("Irrigation", "Harvesting"), List.of("Hindi", "Russian"), "Noida", "Uttar Pradesh", "2027-04-01", "2027-09-30"));

    private final Users users;
    private final CurrentUser currentUser;

    SampleJobs(Users users, CurrentUser currentUser) {
        this.users = users;
        this.currentUser = currentUser;
    }

    private static Profile profile(int n, List<String> skills, List<String> languages, String city, String state, String from, String to) {
        return new Profile(UUID.fromString("00000003-0000-4000-8000-0000000002%02d".formatted(n)),
                UUID.fromString("00000005-0000-4000-8000-0000000001%02d".formatted(6 + n)), skills, languages, city, state,
                LocalDate.parse(from), LocalDate.parse(to));
    }

    @Override
    public Optional<JobView> find(UUID jobId) {
        return JOBS.stream().filter(j -> j.id().equals(jobId)).findFirst();
    }

    private Optional<UUID> chosenCompany() {
        try {
            return Optional.of(currentUser.companyId());
        } catch (ApiException noCompany) {
            return Optional.empty();
        }
    }

    /** Everyone sees OPEN jobs; a CLOSED one only the company that posted it. */
    private boolean visible(JobView j) {
        return j.status() == Status.OPEN || chosenCompany().filter(j.companyId()::equals).isPresent();
    }

    List<JobView> matchingJobs(String q, String country, Status status) {
        String text = q == null ? "" : q.strip().toLowerCase();
        return JOBS.stream().filter(this::visible)
                .filter(j -> (j.title() + " " + j.skill()).toLowerCase().contains(text))
                .filter(j -> country == null || j.country().equalsIgnoreCase(country))
                .filter(j -> status == null || j.status() == status)
                .toList();
    }

    PageResponse<JobView> listJobs(String q, String country, Status status, int page, int size) {
        return PageResponse.fromList(matchingJobs(q, country, status), page, size);
    }

    JobView getJob(UUID id) {
        return find(id).filter(this::visible).orElseThrow(() -> ApiException.notFound("Job"));
    }

    private WorkerView view(Profile p) {
        String name = users.find(p.userId()).map(Users.UserView::fullName).orElse("");
        return new WorkerView(p.id(), p.userId(), name, p.skills(), p.languages(), p.city(), p.state(), "IN", p.availableFrom(), p.availableTo());
    }

    List<WorkerView> matchingWorkers(String skill, String country) {
        return PROFILES.stream().map(this::view)
                .filter(w -> skill == null || w.skills().stream().anyMatch(skill::equalsIgnoreCase))
                .filter(w -> country == null || w.country().equalsIgnoreCase(country))
                .toList();
    }

    PageResponse<WorkerView> listWorkers(String skill, String country, int page, int size) {
        return PageResponse.fromList(matchingWorkers(skill, country), page, size);
    }

    WorkerView getWorker(UUID id) {
        return PROFILES.stream().filter(p -> p.id().equals(id)).findFirst().map(this::view)
                .orElseThrow(() -> ApiException.notFound("Worker"));
    }
}
