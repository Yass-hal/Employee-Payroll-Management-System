ALTER TABLE deduction
    ADD CONSTRAINT fk_deduction_employee FOREIGN KEY (emp_id) REFERENCES employee (emp_id) ON DELETE RESTRICT;
