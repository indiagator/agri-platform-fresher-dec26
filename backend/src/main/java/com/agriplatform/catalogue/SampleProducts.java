package com.agriplatform.catalogue;

import com.agriplatform.catalogue.api.Products;
import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.PageResponse;
import com.agriplatform.shared.Unit;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, sections 3.10 and 7): Sunny Steppe Farm's four products and its seller profile, invented.
 * <b>Group 7: delete this class (and the other {@code Sample*} classes here) in the pull request that adds the real {@link Products}.</b>
 */
@Component
class SampleProducts implements Products {

    static final UUID YELLOW_PEAS = UUID.fromString("00000007-0000-4000-8000-000000000101");
    static final UUID GREEN_LENTILS = UUID.fromString("00000007-0000-4000-8000-000000000102");
    static final UUID CHICKPEAS = UUID.fromString("00000007-0000-4000-8000-000000000103");
    static final UUID BUCKWHEAT = UUID.fromString("00000007-0000-4000-8000-000000000104");
    private static final UUID SUNNY_STEPPE = UUID.fromString("00000005-0000-4000-8000-000000000201");

    /** What {@code GET /api/v1/catalogue/sellers/{companyId}} answers. */
    record SellerView(UUID companyId, String about, List<String> regionsServed) {}

    private static final List<ProductView> ALL = List.of(
            product(YELLOW_PEAS, "Yellow peas", "20000.000", 2_500, Status.ACTIVE),
            product(GREEN_LENTILS, "Green lentils", "8000.000", 3_200, Status.ACTIVE),
            product(CHICKPEAS, "Chickpeas", "5000.000", 2_800, Status.ACTIVE),
            product(BUCKWHEAT, "Buckwheat", "1000.000", 4_100, Status.HIDDEN));

    private static final List<SellerView> SELLERS = List.of(new SellerView(SUNNY_STEPPE,
            "A family farm on the Kuban steppe growing pulses and grain for export.", List.of("India")));

    private final CurrentUser currentUser;

    SampleProducts(CurrentUser currentUser) { this.currentUser = currentUser; }

    private static ProductView product(UUID id, String name, String quantity, long priceMinor, Status status) {
        return new ProductView(id, SUNNY_STEPPE, name, "Pulses", "A", Unit.KG, new BigDecimal(quantity), priceMinor, CurrencyCode.INR, status);
    }

    @Override
    public Optional<ProductView> find(UUID productId) {
        return ALL.stream().filter(p -> p.id().equals(productId)).findFirst();
    }

    /** Everyone sees ACTIVE products; a HIDDEN one only its own seller. */
    private boolean visible(ProductView p) {
        return p.status() == Status.ACTIVE || chosenCompany().filter(p.companyId()::equals).isPresent();
    }

    private Optional<UUID> chosenCompany() {
        try {
            return Optional.of(currentUser.companyId());
        } catch (ApiException noCompany) {
            return Optional.empty();
        }
    }

    List<ProductView> matching(String q, String category, UUID companyId) {
        String text = q == null ? "" : q.strip().toLowerCase();
        return ALL.stream().filter(this::visible)
                .filter(p -> p.name().toLowerCase().contains(text))
                .filter(p -> category == null || p.category().equalsIgnoreCase(category))
                .filter(p -> companyId == null || p.companyId().equals(companyId))
                .toList();
    }

    PageResponse<ProductView> list(String q, String category, UUID companyId, int page, int size) {
        return PageResponse.fromList(matching(q, category, companyId), page, size);
    }

    ProductView get(UUID id) {
        return find(id).filter(this::visible).orElseThrow(() -> ApiException.notFound("Product"));
    }

    SellerView seller(UUID companyId) {
        return SELLERS.stream().filter(s -> s.companyId().equals(companyId)).findFirst()
                .orElseThrow(() -> ApiException.notFound("Seller"));
    }
}
