package report;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.ExceptionConverter;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import logic.MoneyRules;
import model.EmployeeInfo;
import model.PayrollSummary;

public class PdfPayslipWriter {
    public void write(PayrollSummary summary, Path destination, boolean replaceExisting) throws IOException {
        Path target = destination.toAbsolutePath();
        Path temporary = Files.createTempFile(target.getParent(), "payslip-", ".pdf");
        try {
            writePdf(summary, temporary);
            if (replaceExisting) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            } else {
                Files.move(temporary, target);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void writePdf(PayrollSummary summary, Path target) throws IOException {
        Document document = new Document();
        try (OutputStream output = Files.newOutputStream(target)) {
            PdfWriter.getInstance(document, output);
            document.open();
            try {
                EmployeeInfo employee = summary.employee();
                Font heading = new Font(Font.FontFamily.HELVETICA, 21, Font.BOLD);
                document.add(new Paragraph("Employee payslip", heading));
                document.add(new Paragraph("Employee ID: " + employee.id()));
                document.add(new Paragraph("Employee: " + employee.firstName() + " " + employee.lastName()));

                PdfPTable amounts = new PdfPTable(new float[] {3, 1});
                amounts.setWidthPercentage(100);
                amounts.setSpacingBefore(18);
                amounts.getDefaultCell().setPadding(8);
                amounts.addCell("Base salary");
                amounts.addCell(MoneyRules.round(summary.baseSalary()).toPlainString());
                amounts.addCell("Allowances");
                amounts.addCell(summary.totalAllowances().toPlainString());
                amounts.addCell("Deductions");
                amounts.addCell(summary.totalDeductions().toPlainString());
                Font bold = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
                PdfPCell netLabel = new PdfPCell(new Phrase("Net salary", bold));
                netLabel.setPadding(8);
                amounts.addCell(netLabel);
                PdfPCell netAmount = new PdfPCell(new Phrase(summary.netSalary().toPlainString(), bold));
                netAmount.setPadding(8);
                amounts.addCell(netAmount);
                document.add(amounts);
            } finally {
                document.close();
            }
        } catch (DocumentException | ExceptionConverter e) {
            throw new IOException("Could not generate the payslip PDF.", e);
        }
    }
}
