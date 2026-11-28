package com.hotelbooking.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.hotelbooking.DTO.RequestDownloadPdf;
import com.hotelbooking.DTO.ResponseInvoiceDetail;
import com.hotelbooking.common.annotations.ResponseMessage;
import com.hotelbooking.entity.User;
import com.hotelbooking.services.InvoiceService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    @ResponseMessage(value = "Success Get Invoice")
    @GetMapping(path = "booking/{bookingId}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseInvoiceDetail getInvoiceByBookingId(
            @PathVariable("bookingId") String bookingId,
            @AuthenticationPrincipal User user) {
        return invoiceService.getInvoiceByBookingId(bookingId, user);
    }

    @ResponseMessage(value = "Success Download Invoice")
    @GetMapping(path = "{pdfUrl}/pdf",
            produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<Resource> downloadPdf(
            @PathVariable("pdfUrl") String pdfUrl) {
        RequestDownloadPdf requestDownloadPdf = new RequestDownloadPdf();
        requestDownloadPdf.setPdfUrl(pdfUrl);
        Resource resource = invoiceService.downloadPdf(requestDownloadPdf);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

}
