package org.example.gym_app.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.example.gym_app.model.Payment;
import org.example.gym_app.model.Member;

import java.io.ByteArrayOutputStream;

public class InvoicePdfGenerator {

    @SuppressWarnings("deprecation")
    public static byte[] generateInvoice(Payment p) {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 20);
                cs.newLineAtOffset(50, 700);
                cs.showText("FACTURE - GYM PRO");
                cs.endText();

                // Get member from subscription
                Member member = null;
                if (p.getSubscription() != null && p.getSubscription().getMember() != null) {
                    member = p.getSubscription().getMember();
                }

                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.newLineAtOffset(50, 660);
                cs.showText("Facture N: " + p.getId());
                cs.newLineAtOffset(0, -20);
                cs.showText("Client: " + (member != null ? member.getFirstName() + " " + member.getLastName() : "N/A"));
                cs.newLineAtOffset(0, -20);
                cs.showText("Email: " + (member != null ? member.getEmail() : "N/A"));
                cs.newLineAtOffset(0, -20);
                cs.showText("----------------------------------------");
                cs.newLineAtOffset(0, -20);
                cs.showText("Montant: " + p.getAmount() + " EUR");
                cs.newLineAtOffset(0, -20);
                cs.showText("Methode: " + (p.getPaymentMethod() != null ? p.getPaymentMethod() : "N/A"));
                cs.newLineAtOffset(0, -20);
                cs.showText("Reference: " + (p.getReference() != null ? p.getReference() : "-"));
                cs.newLineAtOffset(0, -20);
                cs.showText("Date: " + (p.getPaymentDate() != null ? p.getPaymentDate().toString() : "N/A"));
                cs.newLineAtOffset(0, -40);
                cs.showText("Merci pour votre confiance!");
                cs.endText();
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF: " + e.getMessage(), e);
        }
    }
}
