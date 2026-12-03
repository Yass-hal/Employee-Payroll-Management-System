package DAO;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import logic.EmployeeValidator;
import model.Employee;

public class EmployeeDao {
    private final DatabaseSession db;

    public EmployeeDao(DatabaseSession db) {
        this.db = db;
    }

    public Employee findById(String id) throws SQLException {
        String sql = "select * from employee where emp_id=?";
        db.ps = db.con.prepareStatement(sql);
        db.ps.setString(1, id);
        db.rs = db.ps.executeQuery();
        if (!db.rs.next()) {
            return null;
        }
        Employee employee = new Employee();
        employee.setId(db.rs.getString("emp_id"));
        employee.setFirstName(db.rs.getString("f_name"));
        employee.setLastName(db.rs.getString("l_name"));
        employee.setGender(db.rs.getString("gender"));
        employee.setDateOfBirth(db.rs.getString("dob"));
        employee.setEmail(db.rs.getString("email"));
        employee.setContact(db.rs.getString("contact"));
        employee.setPresentAddress(db.rs.getString("p_add"));
        employee.setPermanentAddress(db.rs.getString("per_add"));
        employee.setHouse(db.rs.getString("house"));
        employee.setPostCode(db.rs.getString("pcode"));
        employee.setDepartment(db.rs.getString("dept"));
        employee.setDesignation(db.rs.getString("designation"));
        employee.setDateHired(db.rs.getString("date_hire"));
        employee.setSalary(db.rs.getString("salary"));
        employee.setJobTitle(db.rs.getString("job_t"));
        employee.setStatus(db.rs.getString("status"));
        employee.setImage(db.rs.getBytes("image"));
        return employee;
    }

    public void add(Employee employee) throws SQLException {
        String sql = "insert into employee"
                + "(emp_id, f_name, l_name, gender, dob, email, contact,"
                + "p_add, per_add, house, pcode, dept, designation, date_hire,"
                + "salary, job_t, status,image) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement statement = db.con.prepareStatement(sql)) {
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
        try (PreparedStatement statement = db.con.prepareStatement(sql)) {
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
        try (PreparedStatement statement = db.con.prepareStatement(sql)) {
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
