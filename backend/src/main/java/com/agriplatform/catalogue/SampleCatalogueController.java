package com.agriplatform.catalogue;

import com.agriplatform.catalogue.SampleProducts.SellerView;
import com.agriplatform.catalogue.api.Products.ProductView;
import com.agriplatform.shared.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Sample web addresses (docs/contracts.md, section 6), answered from the sample records. Thin: each calls one method.
 * <b>Group 7: replace it with the real controller, calling the real services.</b>
 */
@RestController
@RequestMapping("/api/v1/catalogue")
class SampleCatalogueController {

    private final SampleProducts products;

    SampleCatalogueController(SampleProducts products) { this.products = products; }

    @GetMapping("/products")
    PageResponse<ProductView> products(@RequestParam(required = false) String q, @RequestParam(required = false) String category,
                                       @RequestParam(required = false) UUID companyId,
                                       @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return products.list(q, category, companyId, page, size);
    }

    @GetMapping("/products/{id}")
    ProductView product(@PathVariable UUID id) {
        return products.get(id);
    }

    @GetMapping("/sellers/{companyId}")
    SellerView seller(@PathVariable UUID companyId) {
        return products.seller(companyId);
    }
}
