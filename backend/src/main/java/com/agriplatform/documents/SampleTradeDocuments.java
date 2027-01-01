package com.agriplatform.documents;

import com.agriplatform.core.api.CurrentUser;
import com.agriplatform.documents.api.TradeDocuments;
import com.agriplatform.orders.api.Orders;
import com.agriplatform.shared.ApiException;
import com.agriplatform.shared.PageResponse;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Sample answer (docs/contracts.md, sections 3.10 and 7): the five document types, ORD-000001's five documents (all ACCEPTED) and
 * ORD-000002's (the packing list UPLOADED, the rest MISSING). The file names are invented.
 * <b>Group 1: delete this class (and the other {@code Sample*} classes here) in the pull request that adds the real {@link TradeDocuments}.</b>
 */
@Component
class SampleTradeDocuments implements TradeDocuments {

    static final UUID ORDER_1 = UUID.fromString("00000004-0000-4000-8000-000000000301");
    static final UUID ORDER_2 = UUID.fromString("00000004-0000-4000-8000-000000000302");

    enum AppliesWhen { ALWAYS, CROSS_BORDER }

    /** What {@code GET /api/v1/documents/document-types} answers for each one. */
    record DocumentTypeView(UUID id, String code, String name, AppliesWhen appliesWhen) {}

    static final List<DocumentTypeView> TYPES = List.of(
            type(1, "PACKING_LIST", "Packing list", AppliesWhen.ALWAYS),
            type(2, "CERTIFICATE_OF_ORIGIN", "Certificate of origin", AppliesWhen.CROSS_BORDER),
            type(3, "PLANT_HEALTH_CERTIFICATE", "Plant health certificate", AppliesWhen.CROSS_BORDER),
            type(4, "EXPORT_DECLARATION", "Export declaration", AppliesWhen.CROSS_BORDER),
            type(5, "IMPORT_DECLARATION", "Import declaration", AppliesWhen.CROSS_BORDER));

    private static final List<DocumentView> ALL = documents();

    private final Orders orders;
    private final CurrentUser currentUser;

    SampleTradeDocuments(Orders orders, CurrentUser currentUser) {
        this.orders = orders;
        this.currentUser = currentUser;
    }

    private static DocumentTypeView type(int n, String code, String name, AppliesWhen appliesWhen) {
        return new DocumentTypeView(UUID.fromString("00000001-0000-4000-8000-0000000001%02d".formatted(n)), code, name, appliesWhen);
    }

    private static List<DocumentView> documents() {
        var all = new ArrayList<DocumentView>();
        for (int i = 0; i < TYPES.size(); i++) {
            DocumentTypeView t = TYPES.get(i);
            String file = t.code().toLowerCase().replace('_', '-');
            all.add(new DocumentView(id(1 + i), ORDER_1, t.code(), t.name(), Status.ACCEPTED, file + "-ORD-000001.pdf", null));
            boolean uploaded = i == 0;
            all.add(new DocumentView(id(6 + i), ORDER_2, t.code(), t.name(), uploaded ? Status.UPLOADED : Status.MISSING,
                    uploaded ? file + "-ORD-000002.pdf" : null, null));
        }
        all.sort((a, b) -> a.id().compareTo(b.id()));
        return List.copyOf(all);
    }

    private static UUID id(int n) { return UUID.fromString("00000001-0000-4000-8000-0000000002%02d".formatted(n)); }

    @Override
    public List<DocumentView> checklist(UUID orderId) {
        return ALL.stream().filter(d -> d.orderId().equals(orderId)).toList();
    }

    // The web addresses: the chosen company sees the documents of the orders it buys or sells in; someone else's answers 404.

    private boolean mine(DocumentView d) {
        UUID company = currentUser.companyId();
        return orders.find(d.orderId()).filter(o -> company.equals(o.buyerCompanyId()) || company.equals(o.sellerCompanyId())).isPresent();
    }

    List<DocumentView> myDocuments(UUID orderId, Status status) {
        return ALL.stream().filter(this::mine)
                .filter(d -> orderId == null || d.orderId().equals(orderId))
                .filter(d -> status == null || d.status() == status)
                .toList();
    }

    PageResponse<DocumentView> list(UUID orderId, Status status, int page, int size) {
        return PageResponse.fromList(myDocuments(orderId, status), page, size);
    }

    DocumentView get(UUID id) {
        return ALL.stream().filter(d -> d.id().equals(id) && mine(d)).findFirst().orElseThrow(() -> ApiException.notFound("Trade document"));
    }

    /**
     * {@code GET /trade-documents/{id}/file}: the same tiny placeholder PDF for every sample document that has a file, under its
     * own file name. 404 while MISSING, and for someone else's document. The real one opens the file through {@code FileStore}.
     */
    SampleFile file(UUID id) {
        String name = get(id).fileName();
        if (name == null) throw ApiException.notFound("File");
        return new SampleFile(name, PLACEHOLDER_PDF);
    }

    record SampleFile(String fileName, byte[] content) {}

    /** One blank page: the smallest PDF most viewers open. */
    static final byte[] PLACEHOLDER_PDF = ("%PDF-1.4\n1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n"
            + "2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj\n"
            + "3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 595 842]>>endobj\n"
            + "trailer<</Root 1 0 R>>\n%%EOF\n").getBytes(StandardCharsets.US_ASCII);

    PageResponse<DocumentTypeView> types(int page, int size) {
        return PageResponse.fromList(TYPES, page, size);
    }

    /** "Packing list · ORD-000001", for search. */
    String title(DocumentView d) {
        return d.typeName() + orders.find(d.orderId()).map(o -> " · " + o.orderNumber()).orElse("");
    }
}
