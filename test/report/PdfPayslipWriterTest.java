package report;

import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
import java.math.BigDecimal;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import model.EmployeeInfo;
import model.PayrollSummary;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class PdfPayslipWriterTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void writesTheEmployeeAndPayrollAmountsToOnePage() throws Exception {
        Path target = folder.getRoot().toPath().resolve("payslip.pdf");
        new PdfPayslipWriter().write(summary(), target, false);

        PdfReader pdf = new PdfReader(target.toString());
        try {
            assertEquals(1, pdf.getNumberOfPages());
            String text = PdfTextExtractor.getTextFromPage(pdf, 1);
            assertTrue(text.contains("Employee payslip"));
            assertTrue(text.contains("Sara Ali"));
            assertTrue(text.contains("15000.25"));
            assertTrue(text.contains("125.75"));
            assertTrue(text.contains("10.50"));
            assertTrue(text.contains("15115.50"));
        } finally {
            pdf.close();
        }
    }

    @Test
    public void keepsAnExistingFileUnlessReplacementWasConfirmed() throws Exception {
        Path target = folder.newFile("payslip.pdf").toPath();
        Files.writeString(target, "Existing file");
        PdfPayslipWriter writer = new PdfPayslipWriter();

        assertThrows(FileAlreadyExistsException.class, () -> writer.write(summary(), target, false));
        assertEquals("Existing file", Files.readString(target));

        writer.write(summary(), target, true);
        try (var stream = Files.newInputStream(target)) {
            assertEquals('%', stream.read());
        }
    }

    private PayrollSummary summary() {
        EmployeeInfo employee = new EmployeeInfo("1", "Sara", "Ali", null, "IT",
                "Developer", "2020-06-01", "Engineer", "Active", new BigDecimal("15000.25"));
        return new PayrollSummary(employee, new BigDecimal("125.75"),
                new BigDecimal("10.50"), new BigDecimal("15115.50"));
    }
}
