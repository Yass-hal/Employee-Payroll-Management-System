package DAO;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

public class EmployeeDaoTest {
    @Test
    public void closesSearchResourcesWhenTheEmployeeDoesNotExist() throws SQLException {
        SearchDatabase database = new SearchDatabase(null);
        EmployeeDao dao = new EmployeeDao(() -> database.connection);

        assertNull(dao.findById("999"));
        assertEquals(List.of("result", "statement", "connection"), database.closed);
    }

    @Test
    public void closesSearchResourcesAndPreservesTheErrorWhenAQueryFails() {
        SQLException failure = new SQLException("Employee query failed");
        SearchDatabase database = new SearchDatabase(failure);
        EmployeeDao dao = new EmployeeDao(() -> database.connection);

        assertSame(failure, assertThrows(SQLException.class, () -> dao.findById("999")));
        assertEquals(List.of("statement", "connection"), database.closed);
    }

    private static class SearchDatabase {
        private final List<String> closed = new ArrayList<>();
        private final Connection connection;

        SearchDatabase(SQLException queryFailure) {
            ResultSet result = stub(ResultSet.class, (proxy, method, args) -> switch (method.getName()) {
                case "next" -> false;
                case "close" -> close("result");
                default -> throw new AssertionError(method);
            });
            PreparedStatement statement = stub(PreparedStatement.class, (proxy, method, args) -> switch (method.getName()) {
                case "setString" -> null;
                case "executeQuery" -> {
                    if (queryFailure != null) {
                        throw queryFailure;
                    }
                    yield result;
                }
                case "close" -> close("statement");
                default -> throw new AssertionError(method);
            });
            connection = stub(Connection.class, (proxy, method, args) -> switch (method.getName()) {
                case "prepareStatement" -> statement;
                case "close" -> close("connection");
                default -> throw new AssertionError(method);
            });
        }

        private Object close(String resource) {
            closed.add(resource);
            return null;
        }
    }

    private static <T> T stub(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
    }
}
