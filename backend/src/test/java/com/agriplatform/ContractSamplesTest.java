package com.agriplatform;

import com.agriplatform.catalogue.api.Products;
import com.agriplatform.core.api.Companies;
import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.core.api.Role;
import com.agriplatform.orders.api.OrderSteps;
import com.agriplatform.orders.api.Orders;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.Unit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** docs/contracts.md, sections 3.5 and 7: the sample answers behind the api interfaces, with the fixed ids and sums. */
@DatabaseTest
class ContractSamplesTest {

    static final UUID FARM = UUID.fromString("00000005-0000-4000-8000-000000000201");
    static final UUID METRO = UUID.fromString("00000005-0000-4000-8000-000000000202");
    static final UUID MACHINES = UUID.fromString("00000005-0000-4000-8000-000000000203");
    static final UUID ORDER_1 = UUID.fromString("00000004-0000-4000-8000-000000000301");
    static final UUID ORDER_2 = UUID.fromString("00000004-0000-4000-8000-000000000302");

    @Autowired CurrentUser currentUser;
    @Autowired Companies companies;
    @Autowired Products products;
    @Autowired Orders orders;
    @Autowired OrderSteps steps;

    @AfterEach
    void noRequest() { RequestContextHolder.resetRequestAttributes(); }

    private static void request(String companyHeader) {
        MockHttpServletRequest r = new MockHttpServletRequest();
        if (companyHeader != null) r.addHeader("X-Company-Id", companyHeader);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(r));
    }

    private static String code(Throwable t) { return ((ApiException) t).error(); }

    @Test
    void theSamplePerson_isMetrosOwner_andTheHeaderSwitchesSides() {
        request(null);
        assertThat(currentUser.userId()).isEqualTo(UUID.fromString("00000005-0000-4000-8000-000000000103"));
        assertThatThrownBy(currentUser::companyId).satisfies(t -> assertThat(code(t)).isEqualTo("COMPANY_REQUIRED"));

        request(METRO.toString());
        assertThat(currentUser.companyId()).isEqualTo(METRO);
        currentUser.require(Role.OWNER);

        request(FARM.toString());
        assertThat(currentUser.userId()).isEqualTo(UUID.fromString("00000005-0000-4000-8000-000000000101"));
        assertThat(currentUser.companyId()).isEqualTo(FARM);
        assertThat(currentUser.companies()).singleElement()
                .satisfies(m -> assertThat(m.role()).isEqualTo(Role.OWNER))
                .satisfies(m -> assertThat(m.companyName()).isEqualTo("Sunny Steppe Farm"));

        request(UUID.randomUUID().toString());
        assertThatThrownBy(currentUser::companyId).satisfies(t -> assertThat(code(t)).isEqualTo("FORBIDDEN"));
        request("not-an-id");
        assertThatThrownBy(currentUser::companyId).satisfies(t -> assertThat(code(t)).isEqualTo("VALIDATION_ERROR"));
    }

    @Test
    void theSampleCompaniesAndProducts_haveTheFixedIds() {
        assertThat(companies.find(FARM)).hasValueSatisfying(c -> assertThat(c.country()).isEqualTo("RU"));
        assertThat(companies.find(METRO)).hasValueSatisfying(c -> assertThat(c.kinds()).containsExactly(Companies.Kind.BUYER));
        assertThat(companies.find(MACHINES)).hasValueSatisfying(c -> assertThat(c.kinds()).containsExactly(Companies.Kind.MACHINE_OWNER));
        assertThat(companies.find(UUID.randomUUID())).isEmpty();

        assertThat(products.find(UUID.fromString("00000007-0000-4000-8000-000000000101"))).hasValueSatisfying(p -> {
            assertThat(p.name()).isEqualTo("Yellow peas");
            assertThat(p.priceMinor()).isEqualTo(2_500);
            assertThat(p.unit()).isEqualTo(Unit.KG);
            assertThat(p.quantityAvailable()).isEqualByComparingTo("20000");
            assertThat(p.companyId()).isEqualTo(FARM);
        });
        assertThat(products.find(UUID.fromString("00000007-0000-4000-8000-000000000102")))
                .hasValueSatisfying(p -> assertThat(p.quantityAvailable()).isEqualByComparingTo("8000"));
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
            assertThat(o.lines()).singleElement().satisfies(l -> assertThat(l.quantity()).isEqualByComparingTo("500"));
        });
        assertThat(orders.find(ORDER_2)).hasValueSatisfying(o -> assertThat(o.totalMinor()).isEqualTo(3_200_000));
        assertThat(orders.find(UUID.randomUUID())).isEmpty();
    }

    @Test
    void theStepsAreChecked_andRemembered() {
        assertThatThrownBy(() -> steps.markDelivered(ORDER_1)).satisfies(t -> assertThat(code(t)).isEqualTo("ORDER_NOT_SHIPPED"));
        assertThatThrownBy(() -> steps.markShipped(ORDER_1)).satisfies(t -> assertThat(code(t)).isEqualTo("ORDER_NOT_CONFIRMED"));
        assertThatThrownBy(() -> steps.markShipped(UUID.randomUUID())).satisfies(t -> assertThat(code(t)).isEqualTo("NOT_FOUND"));

        assertThatThrownBy(() -> steps.markDelivered(ORDER_2)).satisfies(t -> assertThat(code(t)).isEqualTo("ORDER_NOT_SHIPPED"));
        steps.markShipped(ORDER_2);
        assertThat(orders.find(ORDER_2)).hasValueSatisfying(o -> assertThat(o.status()).isEqualTo(Orders.Status.SHIPPED));
        assertThatThrownBy(() -> steps.markShipped(ORDER_2)).satisfies(t -> assertThat(code(t)).isEqualTo("ORDER_NOT_CONFIRMED"));
        steps.markDelivered(ORDER_2);
        assertThat(orders.find(ORDER_2)).hasValueSatisfying(o -> assertThat(o.status()).isEqualTo(Orders.Status.DELIVERED));
    }
}
