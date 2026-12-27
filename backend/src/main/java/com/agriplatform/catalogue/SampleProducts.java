package com.agriplatform.catalogue;

import com.agriplatform.catalogue.api.Products;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.Unit;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, sections 3.5 and 7): Sunny Steppe Farm's two products, invented.
 * <b>Group 7: delete this class in the same pull request that adds the real {@link Products}.</b>
 */
@Component
class SampleProducts implements Products {

    static final UUID YELLOW_PEAS = UUID.fromString("00000007-0000-4000-8000-000000000101");
    static final UUID GREEN_LENTILS = UUID.fromString("00000007-0000-4000-8000-000000000102");
    private static final UUID SUNNY_STEPPE = UUID.fromString("00000005-0000-4000-8000-000000000201");

    private static final Map<UUID, ProductView> ALL = Map.of(
            YELLOW_PEAS, new ProductView(YELLOW_PEAS, SUNNY_STEPPE, "Yellow peas", "Pulses", "A", Unit.KG,
                    new BigDecimal("20000.000"), 2_500, CurrencyCode.INR, Status.ACTIVE),
            GREEN_LENTILS, new ProductView(GREEN_LENTILS, SUNNY_STEPPE, "Green lentils", "Pulses", "A", Unit.KG,
                    new BigDecimal("8000.000"), 3_200, CurrencyCode.INR, Status.ACTIVE));

    @Override
    public Optional<ProductView> find(UUID productId) {
        return Optional.ofNullable(productId == null ? null : ALL.get(productId));
    }
}
