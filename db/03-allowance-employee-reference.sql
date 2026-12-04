ALTER TABLE allowance
    ADD CONSTRAINT fk_allowance_employee FOREIGN KEY (emp_id) REFERENCES employee (emp_id) ON DELETE RESTRICT;
