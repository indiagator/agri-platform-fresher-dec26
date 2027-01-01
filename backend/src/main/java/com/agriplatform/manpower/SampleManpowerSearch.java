package com.agriplatform.manpower;

import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.manpower.api.Jobs;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.SearchProvider;
import com.agriplatform.shared.SummaryProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Sample search and dashboard figures for Manpower (docs/contracts.md, section 2).
 * <b>Group 3: delete this class in the same pull request that adds the real ones.</b>
 */
@Component
class SampleManpowerSearch implements SearchProvider, SummaryProvider {

    private final SampleJobs jobs;
    private final CurrentUser currentUser;

    SampleManpowerSearch(SampleJobs jobs, CurrentUser currentUser) {
        this.jobs = jobs;
        this.currentUser = currentUser;
    }

    @Override
    public String module() { return "manpower"; }

    @Override
    public List<Hit> search(String text, int limit) {
        if (text == null || text.isBlank()) return List.of();
        String q = text.strip().toLowerCase();
        Stream<Hit> jobHits = jobs.matchingJobs(null, null, null).stream()
                .map(j -> new Hit("JOB", j.id(), j.title(), j.city() + ", " + j.country(), "/manpower/jobs/" + j.id()));
        Stream<Hit> workerHits = jobs.matchingWorkers(null, null).stream()
                .map(w -> new Hit("WORKER", w.id(), w.fullName(), String.join(", ", w.skills()), "/manpower/workers/" + w.id()));
        return Stream.concat(jobHits, workerHits).filter(h -> h.title().toLowerCase().contains(q)).limit(limit).toList();
    }

    @Override
    public List<Figure> summary() {
        UUID company;
        try {
            company = currentUser.companyId();
        } catch (ApiException noCompany) {
            return List.of();
        }
        List<Jobs.JobView> mine = jobs.matchingJobs(null, null, Jobs.Status.OPEN).stream().filter(j -> j.companyId().equals(company)).toList();
        long matching = jobs.matchingWorkers(null, null).stream()
                .filter(w -> mine.stream().anyMatch(j -> w.skills().contains(j.skill()))).count();
        return List.of(new Figure("Open jobs", String.valueOf(mine.size()), "/manpower/jobs?status=OPEN"),
                new Figure("Matching workers", String.valueOf(matching), "/manpower/workers"));
    }
}
