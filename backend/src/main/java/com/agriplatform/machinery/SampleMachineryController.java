package com.agriplatform.machinery;

import com.agriplatform.machinery.api.Machines.BookingStatus;
import com.agriplatform.machinery.api.Machines.BookingView;
import com.agriplatform.machinery.api.Machines.MachineView;
import com.agriplatform.shared.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Sample web addresses (docs/contracts.md, section 6), answered from the sample records. Thin: each calls one method.
 * The steps (request, accept, decline, cancel) are Group 6's to build.
 * <b>Group 6: replace it with the real controller, calling the real services.</b>
 */
@RestController
@RequestMapping("/api/v1/machinery")
class SampleMachineryController {

    private final SampleMachines machines;

    SampleMachineryController(SampleMachines machines) { this.machines = machines; }

    @GetMapping("/machines")
    PageResponse<MachineView> machines(@RequestParam(required = false) String q, @RequestParam(required = false) String country,
                                       @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return machines.listMachines(q, country, page, size);
    }

    @GetMapping("/machines/{id}")
    MachineView machine(@PathVariable UUID id) {
        return machines.getMachine(id);
    }

    @GetMapping("/bookings")
    PageResponse<BookingView> bookings(@RequestParam(required = false) UUID machineId, @RequestParam(required = false) BookingStatus status,
                                       @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return machines.listBookings(machineId, status, page, size);
    }

    @GetMapping("/bookings/{id}")
    BookingView booking(@PathVariable UUID id) {
        return machines.getBooking(id);
    }
}
