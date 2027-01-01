package com.agriplatform.orders;

import com.agriplatform.orders.SampleOrders.EnquiryStatus;
import com.agriplatform.orders.api.Orders.Status;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.SearchProvider;
import com.agriplatform.shared.SummaryProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Stream;

/**
 * Sample search and dashboard figures for Orders (docs/contracts.md, section 2): only the chosen company's records.
 * <b>Group 4: delete this class in the same pull request that adds the real ones.</b>
 */
@Component
class SampleOrdersSearch implements SearchProvider, SummaryProvider {

    private final SampleOrders orders;

    SampleOrdersSearch(SampleOrders orders) { this.orders = orders; }

    @Override
    public String module() { return "orders"; }

    @Override
    public List<Hit> search(String text, int limit) {
        if (text == null || text.isBlank()) return List.of();
        String q = text.strip().toLowerCase();
        try {
            Stream<Hit> orderHits = orders.myOrders(null).stream()
                    .map(o -> new Hit("ORDER", o.id(), o.orderNumber() + " · " + o.lines().getFirst().productName(),
                            o.status().name(), "/orders/orders/" + o.id()));
            Stream<Hit> enquiryHits = orders.myEnquiries(null).stream()
                    .map(e -> new Hit("ENQUIRY", e.id(), "Enquiry: " + e.productName(),
                            e.quantity().stripTrailingZeros().toPlainString() + " " + e.unit() + " · " + e.status(), "/orders/enquiries/" + e.id()));
            return Stream.concat(orderHits, enquiryHits).filter(h -> h.title().toLowerCase().contains(q)).limit(limit).toList();
        } catch (ApiException noCompany) {
            return List.of();
        }
    }

    @Override
    public List<Figure> summary() {
        try {
            long open = orders.myEnquiries(EnquiryStatus.OPEN).size();
            long toConfirm = orders.myOrders(Status.PLACED).size();
            return List.of(new Figure("Open enquiries", String.valueOf(open), "/orders/enquiries?status=OPEN"),
                    new Figure("Orders to confirm", String.valueOf(toConfirm), "/orders/orders?status=PLACED"));
        } catch (ApiException noCompany) {
            return List.of();
        }
    }
}
