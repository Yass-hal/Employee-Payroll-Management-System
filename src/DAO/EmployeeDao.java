package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import logic.EmployeeValidator;
import model.Employee;

public class EmployeeDao {
    private final ConnectionProvider connections;

    public EmployeeDao(ConnectionProvider connections) {
        this.connections = connections;
    }

    public Employee findById(String id) throws SQLException {
        String sql = "select * from employee where emp_id=?";
        try (Connection connection = connections.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                Employee employee = new Employee();
                employee.setId(result.getString("emp_id"));
                employee.setFirstName(result.getString("f_name"));
                employee.setLastName(result.getString("l_name"));
                employee.setGender(result.getString("gender"));
                employee.setDateOfBirth(result.getString("dob"));
                employee.setEmail(result.getString("email"));
                employee.setContact(result.getString("contact"));
                employee.setPresentAddress(result.getString("p_add"));
                employee.setPermanentAddress(result.getString("per_add"));
                employee.setHouse(result.getString("house"));
                employee.setPostCode(result.getString("pcode"));
                employee.setDepartment(result.getString("dept"));
                employee.setDesignation(result.getString("designation"));
                employee.setDateHired(result.getString("date_hire"));
                employee.setSalary(result.getString("salary"));
                employee.setJobTitle(result.getString("job_t"));
                employee.setStatus(result.getString("status"));
                employee.setImage(result.getBytes("image"));
                return employee;
            }
        }
    }

    public void add(Employee employee) throws SQLException {
        String sql = "insert into employee"
                + "(emp_id, f_name, l_name, gender, dob, email, contact,"
                + "p_add, per_add, house, pcode, dept, designation, date_hire,"
                + "salary, job_t, status,image) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection connection = connections.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, employee.getId());
            statement.setString(2, employee.getFirstName());
            statement.setString(3, employee.getLastName());
            statement.setString(4, employee.getGender());
            statement.setString(5, employee.getDateOfBirth());
            statement.setString(6, employee.getEmail());
            statement.setString(7, employee.getContact());
            statement.setString(8, employee.getPresentAddress());
            statement.setString(9, employee.getPermanentAddress());
            statement.setString(10, employee.getHouse());
            statement.setString(11, employee.getPostCode());
            statement.setString(12, employee.getDepartment());
            statement.setString(13, employee.getDesignation());
            statement.setString(14, employee.getDateHired());
            statement.setString(15, employee.getSalary());
            statement.setString(16, employee.getJobTitle());
            statement.setString(17, employee.getStatus());
            statement.setBytes(18, employee.getImage());
            statement.executeUpdate();
        }
    }

    public boolean delete(String id) throws SQLException {
        EmployeeValidator.validateId(id);
        String sql = "DELETE FROM employee WHERE emp_id = ? "
                + "AND NOT EXISTS (SELECT 1 FROM allowance WHERE allowance.emp_id = employee.emp_id) "
                + "AND NOT EXISTS (SELECT 1 FROM deduction WHERE deduction.emp_id = employee.emp_id)";
        try (Connection connection = connections.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean update(Employee employee) throws SQLException {
        String id = employee.getId() == null ? null : employee.getId().trim();
        EmployeeValidator.validateId(id);

        String sql = "UPDATE employee SET f_name = ?, l_name = ?, dob = ?, email = ?, contact = ?, "
                + "p_add = ?, per_add = ?, house = ?, pcode = ?, dept = ?, designation = ?, "
                + "date_hire = ?, job_t = ?, status = ?, image = COALESCE(?, image) WHERE emp_id = ?";
        try (Connection connection = connections.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, employee.getFirstName());
            statement.setString(2, employee.getLastName());
            statement.setString(3, employee.getDateOfBirth());
            statement.setString(4, employee.getEmail());
            statement.setString(5, employee.getContact());
            statement.setString(6, employee.getPresentAddress());
            statement.setString(7, employee.getPermanentAddress());
            statement.setString(8, employee.getHouse());
            statement.setString(9, employee.getPostCode());
            statement.setString(10, employee.getDepartment());
            statement.setString(11, employee.getDesignation());
            statement.setString(12, employee.getDateHired());
            statement.setString(13, employee.getJobTitle());
            statement.setString(14, employee.getStatus());
            statement.setBytes(15, employee.getImage());
            statement.setString(16, id);
            return statement.executeUpdate() > 0;
        }
    }
}
