package com.agriplatform.logistics;

import com.agriplatform.logistics.api.Shipments.Status;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.SearchProvider;
import com.agriplatform.shared.SummaryProvider;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Sample search and dashboard figures for Logistics (docs/contracts.md, section 2): only the chosen company's shipments.
 * <b>Group 2: delete this class in the same pull request that adds the real ones.</b>
 */
@Component
class SampleLogisticsSearch implements SearchProvider, SummaryProvider {

    private final SampleShipments shipments;

    SampleLogisticsSearch(SampleShipments shipments) { this.shipments = shipments; }

    @Override
    public String module() { return "logistics"; }

    @Override
    public List<Hit> search(String text, int limit) {
        if (text == null || text.isBlank()) return List.of();
        String q = text.strip().toLowerCase();
        try {
            return shipments.myShipments(null, null).stream()
                    .map(s -> new Hit("SHIPMENT", s.id(), shipments.title(s),
                            s.pickupCity() + " → " + s.deliveryCity() + " · " + s.status(), "/logistics/shipments/" + s.id()))
                    .filter(h -> (h.title() + " " + h.subtitle()).toLowerCase().contains(q)).limit(limit).toList();
        } catch (ApiException noCompany) {
            return List.of();
        }
    }

    @Override
    public List<Figure> summary() {
        try {
            int onTheWay = shipments.myShipments(null, Status.PICKED_UP).size() + shipments.myShipments(null, Status.IN_TRANSIT).size();
            int atCustoms = shipments.myShipments(null, Status.AT_CUSTOMS).size();
            return List.of(new Figure("Shipments on the way", String.valueOf(onTheWay), "/logistics/shipments?status=IN_TRANSIT"),
                    new Figure("At customs", String.valueOf(atCustoms), "/logistics/shipments?status=AT_CUSTOMS"));
        } catch (ApiException noCompany) {
            return List.of();
        }
    }
}
