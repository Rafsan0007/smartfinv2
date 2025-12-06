package com.example.demo.service;

import com.example.demo.model.Transaction;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class PdfService {

    public byte[] generateTransactionReport(List<Transaction> transactions, String username) {
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Header
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("SmartFin - Expense Report for " + username, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(Chunk.NEWLINE);

            // Table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.addCell("Date");
            table.addCell("Description");
            table.addCell("Category");
            table.addCell("Amount (Taka)");

            for (Transaction t : transactions) {
                table.addCell(t.getDate().toString());
                table.addCell(t.getDescription());
                table.addCell(t.getCategory());

                String amount = String.valueOf(t.getAmount());
                if (t.getType().equals("Income")) amount = "+ " + amount;
                else amount = "- " + amount;

                table.addCell(amount);
            }

            document.add(table);
            document.close();

        } catch (DocumentException e) {
            e.printStackTrace();
        }

        return out.toByteArray();
    }
}
