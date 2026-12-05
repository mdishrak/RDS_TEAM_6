-- =====================================================================
-- NSU RDS 2026 - 06_courses.sql
-- Module 06 (Course Catalog & Prerequisites) - table owner: module 06.
-- Tables: courses, course_requisites (INTEGRATION.md §4).
-- Other modules MUST NOT write these tables; they resolve module 06's
-- shared contract (common.services.CourseCatalogService) instead.
-- Idempotent (IF NOT EXISTS) so setup-db.py --reset can be re-run safely.
--
-- Conventions (INTEGRATION.md §4): departments (00_core) is referenced
-- read-only via FK (00 loads before 06 in numeric order); credits
-- NUMERIC(3,1) per the shared scales; the min-grade column uses the
-- common.Grades letter scale (default 'C'); TIMESTAMPTZ timestamps;
-- synthetic data only.
-- =====================================================================

-- Course catalog (one row per ###-coded course, e.g. CSE215).
CREATE TABLE IF NOT EXISTS courses (
    course_code     VARCHAR(8)   PRIMARY KEY,
    title           VARCHAR(140) NOT NULL,
    credits         NUMERIC(3,1) NOT NULL
                    CHECK (credits BETWEEN 0.5 AND 12.0),
    department_code VARCHAR(8)   NOT NULL REFERENCES departments (department_code),
    status          VARCHAR(10)  NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_courses_status     ON courses (status);
CREATE INDEX IF NOT EXISTS idx_courses_department ON courses (department_code);

-- Requisites: what a course requires before/at registration.
-- A pair (course, requisite) is unique and never self-referencing; the
-- service additionally keeps the requisite graph acyclic.
CREATE TABLE IF NOT EXISTS course_requisites (
    requisite_id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_code     VARCHAR(8)  NOT NULL REFERENCES courses (course_code) ON DELETE CASCADE,
    requisite_code  VARCHAR(8)  NOT NULL REFERENCES courses (course_code) ON DELETE CASCADE,
    requisite_type  VARCHAR(12) NOT NULL
                    CHECK (requisite_type IN ('PREREQUISITE', 'COREQUISITE')),
    min_grade       VARCHAR(2)  NOT NULL DEFAULT 'C',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CHECK (course_code <> requisite_code),
    UNIQUE (course_code, requisite_code)
);

CREATE INDEX IF NOT EXISTS idx_course_requisites_course    ON course_requisites (course_code);
CREATE INDEX IF NOT EXISTS idx_course_requisites_requisite ON course_requisites (requisite_code);
