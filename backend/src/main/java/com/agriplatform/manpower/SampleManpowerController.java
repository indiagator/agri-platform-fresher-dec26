package com.agriplatform.manpower;

import com.agriplatform.manpower.SampleJobs.WorkerView;
import com.agriplatform.manpower.api.Jobs.JobView;
import com.agriplatform.manpower.api.Jobs.Status;
import com.agriplatform.shared.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Sample web addresses (docs/contracts.md, section 6), answered from the sample records. Thin: each calls one method.
 * <b>Group 3: replace it with the real controller, calling the real services.</b>
 */
@RestController
@RequestMapping("/api/v1/manpower")
class SampleManpowerController {

    private final SampleJobs jobs;

    SampleManpowerController(SampleJobs jobs) { this.jobs = jobs; }

    @GetMapping("/jobs")
    PageResponse<JobView> jobs(@RequestParam(required = false) String q, @RequestParam(required = false) String country,
                               @RequestParam(required = false) Status status,
                               @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return jobs.listJobs(q, country, status, page, size);
    }

    @GetMapping("/jobs/{id}")
    JobView job(@PathVariable UUID id) {
        return jobs.getJob(id);
    }

    @GetMapping("/workers")
    PageResponse<WorkerView> workers(@RequestParam(required = false) String skill, @RequestParam(required = false) String country,
                                     @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return jobs.listWorkers(skill, country, page, size);
    }

    @GetMapping("/workers/{id}")
    WorkerView worker(@PathVariable UUID id) {
        return jobs.getWorker(id);
    }
}
