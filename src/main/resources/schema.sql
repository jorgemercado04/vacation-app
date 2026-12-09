CREATE TABLE IF NOT EXISTS ranks(
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL UNIQUE,
    annual_vacation INTEGER NOT NULL,
    can_manage_users INTEGER NOT NULL DEFAULT 0 CHECK (can_manage_users IN (0,1)),
    can_approve INTEGER NOT NULL DEFAULT 0 CHECK (can_approve IN (0,1)),
    description TEXT,
    CHECK (annual_vacation >= 0)
) STRICT;

CREATE TABLE IF NOT EXISTS departments(
    id INTEGER PRIMARY KEY,
    name TEXT NOT NULL UNIQUE
) STRICT;

CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY,
    employee_id TEXT NOT NULL UNIQUE,
    full_name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE COLLATE NOCASE,
    password_hash TEXT,
    is_active INTEGER NOT NULL DEFAULT 1 CHECK (is_active IN (0,1)),
    hire_date TEXT NOT NULL,
    phone TEXT,
    rank_id INTEGER NOT NULL,
    department_id INTEGER NOT NULL,
    FOREIGN KEY (rank_id) REFERENCES ranks(id) ON DELETE RESTRICT,
    FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE RESTRICT
)STRICT;

CREATE TABLE IF NOT EXISTS vacation_balances (
    id INTEGER PRIMARY KEY,
    user_id INTEGER NOT NULL,
    year INTEGER NOT NULL,
    total_days INTEGER NOT NULL DEFAULT 0,
    used_days INTEGER NOT NULL DEFAULT 0,
    pending_days INTEGER NOT NULL DEFAULT 0,
    carried_over_days INTEGER NOT NULL DEFAULT 0,
    notes TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    UNIQUE (user_id,year),
    CHECK (total_days >= 0),
    CHECK (used_days >= 0),
    CHECK (pending_days >= 0),
    CHECK (carried_over_days >= 0)
)STRICT;

CREATE TABLE IF NOT EXISTS vacation_requests (
    id INTEGER PRIMARY KEY,
    employee_id INTEGER NOT NULL,
    reviewed_by INTEGER,
    start_date TEXT NOT NULL,
    end_date TEXT NOT NULL,
    days_requested INTEGER NOT NULL,
    status TEXT NOT NULL CHECK (status IN('PENDING','APPROVED','REJECTED','CANCELLED')) DEFAULT 'PENDING',
    reason TEXT,
    reviewer_comment TEXT,
    created_at TEXT NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES users(id) ON DELETE RESTRICT,
    FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE RESTRICT,
    CHECK (days_requested > 0),
    CHECK (end_date >= start_date),
    CHECK (substr(start_date, 1, 4) = substr(end_date, 1, 4)),
    CHECK (reviewed_by IS NULL OR reviewed_by <> employee_id),
    CHECK ((status IN ('APPROVED','REJECTED')) = (reviewed_by IS NOT NULL))

)STRICT;

CREATE TABLE IF NOT EXISTS audit_logs (
    id INTEGER PRIMARY KEY,
    action_type TEXT NOT NULL CHECK(action_type IN ( 'CREATE_USER','DEACTIVATE_USER','ASSIGN_RANK',
                                        'APPROVE_REQUEST','REJECT_REQUEST','CANCEL_REQUEST','SET_BALANCE')),
    performed_at TEXT NOT NULL,
    description TEXT,
    performed_by INTEGER NOT NULL,
    FOREIGN KEY (performed_by) REFERENCES users(id) ON DELETE RESTRICT
)STRICT;

CREATE INDEX IF NOT EXISTS vacation_request_idx ON vacation_requests(employee_id,start_date,end_date);
CREATE INDEX IF NOT EXISTS vacation_request_status ON vacation_requests(status);
CREATE INDEX IF NOT EXISTS user_idx1 ON users(department_id);
CREATE INDEX IF NOT EXISTS user_idx2 ON users(rank_id);
CREATE INDEX IF NOT EXISTS audit_logs_idx ON audit_logs(performed_by); 
