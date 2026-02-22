-- ---------- USERS ----------
CREATE TABLE app_user
(
    id    BIGSERIAL PRIMARY KEY,
    name  TEXT      NOT NULL,
    email TEXT      NOT NULL UNIQUE,
    role TEXT NOT NULL CHECK (role IN ('STUDENT','INSTRUCTOR'))
);

-- ---------- COURSE ----------
CREATE TABLE course
(
    id            BIGSERIAL PRIMARY KEY,
    title         TEXT   NOT NULL,
    description   TEXT,
    level         TEXT,
    instructor_id BIGINT NOT NULL,

    CONSTRAINT fk_course_instructor
        FOREIGN KEY (instructor_id) REFERENCES app_user (id)
);

-- ---------- ENROLLMENT ----------
CREATE TABLE enrollment
(
    id          BIGSERIAL PRIMARY KEY,
    student_id  BIGINT            NOT NULL,
    course_id   BIGINT            NOT NULL,
    enrolled_at TIMESTAMPTZ       NOT NULL DEFAULT NOW(),
    status TEXT NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE','COMPLETED','DROPPED')),

    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id) REFERENCES app_user (id) ON DELETE CASCADE,

    CONSTRAINT fk_enrollment_course
        FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE,

    CONSTRAINT uq_enrollment_student_course UNIQUE (student_id, course_id)
);

-- ---------- LESSON ----------
CREATE TABLE lesson
(
    id        BIGSERIAL PRIMARY KEY,
    course_id BIGINT NOT NULL,
    title     TEXT   NOT NULL,
    position  INT    NOT NULL,
    content   TEXT,

    CONSTRAINT fk_lesson_course
        FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE,

    CONSTRAINT uq_lesson_course_position UNIQUE (course_id, position)
);

-- ---------- ASSIGNMENT ----------
CREATE TABLE assignment
(
    id          BIGSERIAL PRIMARY KEY,
    lesson_id   BIGINT NOT NULL,
    title       TEXT   NOT NULL,
    description TEXT,
    due_date    TIMESTAMPTZ,
    max_points  INT    NOT NULL CHECK (max_points >= 0),

    CONSTRAINT fk_assignment_lesson
        FOREIGN KEY (lesson_id) REFERENCES lesson (id) ON DELETE CASCADE
);

-- ---------- SUBMISSION ----------
CREATE TABLE submission
(
    id             BIGSERIAL PRIMARY KEY,
    assignment_id  BIGINT      NOT NULL,
    student_id     BIGINT      NOT NULL,
    submitted_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    points_awarded INT CHECK (points_awarded >= 0),
    graded_at      TIMESTAMPTZ,

    CONSTRAINT fk_submission_assignment
        FOREIGN KEY (assignment_id) REFERENCES assignment (id) ON DELETE CASCADE,

    CONSTRAINT fk_submission_student
        FOREIGN KEY (student_id) REFERENCES app_user (id) ON DELETE CASCADE,

    CONSTRAINT uq_submission_assignment_student UNIQUE (assignment_id, student_id),

    CONSTRAINT ck_graded_consistency CHECK (
        (graded_at IS NULL AND points_awarded IS NULL)
            OR
        (graded_at IS NOT NULL AND points_awarded IS NOT NULL)
        )
);

-- ---------- INDEXES (wichtig für Performance/Skalierung) ----------
CREATE INDEX idx_enrollment_student ON enrollment (student_id);
CREATE INDEX idx_enrollment_course ON enrollment (course_id);

CREATE INDEX idx_lesson_course ON lesson (course_id);
CREATE INDEX idx_assignment_lesson ON assignment (lesson_id);

CREATE INDEX idx_submission_assignment ON submission (assignment_id);
CREATE INDEX idx_submission_student ON submission (student_id);
