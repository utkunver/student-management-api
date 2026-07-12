CREATE TABLE departments (
                             id BIGSERIAL PRIMARY KEY,
                             active BOOLEAN NOT NULL,
                             code VARCHAR(10) NOT NULL UNIQUE,
                             created_at TIMESTAMP NOT NULL,
                             name VARCHAR(255) NOT NULL,
                             updated_at TIMESTAMP NOT NULL
);