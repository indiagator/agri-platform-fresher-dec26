package com.agriplatform.core;

import com.agriplatform.core.api.Notifications;
import com.agriplatform.shared.PageResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, section 3.10): sending writes a line to the console; the list is four invented notifications.
 * <b>Group 5: delete this class in the same pull request that adds the real {@link Notifications}.</b>
 */
@Component
class SampleNotifications implements Notifications {

    private static final Logger log = LoggerFactory.getLogger(SampleNotifications.class);

    /** What {@code GET /api/v1/core/notifications} answers for each one. {@code userId} stays inside Core. */
    record NotificationView(UUID id, String title, String body, String link, Instant readAt, Instant createdAt) {}

    private record Row(UUID userId, NotificationView view) {}

    private static UUID id(int n) { return UUID.fromString("00000005-0000-4000-8000-0000000004%02d".formatted(n)); }

    /** Newest first. */
    private static final List<Row> ALL = List.of(
            new Row(SampleUsers.FARM_OWNER, new NotificationView(id(4), "New enquiry: chickpeas",
                    "Metro Fresh Traders asks for 2,000 KG of chickpeas.", "/orders/enquiries/00000004-0000-4000-8000-000000000103",
                    null, Instant.parse("2026-12-30T09:00:00Z"))),
            new Row(SampleUsers.MACHINES_OWNER, new NotificationView(id(3), "Booking request: combine harvester",
                    "Sunny Steppe Farm asks for 15 to 20 July 2027.", "/machinery/bookings/00000006-0000-4000-8000-000000000302",
                    null, Instant.parse("2026-12-29T08:00:00Z"))),
            new Row(SampleUsers.METRO_OWNER, new NotificationView(id(2), "Invoice INV-000001 issued",
                    "Sunny Steppe Farm issued the invoice for ORD-000001.", "/billing/invoices/00000008-0000-4000-8000-000000000101",
                    null, Instant.parse("2026-12-20T07:00:00Z"))),
            new Row(SampleUsers.METRO_OWNER, new NotificationView(id(1), "ORD-000001 delivered",
                    "The yellow peas reached Noida.", "/orders/orders/00000004-0000-4000-8000-000000000301",
                    Instant.parse("2026-12-18T12:00:00Z"), Instant.parse("2026-12-18T10:00:00Z"))));

    @Override
    public void toUser(UUID userId, String title, String body, String link) {
        log.info("Sample notification to user {}: {} | {} | {}", userId, title, body, link);
    }

    @Override
    public void toCompany(UUID companyId, String title, String body, String link) {
        log.info("Sample notification to company {}: {} | {} | {}", companyId, title, body, link);
    }

    List<NotificationView> forUser(UUID userId) {
        return ALL.stream().filter(r -> r.userId().equals(userId)).map(Row::view).toList();
    }

    PageResponse<NotificationView> list(UUID userId, int page, int size) {
        return PageResponse.fromList(forUser(userId), page, size);
    }
}
