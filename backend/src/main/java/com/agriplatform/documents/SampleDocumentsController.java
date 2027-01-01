package com.agriplatform.documents;

import com.agriplatform.documents.SampleTradeDocuments.DocumentTypeView;
import com.agriplatform.documents.api.TradeDocuments.DocumentView;
import com.agriplatform.documents.api.TradeDocuments.Status;
import com.agriplatform.shared.PageResponse;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Sample web addresses (docs/contracts.md, section 6), answered from the sample records. Thin: each calls one method.
 * The steps (upload, accept, reject) are Group 1's to build.
 * <b>Group 1: replace it with the real controller, calling the real services.</b>
 */
@RestController
@RequestMapping("/api/v1/documents")
class SampleDocumentsController {

    private final SampleTradeDocuments documents;

    SampleDocumentsController(SampleTradeDocuments documents) { this.documents = documents; }

    @GetMapping("/document-types")
    PageResponse<DocumentTypeView> types(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return documents.types(page, size);
    }

    @GetMapping("/trade-documents")
    PageResponse<DocumentView> list(@RequestParam(required = false) UUID orderId, @RequestParam(required = false) Status status,
                                    @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return documents.list(orderId, status, page, size);
    }

    @GetMapping("/trade-documents/{id}")
    DocumentView get(@PathVariable UUID id) {
        return documents.get(id);
    }

    /** The document's file (docs/contracts.md, section 4). Sample: a placeholder PDF under the document's own file name. */
    @GetMapping("/trade-documents/{id}/file")
    ResponseEntity<byte[]> file(@PathVariable UUID id) {
        SampleTradeDocuments.SampleFile file = documents.file(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(file.fileName()).build().toString())
                .body(file.content());
    }
}
