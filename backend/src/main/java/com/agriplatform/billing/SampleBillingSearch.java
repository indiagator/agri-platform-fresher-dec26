package com.agriplatform.billing;

import com.agriplatform.billing.api.Invoices.InvoiceView;
import com.agriplatform.billing.api.Invoices.Status;
import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.SearchProvider;
import com.agriplatform.shared.SummaryProvider;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Sample search and dashboard figures for Billing (docs/contracts.md, section 2): only the chosen company's invoices.
 * <b>Group 8: delete this class in the same pull request that adds the real ones.</b>
 */
@Component
class SampleBillingSearch implements SearchProvider, SummaryProvider {

    private final SampleInvoices invoices;
    private final CurrentUser currentUser;

    SampleBillingSearch(SampleInvoices invoices, CurrentUser currentUser) {
        this.invoices = invoices;
        this.currentUser = currentUser;
    }

    @Override
    public String module() { return "billing"; }

    @Override
    public List<Hit> search(String text, int limit) {
        if (text == null || text.isBlank()) return List.of();
        String q = text.strip().toLowerCase();
        try {
            return invoices.myInvoices(null, null).stream()
                    .map(i -> new Hit("INVOICE", i.id(), i.invoiceNumber(), invoices.subtitle(i), "/billing/invoices/" + i.id()))
                    .filter(h -> (h.title() + " " + h.subtitle()).toLowerCase().contains(q)).limit(limit).toList();
        } catch (ApiException noCompany) {
            return List.of();
        }
    }

    @Override
    public List<Figure> summary() {
        UUID company;
        try {
            company = currentUser.companyId();
        } catch (ApiException noCompany) {
            return List.of();
        }
        var statement = invoices.statement();
        long toIssue = invoices.myInvoices(null, null).stream()
                .filter(i -> i.status() == Status.DRAFT && i.sellerCompanyId().equals(company)).count();
        return List.of(new Figure("Still due", money(statement.balanceMinor(), statement.currency()), "/billing/statement"),
                new Figure("Invoices to issue", String.valueOf(toIssue), "/billing/invoices"));
    }

    /** 865000 INR is "₹8,650.00". Never through a double: the minor units go straight into a BigDecimal. */
    static String money(long minor, CurrencyCode currency) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag(currency == CurrencyCode.INR ? "en-IN" : "ru-RU"));
        format.setCurrency(Currency.getInstance(currency.name()));
        return format.format(BigDecimal.valueOf(minor, 2));
    }
}
