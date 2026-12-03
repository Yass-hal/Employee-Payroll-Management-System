package logic;

import exceptions.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import model.Employee;

public final class EmployeeValidator {
    private static final long MAX_UNSIGNED_INT = 4_294_967_295L;
    private static final BigDecimal MAX_SALARY = new BigDecimal("9999999999.99");

    private EmployeeValidator() {}

    public static void validateForAdd(Employee employee) {
        validateProfile(employee);
        if (!"Male".equals(employee.getGender()) && !"Female".equals(employee.getGender())) {
            throw new ValidationException("Select a gender.");
        }
        String salary = employee.getSalary();
        if (salary == null || !salary.matches("[0-9]+(\\.[0-9]{1,2})?")
                || new BigDecimal(salary).compareTo(MAX_SALARY) > 0) {
            throw new ValidationException("Enter a base salary between 0 and 9999999999.99 with up to two decimal places.");
        }
    }

    public static void validateProfile(Employee employee) {
        validateId(employee.getId());
        checkRequiredText(employee.getFirstName(), "First name", 15);
        checkRequiredText(employee.getLastName(), "Last name", 15);
        checkRequiredText(employee.getEmail(), "Email", 20);
        if (!employee.getEmail().matches("[^\\s@]+@[^\\s@.]+(\\.[^\\s@.]+)+")) {
            throw new ValidationException("Enter a valid email address.");
        }
        checkWholeNumber(employee.getContact(), "Contact number");
        checkWholeNumber(employee.getPostCode(), "Post code");
        checkDate(employee.getDateHired(), "Hire date");
        if (employee.getDateOfBirth() != null) {
            checkDate(employee.getDateOfBirth(), "Date of birth");
        }
        checkLength(employee.getPresentAddress(), "Present address", 30);
        checkLength(employee.getPermanentAddress(), "Permanent address", 45);
        checkLength(employee.getHouse(), "Apartment or house number", 10);
        checkLength(employee.getDepartment(), "Department", 15);
        checkLength(employee.getDesignation(), "Designation", 15);
        checkLength(employee.getJobTitle(), "Job title", 15);
        checkLength(employee.getStatus(), "Status", 15);
    }

    public static void validateId(String id) {
        checkWholeNumber(id, "Employee ID");
    }

    private static void checkRequiredText(String value, String field, int maximumLength) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " is required.");
        }
        checkLength(value, field, maximumLength);
    }

    private static void checkLength(String value, String field, int maximumLength) {
        if (value != null && value.length() > maximumLength) {
            throw new ValidationException(field + " must be " + maximumLength + " characters or fewer.");
        }
    }

    private static void checkWholeNumber(String value, String field) {
        String message = field + " must be a whole number between 0 and " + MAX_UNSIGNED_INT + ".";
        if (value == null || !value.matches("[0-9]+")) {
            throw new ValidationException(message);
        }
        try {
            if (Long.parseLong(value) > MAX_UNSIGNED_INT) {
                throw new ValidationException(message);
            }
        } catch (NumberFormatException e) {
            throw new ValidationException(message);
        }
    }

    private static void checkDate(String value, String field) {
        String message = field + " must be a valid date in YYYY-MM-DD format.";
        if (value == null || !value.matches("[1-9][0-9]{3}-[0-9]{2}-[0-9]{2}")) {
            throw new ValidationException(message);
        }
        try {
            LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new ValidationException(message);
        }
    }
}
