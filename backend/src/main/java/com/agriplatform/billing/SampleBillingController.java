package com.agriplatform.billing;

import com.agriplatform.billing.SampleInvoices.InvoiceDetail;
import com.agriplatform.billing.SampleInvoices.Statement;
import com.agriplatform.billing.api.Invoices.InvoiceView;
import com.agriplatform.billing.api.Invoices.PaymentStatus;
import com.agriplatform.shared.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Sample web addresses (docs/contracts.md, section 6), answered from the sample records. Thin: each calls one method.
 * The steps (draft, issue, pay, refund) are Group 8's to build.
 * <b>Group 8: replace it with the real controller, calling the real services.</b>
 */
@RestController
@RequestMapping("/api/v1/billing")
class SampleBillingController {

    private final SampleInvoices invoices;

    SampleBillingController(SampleInvoices invoices) { this.invoices = invoices; }

    @GetMapping("/invoices")
    PageResponse<InvoiceView> list(@RequestParam(required = false) UUID orderId, @RequestParam(required = false) PaymentStatus paymentStatus,
                                   @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return invoices.list(orderId, paymentStatus, page, size);
    }

    @GetMapping("/invoices/{id}")
    InvoiceDetail get(@PathVariable UUID id) {
        return invoices.get(id);
    }

    @GetMapping("/statement")
    Statement statement() {
        return invoices.statement();
    }

    @GetMapping("/audit/invoices")
    PageResponse<InvoiceView> auditList(@RequestParam(required = false) UUID companyId, @RequestParam(required = false) UUID orderId,
                                        @RequestParam(required = false) PaymentStatus paymentStatus,
                                        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return invoices.auditList(companyId, orderId, paymentStatus, page, size);
    }

    @GetMapping("/audit/invoices/{id}")
    InvoiceDetail auditGet(@PathVariable UUID id) {
        return invoices.auditGet(id);
    }
}
