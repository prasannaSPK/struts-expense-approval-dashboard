-- SYNTHETIC DEMO DATA ONLY. Demo passwords (documented in README):
--   alice / Alice@2026 (EMPLOYEE), bob / Bob@2026 (EMPLOYEE), maria / Maria@2026 (MANAGER)
-- Hashes are BCrypt ($2a$, cost 10). Change or remove these users before any real deployment.

INSERT INTO users (username, password_hash, full_name, email, role) VALUES
 ('alice', '$2a$10$pbn9bqLVUA5eDW1TkiSKv.ijhkHv39Xw6U.5BlsttOzTjXwNiCbp2', 'Alice Johnson', 'alice@example.com', 'EMPLOYEE'),
 ('bob',   '$2a$10$jjYFf0jlH7WFGPLUKKmwOev2O5mV1eRh.Qb0fQpH7gNjnU/gMPGyi', 'Bob Martinez',  'bob@example.com',   'EMPLOYEE'),
 ('maria', '$2a$10$8hL3iRdE95o.gXWKXxMvuOIiesf/kFylhYe1o.r321kzaUzqXqUhq', 'Maria Chen',    'maria@example.com', 'MANAGER');

-- Dates are relative to the migration run so the demo always looks recent.
INSERT INTO expenses (employee_id, title, category, amount, expense_date, description, status, submitted_at, reviewed_by, reviewed_at, review_comment)
SELECT u.id, v.title, v.category, v.amount, CURRENT_DATE - v.days_ago, v.description, v.status,
       now() - make_interval(days => v.days_ago - 1),
       CASE WHEN v.status = 'PENDING' THEN NULL ELSE m.id END,
       CASE WHEN v.status = 'PENDING' THEN NULL ELSE now() - make_interval(days => GREATEST(v.days_ago - 3, 0)) END,
       v.review_comment
FROM (VALUES
  ('alice', 'Flight to client workshop (Chicago)', 'TRAVEL',          642.18, 40, 'Round trip economy, booked 3 weeks ahead.', 'APPROVED', 'Within travel policy.'),
  ('alice', 'Hotel - 2 nights Chicago',            'LODGING',         389.00, 39, 'Corporate rate hotel near client office.',  'APPROVED', NULL),
  ('alice', 'Team lunch after go-live',            'MEALS',           186.40, 25, 'Lunch for 6 people after release.',          'APPROVED', 'Congrats on the release!'),
  ('alice', 'AWS certification exam',              'TRAINING',        300.00, 18, 'Solutions Architect Associate exam fee.',    'PENDING',  NULL),
  ('alice', 'Mechanical keyboard',                 'OFFICE_SUPPLIES', 219.99, 12, 'Ergonomic keyboard for home office.',        'REJECTED', 'Please order through IT procurement instead.'),
  ('alice', 'Uber to airport',                     'TRAVEL',           58.75,  5, 'Early-morning ride to O''Hare.',             'PENDING',  NULL),
  ('bob',   'IntelliJ IDEA Ultimate license',      'SOFTWARE',        599.00, 33, 'Annual individual license.',                 'APPROVED', NULL),
  ('bob',   'Client dinner - Q3 review',           'MEALS',           240.00, 21, 'Dinner with 3 client stakeholders.',         'REJECTED', 'Missing itemized receipt; resubmit with receipt.'),
  ('bob',   'Spring Boot conference ticket',       'TRAINING',       1250.00, 14, 'Two-day conference, early bird pricing.',    'PENDING',  NULL),
  ('bob',   'Train to Boston office',              'TRAVEL',          156.30,  9, 'Amtrak Northeast Regional, round trip.',     'PENDING',  NULL),
  ('bob',   'USB-C docking station',               'OFFICE_SUPPLIES', 129.95,  3, 'Replacement for broken dock.',               'PENDING',  NULL)
) AS v(username, title, category, amount, days_ago, description, status, review_comment)
JOIN users u ON u.username = v.username
CROSS JOIN (SELECT id FROM users WHERE username = 'maria') m;
