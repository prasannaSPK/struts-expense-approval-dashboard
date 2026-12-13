-- Expense Approval Dashboard schema (PostgreSQL)

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,           -- BCrypt hash, never plain text
    full_name     VARCHAR(120) NOT NULL,
    email         VARCHAR(160) NOT NULL UNIQUE,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('EMPLOYEE', 'MANAGER')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE expenses (
    id             BIGSERIAL PRIMARY KEY,
    employee_id    BIGINT        NOT NULL REFERENCES users (id),
    title          VARCHAR(120)  NOT NULL,
    category       VARCHAR(30)   NOT NULL CHECK (category IN
                       ('TRAVEL','LODGING','MEALS','OFFICE_SUPPLIES','SOFTWARE','TRAINING','OTHER')),
    amount         NUMERIC(10,2) NOT NULL CHECK (amount > 0 AND amount <= 10000),
    expense_date   DATE          NOT NULL,
    description    VARCHAR(1000),
    status         VARCHAR(20)   NOT NULL DEFAULT 'PENDING'
                       CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    submitted_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
    -- review audit trail
    reviewed_by    BIGINT        REFERENCES users (id),
    reviewed_at    TIMESTAMPTZ,
    review_comment VARCHAR(500),

    -- Defence in depth: the DB itself refuses inconsistent review states.
    CONSTRAINT chk_review_consistency CHECK (
        (status = 'PENDING'  AND reviewed_by IS NULL AND reviewed_at IS NULL)
     OR (status <> 'PENDING' AND reviewed_by IS NOT NULL AND reviewed_at IS NOT NULL)
    ),
    CONSTRAINT chk_reject_has_comment CHECK (
        status <> 'REJECTED' OR (review_comment IS NOT NULL AND length(trim(review_comment)) > 0)
    )
);

CREATE INDEX idx_expenses_employee_status ON expenses (employee_id, status);
CREATE INDEX idx_expenses_status_submitted ON expenses (status, submitted_at DESC);
