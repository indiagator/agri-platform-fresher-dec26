package com.agriplatform;

import com.agriplatform.billing.api.Invoices;
import com.agriplatform.catalogue.api.Products;
import com.agriplatform.core.api.Companies;
import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.core.api.Role;
import com.agriplatform.core.api.Users;
import com.agriplatform.documents.api.TradeDocuments;
import com.agriplatform.logistics.api.Shipments;
import com.agriplatform.machinery.api.Machines;
import com.agriplatform.manpower.api.Jobs;
import com.agriplatform.orders.api.OrderSteps;
import com.agriplatform.orders.api.Orders;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.Unit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** docs/contracts.md, sections 3.10 and 7: the sample answers behind every api interface, with the fixed ids and sums. */
@DatabaseTest
class ContractSamplesTest {

    static final UUID FARM = id(5, 201);
    static final UUID METRO = id(5, 202);
    static final UUID MACHINES = id(5, 203);
    static final UUID ORDER_1 = id(4, 301);
    static final UUID ORDER_2 = id(4, 302);

    @Autowired CurrentUser currentUser;
    @Autowired Companies companies;
    @Autowired Users users;
    @Autowired Products products;
    @Autowired Orders orders;
    @Autowired OrderSteps steps;
    @Autowired TradeDocuments documents;
    @Autowired Shipments shipments;
    @Autowired Jobs jobs;
    @Autowired Machines machines;
    @Autowired Invoices invoices;
    @Autowired TransactionTemplate transaction;

    /** The section 7 pattern: 0000000G-0000-4000-8000-00000000TTNN. */
    static UUID id(int group, int tableAndRecord) {
        return UUID.fromString("0000000%d-0000-4000-8000-%012d".formatted(group, tableAndRecord));
    }

    @AfterEach
    void noRequest() { RequestContextHolder.resetRequestAttributes(); }

    private static void request(String header, String value) {
        MockHttpServletRequest r = new MockHttpServletRequest();
        if (value != null) r.addHeader(header, value);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(r));
    }

    private static String code(Throwable t) { return ((ApiException) t).error(); }

    @Test
    void theSamplePerson_isMetrosOwner_andTheHeaderSwitchesSides() {
        request("X-Company-Id", null);
        assertThat(currentUser.userId()).isEqualTo(id(5, 103));
        assertThat(currentUser.platformAdmin()).isFalse();
        assertThatThrownBy(currentUser::companyId).satisfies(t -> assertThat(code(t)).isEqualTo("COMPANY_REQUIRED"));

        request("X-Company-Id", METRO.toString());
        assertThat(currentUser.companyId()).isEqualTo(METRO);
        currentUser.require(Role.OWNER);

        request("X-Company-Id", FARM.toString());
        assertThat(currentUser.userId()).isEqualTo(id(5, 101));
        assertThat(currentUser.companies()).singleElement()
                .satisfies(m -> assertThat(m.role()).isEqualTo(Role.OWNER))
                .satisfies(m -> assertThat(m.companyName()).isEqualTo("Sunny Steppe Farm"));

        request("X-Company-Id", UUID.randomUUID().toString());
        assertThatThrownBy(currentUser::companyId).satisfies(t -> assertThat(code(t)).isEqualTo("FORBIDDEN"));
        request("X-Company-Id", "not-an-id");
        assertThatThrownBy(currentUser::companyId).satisfies(t -> assertThat(code(t)).isEqualTo("VALIDATION_ERROR"));
    }

    @Test
    void xSampleUser_playsStaff_aWorker_orThePlatformAdmin() {
        request("X-Sample-User", id(5, 104).toString());
        assertThat(currentUser.companies()).singleElement().satisfies(m -> assertThat(m.role()).isEqualTo(Role.STAFF));

        request("X-Sample-User", id(5, 107).toString());
        assertThat(currentUser.fullName()).isEqualTo("Sample Worker 1");
        assertThat(currentUser.companies()).isEmpty();
        assertThatThrownBy(currentUser::requirePlatformAdmin).satisfies(t -> assertThat(code(t)).isEqualTo("FORBIDDEN"));

        request("X-Sample-User", id(5, 110).toString());
        assertThat(currentUser.platformAdmin()).isTrue();
        assertThat(currentUser.companies()).isEmpty();
        currentUser.requirePlatformAdmin();
    }

    @Test
    void theSampleCompaniesPeopleAndProducts_haveTheFixedIds() {
        assertThat(companies.find(FARM)).hasValueSatisfying(c -> assertThat(c.country()).isEqualTo("RU"));
        assertThat(companies.find(METRO)).hasValueSatisfying(c -> assertThat(c.kinds()).containsExactly(Companies.Kind.BUYER));
        assertThat(companies.find(MACHINES)).hasValueSatisfying(c -> assertThat(c.kinds()).containsExactly(Companies.Kind.MACHINE_OWNER));
        assertThat(companies.find(UUID.randomUUID())).isEmpty();

        assertThat(users.find(id(5, 110))).hasValueSatisfying(u -> assertThat(u.fullName()).isEqualTo("Platform Admin"));
        assertThat(users.find(id(5, 109))).hasValueSatisfying(u -> assertThat(u.fullName()).isEqualTo("Sample Worker 3"));

        assertThat(products.find(id(7, 101))).hasValueSatisfying(p -> {
            assertThat(p.name()).isEqualTo("Yellow peas");
            assertThat(p.priceMinor()).isEqualTo(2_500);
            assertThat(p.unit()).isEqualTo(Unit.KG);
            assertThat(p.quantityAvailable()).isEqualByComparingTo("20000");
            assertThat(p.companyId()).isEqualTo(FARM);
        });
        assertThat(products.find(id(7, 103))).hasValueSatisfying(p -> assertThat(p.priceMinor()).isEqualTo(2_800));
        assertThat(products.find(id(7, 104))).hasValueSatisfying(p -> assertThat(p.status()).isEqualTo(Products.Status.HIDDEN));
        assertThat(products.find(UUID.randomUUID())).isEmpty();
    }

    @Test
    void theSampleOrders_haveTheFixedSums() {
        assertThat(orders.find(ORDER_1)).hasValueSatisfying(o -> {
            assertThat(o.orderNumber()).isEqualTo("ORD-000001");
            assertThat(o.totalMinor()).isEqualTo(1_250_000);
            assertThat(o.currency()).isEqualTo(CurrencyCode.INR);
            assertThat(o.status()).isEqualTo(Orders.Status.DELIVERED);
            assertThat(o.buyerCompanyId()).isEqualTo(METRO);
            assertThat(o.sellerCompanyId()).isEqualTo(FARM);
            assertThat(o.paidOn()).isNull();
            assertThat(o.createdAt()).isEqualTo(Instant.parse("2026-12-01T06:30:00Z"));
            assertThat(o.lines()).singleElement().satisfies(l -> assertThat(l.quantity()).isEqualByComparingTo("500"));
        });
        assertThat(orders.find(ORDER_2)).hasValueSatisfying(o -> assertThat(o.totalMinor()).isEqualTo(3_200_000));
        assertThat(orders.find(UUID.randomUUID())).isEmpty();
    }

    /** One test, because the steps are remembered: ORD-000002 ends DELIVERED. */
    @Test
    void theStepsAreChecked_andRemembered() {
        assertThatThrownBy(() -> steps.lockConfirmed(ORDER_2)).isInstanceOf(IllegalTransactionStateException.class);
        assertThat(transaction.execute(tx -> steps.lockConfirmed(ORDER_2)).orderNumber()).isEqualTo("ORD-000002");
        assertThatThrownBy(() -> transaction.execute(tx -> steps.lockConfirmed(ORDER_1)))
                .satisfies(t -> assertThat(code(t)).isEqualTo("ORDER_NOT_CONFIRMED"));
        assertThatThrownBy(() -> transaction.execute(tx -> steps.lockConfirmed(UUID.randomUUID())))
                .satisfies(t -> assertThat(code(t)).isEqualTo("NOT_FOUND"));

        assertThatThrownBy(() -> steps.markDelivered(ORDER_1)).satisfies(t -> assertThat(code(t)).isEqualTo("ORDER_NOT_SHIPPED"));
        assertThatThrownBy(() -> steps.markShipped(ORDER_1)).satisfies(t -> assertThat(code(t)).isEqualTo("ORDER_NOT_CONFIRMED"));
        assertThatThrownBy(() -> steps.markShipped(UUID.randomUUID())).satisfies(t -> assertThat(code(t)).isEqualTo("NOT_FOUND"));
        assertThatThrownBy(() -> steps.markDelivered(UUID.randomUUID())).satisfies(t -> assertThat(code(t)).isEqualTo("NOT_FOUND"));

        assertThatThrownBy(() -> steps.markDelivered(ORDER_2)).satisfies(t -> assertThat(code(t)).isEqualTo("ORDER_NOT_SHIPPED"));
        steps.markShipped(ORDER_2);
        assertThat(orders.find(ORDER_2)).hasValueSatisfying(o -> assertThat(o.status()).isEqualTo(Orders.Status.SHIPPED));
        assertThatThrownBy(() -> steps.markShipped(ORDER_2)).satisfies(t -> assertThat(code(t)).isEqualTo("ORDER_NOT_CONFIRMED"));
        steps.markDelivered(ORDER_2);
        assertThat(orders.find(ORDER_2)).hasValueSatisfying(o -> assertThat(o.status()).isEqualTo(Orders.Status.DELIVERED));
    }

    @Test
    void theChecklists_followTheDocumentTypes() {
        assertThat(documents.checklist(ORDER_1)).hasSize(5).allSatisfy(d -> assertThat(d.status()).isEqualTo(TradeDocuments.Status.ACCEPTED))
                .first().satisfies(d -> assertThat(d.id()).isEqualTo(id(1, 201)));
        assertThat(documents.checklist(ORDER_2)).extracting(TradeDocuments.DocumentView::status).containsExactly(
                TradeDocuments.Status.UPLOADED, TradeDocuments.Status.MISSING, TradeDocuments.Status.MISSING,
                TradeDocuments.Status.MISSING, TradeDocuments.Status.MISSING);
        assertThat(documents.checklist(ORDER_2).getLast().id()).isEqualTo(id(1, 210));
        assertThat(documents.checklist(UUID.randomUUID())).isEmpty();
    }

    @Test
    void theShipment_carriesTheFreight() {
        assertThat(shipments.findByOrder(ORDER_1)).hasValueSatisfying(s -> {
            assertThat(s.id()).isEqualTo(id(2, 101));
            assertThat(s.freightMinor()).isEqualTo(50_000);
            assertThat(s.currency()).isEqualTo(CurrencyCode.INR);
            assertThat(s.status()).isEqualTo(Shipments.Status.DELIVERED);
        });
        assertThat(shipments.findByOrder(ORDER_2)).isEmpty();
    }

    @Test
    void theJobsAndMachines_areInRoubles() {
        assertThat(jobs.find(id(3, 101))).hasValueSatisfying(j -> {
            assertThat(j.payMinor()).isEqualTo(4_000_000);
            assertThat(j.payPer()).isEqualTo(Jobs.PayPer.MONTH);
            assertThat(j.currency()).isEqualTo(CurrencyCode.RUB);
        });
        assertThat(jobs.find(id(3, 102))).hasValueSatisfying(j -> assertThat(j.peopleNeeded()).isEqualTo(5));
        assertThat(machines.find(id(6, 101))).hasValueSatisfying(m -> assertThat(m.pricePerDayMinor()).isEqualTo(900_000));
        assertThat(machines.findBooking(id(6, 301))).hasValueSatisfying(b -> {
            assertThat(b.totalMinor()).isEqualTo(4_500_000);
            assertThat(b.status()).isEqualTo(Machines.BookingStatus.ACCEPTED);
        });
        assertThat(machines.findBooking(id(6, 302))).hasValueSatisfying(b -> assertThat(b.totalMinor()).isEqualTo(15_000_000));
    }

    @Test
    void theInvoice_addsFreightAndTax() {
        assertThat(invoices.findByOrder(ORDER_1)).hasValueSatisfying(i -> {
            assertThat(i.id()).isEqualTo(id(8, 101));
            assertThat(i.invoiceNumber()).isEqualTo("INV-000001");
            assertThat(i.subtotalMinor()).isEqualTo(1_300_000);
            assertThat(i.taxPercent()).isEqualByComparingTo("5.00");
            assertThat(i.taxMinor()).isEqualTo(65_000);
            assertThat(i.totalMinor()).isEqualTo(1_365_000);
            assertThat(i.paidMinor()).isEqualTo(500_000);
            assertThat(i.status()).isEqualTo(Invoices.Status.ISSUED);
            assertThat(i.paymentStatus()).isEqualTo(Invoices.PaymentStatus.PART_PAID);
        });
        assertThat(invoices.findByOrder(ORDER_2)).isEmpty();
    }
}
