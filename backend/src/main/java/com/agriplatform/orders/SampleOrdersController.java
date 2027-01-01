package com.agriplatform.orders;

import com.agriplatform.orders.SampleOrders.EnquiryStatus;
import com.agriplatform.orders.SampleOrders.EnquiryView;
import com.agriplatform.orders.api.Orders.OrderView;
import com.agriplatform.orders.api.Orders.Status;
import com.agriplatform.shared.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Sample web addresses (docs/contracts.md, section 6), answered from the sample records. Thin: each calls one method.
 * The steps ({@code POST}) are Group 4's to build.
 * <b>Group 4: replace it with the real controller, calling the real services.</b>
 */
@RestController
@RequestMapping("/api/v1/orders")
class SampleOrdersController {

    private final SampleOrders orders;

    SampleOrdersController(SampleOrders orders) { this.orders = orders; }

    @GetMapping("/enquiries")
    PageResponse<EnquiryView> enquiries(@RequestParam(required = false) EnquiryStatus status,
                                        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return orders.listEnquiries(status, page, size);
    }

    @GetMapping("/enquiries/{id}")
    EnquiryView enquiry(@PathVariable UUID id) {
        return orders.getEnquiry(id);
    }

    @GetMapping("/orders")
    PageResponse<OrderView> orders(@RequestParam(required = false) Status status,
                                   @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return orders.listOrders(status, page, size);
    }

    @GetMapping("/orders/{id}")
    OrderView order(@PathVariable UUID id) {
        return orders.getOrder(id);
    }
}
