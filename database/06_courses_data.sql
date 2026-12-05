-- =====================================================================
-- NSU RDS 2026 - 06_courses_data.sql
-- Canonical demo data for module 06 (Course Catalog & Prerequisites).
-- All data is FICTIONAL (course safety guidelines).
--
-- Seeds exactly the canonical dataset from
-- documentation/BUILD-ALL-20-MODULES.md (Courses section):
--   * 23 courses total: the 21 listed codes plus CSE216 (it appears in
--     the requisite map as a co-requisite target, so the catalog must
--     contain it) plus CSE499 (INACTIVE demo row).
--   * 14 requisite rows (X <- Y means "X requires Y"), min grade 'C'
--     (the column default):
--       CSE115 <- CSE110 (PREREQUISITE)      CSE215 <- CSE115 (PREREQUISITE)
--       CSE216 <- CSE115 (COREQUISITE)       CSE111 <- CSE110 (COREQUISITE)
--       CSE318 <- CSE225 + CSE215 (PREREQ)   CSE321 <- CSE215 (PREREQUISITE)
--       CSE331 <- CSE215 (PREREQUISITE)      EEE262 <- EEE161 (PREREQUISITE)
--       MAT120 <- MAT110 (PREREQUISITE)      STA201 <- MAT110 (PREREQUISITE)
--       ENG205 <- ENG105 (PREREQUISITE)      MGT210 <- MGT110 (PREREQUISITE)
--       ECO201 <- ECO101 (PREREQUISITE)
--   * department mapping: CSE/EEE -> ECE, MAT/STA -> MAT, ENG -> ENH,
--     MGT -> MGT, ECO -> ECO (all exist in 00_core).
--
-- Idempotent: ON CONFLICT ... DO NOTHING so re-running is safe.
-- =====================================================================

-- Course catalog (22 ACTIVE + 1 INACTIVE demo row)
INSERT INTO courses (course_code, title, credits, department_code, status) VALUES
    ('CSE110', 'Introduction to Programming',                 3.0, 'ECE', 'ACTIVE'),
    ('CSE111', 'Programming Laboratory I',                    1.0, 'ECE', 'ACTIVE'),
    ('CSE115', 'Object-Oriented Programming',                 3.0, 'ECE', 'ACTIVE'),
    ('CSE116', 'Object-Oriented Programming Laboratory',      1.0, 'ECE', 'ACTIVE'),
    ('CSE215', 'Data Structures and Algorithms',              3.0, 'ECE', 'ACTIVE'),
    ('CSE216', 'Data Structures Laboratory',                  1.0, 'ECE', 'ACTIVE'),
    ('CSE225', 'Discrete Mathematics and Computation',        3.0, 'ECE', 'ACTIVE'),
    ('CSE318', 'Design and Analysis of Algorithms',           3.0, 'ECE', 'ACTIVE'),
    ('CSE321', 'Database Systems',                            3.0, 'ECE', 'ACTIVE'),
    ('CSE331', 'Computer Networks',                           3.0, 'ECE', 'ACTIVE'),
    ('CSE499', 'Senior Project',                              3.0, 'ECE', 'INACTIVE'),
    ('EEE161', 'Electrical Circuits I',                       3.0, 'ECE', 'ACTIVE'),
    ('EEE262', 'Electronic Devices and Circuits',             3.0, 'ECE', 'ACTIVE'),
    ('MAT110', 'Calculus I',                                  3.0, 'MAT', 'ACTIVE'),
    ('MAT120', 'Calculus II',                                 3.0, 'MAT', 'ACTIVE'),
    ('MAT215', 'Linear Algebra',                              3.0, 'MAT', 'ACTIVE'),
    ('STA201', 'Introduction to Statistics',                  3.0, 'MAT', 'ACTIVE'),
    ('ENG105', 'English Composition I',                       3.0, 'ENH', 'ACTIVE'),
    ('ENG205', 'Advanced Composition and Literature',         3.0, 'ENH', 'ACTIVE'),
    ('MGT110', 'Principles of Management',                    3.0, 'MGT', 'ACTIVE'),
    ('MGT210', 'Organizational Behavior',                     3.0, 'MGT', 'ACTIVE'),
    ('ECO101', 'Principles of Microeconomics',                3.0, 'ECO', 'ACTIVE'),
    ('ECO201', 'Principles of Macroeconomics',                3.0, 'ECO', 'ACTIVE')
ON CONFLICT (course_code) DO NOTHING;

-- Requisite map (min grade defaults to 'C' via the column default)
INSERT INTO course_requisites (course_code, requisite_code, requisite_type) VALUES
    ('CSE115', 'CSE110', 'PREREQUISITE'),
    ('CSE215', 'CSE115', 'PREREQUISITE'),
    ('CSE216', 'CSE115', 'COREQUISITE'),
    ('CSE111', 'CSE110', 'COREQUISITE'),
    ('CSE318', 'CSE225', 'PREREQUISITE'),
    ('CSE318', 'CSE215', 'PREREQUISITE'),
    ('CSE321', 'CSE215', 'PREREQUISITE'),
    ('CSE331', 'CSE215', 'PREREQUISITE'),
    ('EEE262', 'EEE161', 'PREREQUISITE'),
    ('MAT120', 'MAT110', 'PREREQUISITE'),
    ('STA201', 'MAT110', 'PREREQUISITE'),
    ('ENG205', 'ENG105', 'PREREQUISITE'),
    ('MGT210', 'MGT110', 'PREREQUISITE'),
    ('ECO201', 'ECO101', 'PREREQUISITE')
ON CONFLICT (course_code, requisite_code) DO NOTHING;
