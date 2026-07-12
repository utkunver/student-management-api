CREATE INDEX idx_students_active
    ON students(active);

CREATE INDEX idx_students_department_id_active
    ON students(department_id, active);

CREATE INDEX idx_departments_active
    ON departments(active);