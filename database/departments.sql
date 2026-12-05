CREATE TABLE IF NOT EXISTS departments (
    department_code VARCHAR(8) PRIMARY KEY
);

INSERT INTO departments (department_code)
VALUES
    ('ECE'),
    ('MAT'),
    ('ENH'),
    ('MGT'),
    ('ECO')
ON CONFLICT (department_code) DO NOTHING;
