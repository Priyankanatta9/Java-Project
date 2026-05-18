CREATE INDEX IF NOT EXISTS idx_employees_department
    ON employees(department);

CREATE INDEX IF NOT EXISTS idx_employees_email
    ON employees(email);