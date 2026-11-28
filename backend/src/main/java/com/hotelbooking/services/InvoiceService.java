package com.hotelbooking.services;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.openpdf.text.Chunk;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.Image;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.hotelbooking.DTO.RequestDownloadPdf;
import com.hotelbooking.DTO.ResponseInvoiceDetail;
import com.hotelbooking.entity.Booking;
import com.hotelbooking.entity.Invoice;
import com.hotelbooking.entity.User;
import com.hotelbooking.repository.BookingRepository;
import com.hotelbooking.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceService {

	private final BookingRepository bookingRepository;
	private final InvoiceRepository invoiceRepository;
	private final QrCodeService qrCodeService;

	@Transactional
	public Invoice generateAndSaveInvoice(Booking booking) throws Exception {
		String invoiceNumber = "INV-" + System.currentTimeMillis();
		String fileName = invoiceNumber + ".pdf";

		Path uploadDir = Paths.get("uploads", "invoices");
		if (!Files.exists(uploadDir)) {
			Files.createDirectories(uploadDir);
		}
		Path filePath = uploadDir.resolve(fileName);

		var savedQrCode = qrCodeService.generateAndSaveQrCode(
				"CHECKIN-" + booking.getId(),
				"booking-" + booking.getId() + ".png", 150, 150);

		booking.setQrCode(savedQrCode.getPublicPath());
		bookingRepository.save(booking);
		byte[] qrCodeBytes = savedQrCode.getImageBytes();

		Document document = new Document(PageSize.A4, 36, 36, 36, 36);

		try (OutputStream out = Files.newOutputStream(filePath)) {
			PdfWriter.getInstance(document, out);
			document.open();

			Font titleFont =
					FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
			Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
			Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

			Paragraph title = new Paragraph("INVOICE BOOKING HOTEL", titleFont);
			title.setAlignment(Element.ALIGN_CENTER);
			title.setSpacingAfter(20);
			document.add(title);

			document.add(new Paragraph("No. Invoice : " + invoiceNumber,
					normalFont));
			document.add(new Paragraph(
					"Nama Tamu   : " + booking.getGuestName(), normalFont));
			document.add(new Paragraph(
					"Email       : " + booking.getGuestEmail(), normalFont));
			document.add(new Paragraph(
					"Check-in    : " + booking.getCheckInPlan(), normalFont));
			document.add(new Paragraph(
					"Check-out   : " + booking.getCheckOutPlan(), normalFont));
			document.add(Chunk.NEWLINE);

			PdfPTable table = new PdfPTable(2);
			table.setWidthPercentage(100);
			table.setWidths(new float[] { 3, 2 });

			addCell(table, "Keterangan", boldFont, Element.ALIGN_CENTER);
			addCell(table, "Jumlah", boldFont, Element.ALIGN_CENTER);

			addCell(table, "Subtotal Biaya Kamar", normalFont,
					Element.ALIGN_LEFT);
			addCell(table, "Rp " + booking.getSubTotal(), normalFont,
					Element.ALIGN_RIGHT);

			addCell(table, "Pajak & Layanan (10%)", normalFont,
					Element.ALIGN_LEFT);
			addCell(table, "Rp " + booking.getTaxAmount(), normalFont,
					Element.ALIGN_RIGHT);

			addCell(table, "Total Pembayaran", boldFont, Element.ALIGN_LEFT);
			addCell(table, "Rp " + booking.getTotalAmount(), boldFont,
					Element.ALIGN_RIGHT);

			document.add(table);
			document.add(Chunk.NEWLINE);

			Paragraph qrTitle =
					new Paragraph("Scan QR Code ini saat Check-in:", boldFont);
			qrTitle.setAlignment(Element.ALIGN_CENTER);
			qrTitle.setSpacingAfter(10);
			document.add(qrTitle);

			Image qrCodeImage = Image.getInstance(qrCodeBytes);
			qrCodeImage.setAlignment(Element.ALIGN_CENTER);
			document.add(qrCodeImage);

			// Tutup PDF di dalam try block sebelum OutputStream ditutup!
			document.close();
			log.info("PDF Invoice berhasil dibuat di: {}",
					filePath.toAbsolutePath());
		}

		Invoice invoice = new Invoice();
		invoice.setBooking(booking);
		invoice.setUser(booking.getUser());
		invoice.setInvoiceNumber(invoiceNumber);
		invoice.setSubTotal(booking.getSubTotal());
		invoice.setTaxAmount(booking.getTaxAmount());
		invoice.setTotalAmount(booking.getTotalAmount());

		String dbUrl = "/uploads/invoices/" + fileName;
		invoice.setPdfUrl(dbUrl);
		invoice.setIssuedAt(LocalDateTime.now());

		return invoiceRepository.save(invoice);
	}

	@Transactional(readOnly = true)
	public ResponseInvoiceDetail getInvoiceByBookingId(String bookingId,
			User user) {
		Invoice invoice = invoiceRepository.findByBooking_Id(bookingId)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "Invoice tidak ditemukan"));

		if (user != null && invoice.getUser() != null
				&& !invoice.getUser().getId().equals(user.getId())) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Invoice tidak ditemukan");
		}

		Booking booking = invoice.getBooking();
		long betweenDays = Math.max(1,
				ChronoUnit.DAYS.between(booking.getCheckInPlan().toLocalDate(),
						booking.getCheckOutPlan().toLocalDate()));

		return ResponseInvoiceDetail.builder().qrCode(booking.getQrCode())
				.invoiceNumber(invoice.getInvoiceNumber())
				.issuedAt(invoice.getIssuedAt()).name(booking.getGuestName())
				.room(booking.getRoomTypeName())
				.checkInPlan(booking.getCheckInPlan())
				.checkOutPlan(booking.getCheckOutPlan())
				.betweenDays(betweenDays).totalAmount(invoice.getTotalAmount())
				.taxAmount(invoice.getTaxAmount())
				.subTotal(invoice.getSubTotal()).pdfUrl(invoice.getPdfUrl())
				.build();
	}

	public Resource downloadPdf(RequestDownloadPdf dto) {
		try {
			String rawPdfUrl = dto.getPdfUrl();
			Invoice invoice = invoiceRepository.findByPdfUrl(rawPdfUrl)
					.or(() -> invoiceRepository
							.findByPdfUrl("/uploads/invoices/" + rawPdfUrl))
					.or(() -> invoiceRepository.findById(rawPdfUrl))
					.orElseThrow(() -> new ResponseStatusException(
							HttpStatus.NOT_FOUND, "Invoice tidak ditemukan"));

			String cleanPath = invoice.getPdfUrl().startsWith("/")
					? invoice.getPdfUrl().substring(1)
					: invoice.getPdfUrl();
			Path filePath = Paths.get(cleanPath);
			Resource resource = new UrlResource(filePath.toUri());

			if (resource.exists() && resource.isReadable()) {
				return resource;
			} else {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND,
						"File PDF tidak ditemukan di server");
			}
		}
		catch (ResponseStatusException e) {
			throw e;
		}
		catch (Exception e) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
					"Gagal mengunduh PDF");
		}
	}

	private void addCell(PdfPTable table, String text, Font font,
			int alignment) {
		var cell = new PdfPCell(new Phrase(text, font));
		cell.setHorizontalAlignment(alignment);
		cell.setPadding(8);
		cell.setBorderColor(new java.awt.Color(200, 200, 200)); // Warna border abu muda
		table.addCell(cell);
	}
}
