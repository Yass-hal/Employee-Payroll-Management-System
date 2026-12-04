package DAO;

import contracts.PayrollSummaryReader;
import exceptions.PersistenceException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import logic.EmployeeValidator;
import logic.MoneyRules;
import model.EmployeeInfo;
import model.PayrollSummary;

public class PayslipDao implements PayrollSummaryReader {
    private final ConnectionProvider connections;

    public PayslipDao(ConnectionProvider connections) {
        this.connections = connections;
    }

    @Override
    public Optional<PayrollSummary> getSummary(String employeeId) {
        String id = employeeId == null ? null : employeeId.trim();
        EmployeeValidator.validateId(id);
        String sql = "SELECT e.emp_id, e.f_name, e.l_name, e.dob, e.dept, e.designation, "
                + "e.date_hire, e.job_t, e.status, e.salary, "
                + "COALESCE(a.total_allowance, 0) AS allowances, COALESCE(d.deduct_amount, 0) AS deductions "
                + "FROM employee e LEFT JOIN allowance a ON e.emp_id = a.emp_id "
                + "LEFT JOIN deduction d ON e.emp_id = d.emp_id WHERE e.emp_id = ?";

        try (Connection connection = connections.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                EmployeeInfo employee = JdbcEmployeeReader.readEmployee(result);
                BigDecimal allowances = MoneyRules.round(result.getBigDecimal("allowances"));
                BigDecimal deductions = MoneyRules.round(result.getBigDecimal("deductions"));
                BigDecimal netSalary = MoneyRules.round(employee.baseSalary().add(allowances).subtract(deductions));
                return Optional.of(new PayrollSummary(employee, allowances, deductions, netSalary));
            }
        } catch (SQLException e) {
            throw new PersistenceException("Could not load the payroll summary.", e);
        }
    }
}
