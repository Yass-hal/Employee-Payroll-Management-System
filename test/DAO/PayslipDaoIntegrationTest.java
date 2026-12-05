package DAO;

import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Optional;
import model.PayrollSummary;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import report.PdfPayslipWriter;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

public class PayslipDaoIntegrationTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private final PayslipDao dao = new PayslipDao(new DatabaseConnectionProvider());

    @Before
    public void requireTestFixtures() {
        assumeTrue("Enable with -Dtest-sys-prop.payroll.test.fixtures=true after loading test/fixtures/payroll.sql",
                Boolean.getBoolean("payroll.test.fixtures"));
    }

    @Test
    public void exportsTheSummaryReadFromMySql() throws Exception {
        PayrollSummary summary = dao.getSummary(" 12 ").orElseThrow();
        assertEquals("Sara", summary.employee().firstName());
        assertEquals(new BigDecimal("16550.25"), summary.baseSalary());
        assertAmounts(summary, "4.65", "0.35", "16554.55");

        Path destination = folder.getRoot().toPath().resolve("payslip.pdf");
        new PdfPayslipWriter().write(summary, destination, false);
        PdfReader pdf = new PdfReader(destination.toString());
        try {
            String text = PdfTextExtractor.getTextFromPage(pdf, 1);
            assertTrue(text.contains("Sara Ali"));
            assertTrue(text.contains("Base salary 16550.25"));
            assertTrue(text.contains("Allowances 4.65"));
            assertTrue(text.contains("Deductions 0.35"));
            assertTrue(text.contains("Net salary 16554.55"));
        } finally {
            pdf.close();
        }
    }

    @Test
    public void treatsMissingAllowanceAndDeductionRowsAsZero() {
        assertAmounts(dao.getSummary("13").orElseThrow(), "0.00", "0.00", "8000.00");
        assertAmounts(dao.getSummary("14").orElseThrow(), "0.25", "0.00", "8000.25");
        assertAmounts(dao.getSummary("15").orElseThrow(), "0.00", "0.50", "7999.50");
    }

    @Test
    public void returnsEmptyForAMissingEmployee() {
        assertEquals(Optional.empty(), dao.getSummary("999999"));
    }

    private void assertAmounts(PayrollSummary summary, String allowance, String deduction, String netSalary) {
        assertEquals(new BigDecimal(allowance), summary.totalAllowances());
        assertEquals(new BigDecimal(deduction), summary.totalDeductions());
        assertEquals(new BigDecimal(netSalary), summary.netSalary());
    }
}
