package com.agriplatform.logistics;

import com.agriplatform.logistics.SampleShipments.ShipmentDetail;
import com.agriplatform.logistics.api.Shipments.ShipmentView;
import com.agriplatform.logistics.api.Shipments.Status;
import com.agriplatform.shared.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Sample web addresses (docs/contracts.md, section 6), answered from the sample records. Thin: each calls one method.
 * The steps (booking, tracking) are Group 2's to build.
 * <b>Group 2: replace it with the real controller, calling the real services.</b>
 */
@RestController
@RequestMapping("/api/v1/logistics")
class SampleLogisticsController {

    private final SampleShipments shipments;

    SampleLogisticsController(SampleShipments shipments) { this.shipments = shipments; }

    @GetMapping("/shipments")
    PageResponse<ShipmentView> list(@RequestParam(required = false) UUID orderId, @RequestParam(required = false) Status status,
                                    @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return shipments.list(orderId, status, page, size);
    }

    @GetMapping("/shipments/{id}")
    ShipmentDetail get(@PathVariable UUID id) {
        return shipments.get(id);
    }
}
