INSERT INTO employee
    (emp_id, f_name, l_name, gender, dob, email, contact, p_add, per_add, house,
     pcode, dept, designation, date_hire, salary, job_t, status, image)
VALUES
    (12, 'Sara', 'Ali', 'Female', '1995-01-10', 'sara@example.test', 0, '', '', '',
     0, 'IT', 'Developer', '2020-06-01', 16550.25, 'Engineer', 'Active', ''),
    (13, 'Omar', 'Haddad', 'Male', NULL, 'omar@example.test', 0, '', '', '',
     0, 'HR', 'Assistant', '2020-06-01', 8000.00, 'Staff', 'Active', ''),
    (14, 'Nora', 'Amiri', 'Female', NULL, 'nora@example.test', 0, '', '', '',
     0, 'HR', 'Assistant', '2020-06-01', 8000.00, 'Staff', 'Active', ''),
    (15, 'Adam', 'Nouri', 'Male', NULL, 'adam@example.test', 0, '', '', '',
     0, 'HR', 'Assistant', '2020-06-01', 8000.00, 'Staff', 'Active', '');

INSERT INTO allowance
    (emp_id, f_name, l_name, salary, medical, bonus, other, overtime, rate, total_allowance)
VALUES
    (12, 'Sara', 'Ali', 16550.25, 0.40, 4.10, 0.15, 0, 82.75, 4.65),
    (14, 'Nora', 'Amiri', 8000.00, 0.25, 0.00, 0.00, 0, 40.00, 0.25);

INSERT INTO deduction
    (emp_id, f_name, l_name, salary, deduct_amount, deduct_reason, made_by)
VALUES
    (12, 'Sara', 'Ali', 16550.25, 0.35, 'Test deduction', '17'),
    (15, 'Adam', 'Nouri', 8000.00, 0.50, 'Test deduction', '17');
