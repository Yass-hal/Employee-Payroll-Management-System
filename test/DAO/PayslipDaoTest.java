package DAO;

import exceptions.PersistenceException;
import exceptions.ValidationException;
import java.sql.SQLException;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

public class PayslipDaoTest {
    @Test
    public void rejectsInvalidIdsBeforeOpeningAConnection() {
        PayslipDao dao = new PayslipDao(() -> {
            throw new AssertionError("The database should not be queried.");
        });

        assertThrows(ValidationException.class, () -> dao.getSummary(null));
        assertThrows(ValidationException.class, () -> dao.getSummary("12x"));
        assertThrows(ValidationException.class, () -> dao.getSummary("4294967296"));
    }

    @Test
    public void reportsDatabaseFailureWithItsCause() {
        SQLException failure = new SQLException("Database unavailable.");
        PayslipDao dao = new PayslipDao(() -> {
            throw failure;
        });

        PersistenceException error = assertThrows(PersistenceException.class, () -> dao.getSummary("12"));
        assertSame(failure, error.getCause());
    }
}
