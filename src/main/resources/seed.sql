-- =====================================================================
-- seed.sql: sample data for development and manual testing
-- Runs only on an EMPTY database (DatabaseInitializer checks that first),
-- so explicit ids are safe and later inserts can refer to them.
-- Insert order follows the foreign keys:
--   ranks, departments, users, vacation_balances, vacation_requests, audit_logs
-- Rule for this file: no semicolons inside comments or text values,
-- because the initializer splits the file on them.
-- =====================================================================


-- ---------------------------------------------------------------------
-- Ranks: permissions are data, not code
-- ---------------------------------------------------------------------
INSERT INTO ranks (id, name, annual_vacation, can_manage_users, can_approve, description) VALUES
    (1, 'EMPLOYEE', 12, 0, 0, 'Regular employee. Creates, views and cancels own requests'),
    (2, 'ADMIN_HR', 12, 1, 1, 'HR administrator. Approves requests of all departments and manages users');


-- ---------------------------------------------------------------------
-- Departments: organisational label only, not used for approvals
-- ---------------------------------------------------------------------
INSERT INTO departments (id, name) VALUES
    (1, 'Human Resources'),
    (2, 'Engineering'),
    (3, 'Sales'),
    (4, 'Marketing');


-- ---------------------------------------------------------------------
-- Users: two Admin/HR users so each can approve the other's requests.
-- password_hash stays NULL until login exists (milestone 9).
-- Juan Rulfo is inactive, to test that inactive users cannot request.
-- ---------------------------------------------------------------------
INSERT INTO users (id, employee_id, full_name, email, password_hash, is_active, hire_date, phone, rank_id, department_id) VALUES
    (1, 'E001', 'Elena Poniatowska',      'elena.poniatowska@example.com',      NULL, 1, '2018-03-01', '+52 55 0000 0001', 2, 1),
    (2, 'E002', 'Octavio Paz',            'octavio.paz@example.com',            NULL, 1, '2019-06-15', '+52 55 0000 0002', 2, 1),
    (3, 'E003', 'Gabriel García Márquez', 'gabriel.garcia.marquez@example.com', NULL, 1, '2020-01-13', '+52 55 0000 0003', 1, 2),
    (4, 'E004', 'Isabel Allende',         'isabel.allende@example.com',         NULL, 1, '2021-09-01', '+52 55 0000 0004', 1, 3),
    (5, 'E005', 'Jorge Luis Borges',      'jorge.luis.borges@example.com',      NULL, 1, '2022-02-14', NULL,               1, 2),
    (6, 'E006', 'Gabriela Mistral',       'gabriela.mistral@example.com',       NULL, 1, '2023-05-02', '+52 55 0000 0006', 1, 4),
    (7, 'E007', 'Juan Rulfo',             'juan.rulfo@example.com',             NULL, 0, '2017-11-20', '+52 55 0000 0007', 1, 3);


-- ---------------------------------------------------------------------
-- Vacation balances for 2026.
-- used_days and pending_days MUST match the requests below:
--   APPROVED adds to used_days, PENDING adds to pending_days,
--   REJECTED and CANCELLED add nothing.
-- ---------------------------------------------------------------------
INSERT INTO vacation_balances (id, user_id, year, total_days, used_days, pending_days, carried_over_days, notes) VALUES
    (1, 1, 2026, 12, 3, 0, 0, NULL),
    (2, 2, 2026, 12, 0, 4, 0, NULL),
    (3, 3, 2026, 12, 5, 0, 0, NULL),
    (4, 4, 2026, 12, 0, 0, 0, NULL),
    (5, 5, 2026, 12, 0, 0, 2, 'Carried over from 2025'),
    (6, 6, 2026, 12, 0, 4, 0, NULL),
    (7, 7, 2026, 12, 0, 0, 0, 'User deactivated');


-- ---------------------------------------------------------------------
-- Vacation requests: one of every status.
-- days_requested = working days (Mon-Fri) between the dates, inclusive.
-- reviewed_by is set only for APPROVED and REJECTED, and never equals employee_id.
-- ---------------------------------------------------------------------
INSERT INTO vacation_requests (id, employee_id, reviewed_by, start_date, end_date, days_requested, status, reason, reviewer_comment, created_at) VALUES
    -- Admin request approved by the OTHER admin (Mon 6 to Wed 8 April)
    (1, 1, 2,    '2026-04-06', '2026-04-08', 3, 'APPROVED',  'Book fair in Guadalajara',   'Approved, enjoy it',                 '2026-03-20T09:00:00'),
    -- Employee request approved (Mon 6 to Fri 10 July)
    (2, 3, 1,    '2026-07-06', '2026-07-10', 5, 'APPROVED',  'Family trip to Aracataca',   'Approved',                           '2026-06-01T09:15:00'),
    -- Employee request rejected (Mon 3 to Fri 7 August)
    (3, 4, 2,    '2026-08-03', '2026-08-07', 5, 'REJECTED',  'Writing retreat',            'Quarter closing week in Sales',      '2026-07-10T11:00:00'),
    -- Employee cancelled own request before review (Mon 14 to Wed 16 September)
    (4, 5, NULL, '2026-09-14', '2026-09-16', 3, 'CANCELLED', 'Visit to the library',       NULL,                                 '2026-08-20T16:45:00'),
    -- Pending employee request (Mon 21 to Thu 24 December)
    (5, 6, NULL, '2026-12-21', '2026-12-24', 4, 'PENDING',   'Christmas with family',      NULL,                                 '2026-12-01T10:30:00'),
    -- Pending ADMIN request: only Elena may approve it, Octavio may not approve his own (Mon 28 to Thu 31 December)
    (6, 2, NULL, '2026-12-28', '2026-12-31', 4, 'PENDING',   'End of year rest',           NULL,                                 '2026-12-02T08:45:00');


-- ---------------------------------------------------------------------
-- Audit log: history of the actions above, oldest first
-- ---------------------------------------------------------------------
INSERT INTO audit_logs (id, action_type, performed_at, description, performed_by) VALUES
    (1, 'APPROVE_REQUEST', '2026-03-21T10:00:00', 'Approved request 1 of employee E001',            2),
    (2, 'APPROVE_REQUEST', '2026-06-02T12:30:00', 'Approved request 2 of employee E003',            1),
    (3, 'REJECT_REQUEST',  '2026-07-11T09:10:00', 'Rejected request 3 of employee E004',            2),
    (4, 'CANCEL_REQUEST',  '2026-08-25T18:00:00', 'Employee E005 cancelled request 4',              5),
    (5, 'DEACTIVATE_USER', '2026-10-01T08:00:00', 'Deactivated user E007',                          1);
