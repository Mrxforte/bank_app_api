INSERT INTO users (email, password, full_name, role, active, created_at)
VALUES
('admin@bank.local', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHiW4G/6A0xY4Jv1nVbWcv16O3Qai9Ii', 'Admin User', 'ROLE_ADMIN', true, CURRENT_TIMESTAMP),
('user@bank.local', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHiW4G/6A0xY4Jv1nVbWcv16O3Qai9Ii', 'Regular User', 'ROLE_USER', true, CURRENT_TIMESTAMP);
