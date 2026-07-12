CREATE TABLE students (
                          id BIGSERIAL PRIMARY KEY,
                          active BOOLEAN NOT NULL,
                          birth_date DATE,
                          created_at TIMESTAMP NOT NULL,
                          department_id BIGINT,
                          email VARCHAR(255) NOT NULL UNIQUE,
                          enrollment_date DATE,
                          first_name VARCHAR(255) NOT NULL,
                          last_name VARCHAR(255) NOT NULL,
                          phone_number VARCHAR(255),
                          updated_at TIMESTAMP NOT NULL,

                          CONSTRAINT fk_students_department
                              FOREIGN KEY (department_id)
                                  REFERENCES departments(id)
);