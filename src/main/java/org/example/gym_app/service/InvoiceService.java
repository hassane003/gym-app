package org.example.gym_app.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.example.gym_app.model.Invoice;
import org.example.gym_app.model.Member;
import org.example.gym_app.model.Payment;
import org.example.gym_app.repository.InvoiceRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@ApplicationScoped
public class InvoiceService {

    @Inject
    InvoiceRepository invoiceRepository;

    @Inject
    MemberService memberService;

    @Inject
    PaymentService paymentService;

    private final Path uploadsDir = Path.of("uploads");

    public Invoice createInvoice(Long memberId, Long amountCents) {
        Member member = memberService.findById(memberId).orElseThrow();
        Invoice inv = new Invoice();
        inv.setMember(member);
        inv.setAmountCents(amountCents);
        inv.setIssuedAt(LocalDateTime.now());
        inv.setDueAt(null);
        inv.setPaid(false);
        Invoice saved = invoiceRepository.save(inv);
        try {
            String pdfPath = generatePdf(saved);
            saved.setInvoicePdfPath(pdfPath);
            invoiceRepository.save(saved);
        } catch (IOException e) {
            // log error in real app
            e.printStackTrace();
        }
        return saved;
    }

    public Optional<Invoice> findById(Long id) { return invoiceRepository.findById(id); }

    @Transactional
    public Invoice markPaid(Long invoiceId, Long paymentId) {
        Invoice inv = invoiceRepository.findById(invoiceId).orElseThrow();
        Payment p = paymentService.findById(paymentId).orElseThrow();
        inv.setPaid(true);
        inv.setPayment(p);
        invoiceRepository.save(inv);
        return inv;
    }

    private String generatePdf(Invoice invoice) throws IOException {
        if (!Files.exists(uploadsDir)) Files.createDirectories(uploadsDir);
        String filename = "invoice-" + invoice.getId() + ".pdf";
        Path out = uploadsDir.resolve(filename);

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 20);
                cs.newLineAtOffset(50, 750);
                cs.showText("Facture #" + invoice.getId());
                cs.endText();

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.newLineAtOffset(50, 720);
                cs.showText("Membre: " + invoice.getMember().getFirstName() + " " + invoice.getMember().getLastName());
                cs.endText();

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.newLineAtOffset(50, 700);
                cs.showText("Montant: " + (invoice.getAmountCents() / 100.0) + " " + invoice.getCurrency());
                cs.endText();

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 10);
                cs.newLineAtOffset(50, 680);
                cs.showText("Émis le: " + invoice.getIssuedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                cs.endText();
            }
            doc.save(out.toFile());
        }
        return out.toString();
    }
}

