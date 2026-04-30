CREATE TABLE app_user (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE user_profile (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES app_user(id) ON DELETE CASCADE,
    user_type VARCHAR(30),
    monthly_income_estimate NUMERIC(12,2),
    yearly_income_estimate NUMERIC(12,2),
    has_property BOOLEAN DEFAULT FALSE,
    has_vehicle BOOLEAN DEFAULT FALSE,
    self_employed BOOLEAN DEFAULT FALSE,
    reminders_enabled BOOLEAN DEFAULT TRUE,
    preferred_reminder_method VARCHAR(30) DEFAULT 'EMAIL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tax_rule (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    obligation_type VARCHAR(30) NOT NULL,
    user_type VARCHAR(30),
    rate NUMERIC(8,4),
    fixed_amount NUMERIC(12,2),
    due_day INTEGER,
    due_month INTEGER,
    recurrence_type VARCHAR(20),
    active_from DATE,
    active_to DATE,
    source_url VARCHAR(500),
    description TEXT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE obligation (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    tax_rule_id BIGINT REFERENCES tax_rule(id) ON DELETE SET NULL,
    obligation_type VARCHAR(30) NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    due_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UPCOMING',
    description TEXT,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE payment (
    id BIGSERIAL PRIMARY KEY,
    obligation_id BIGINT NOT NULL REFERENCES obligation(id) ON DELETE CASCADE,
    paid_amount NUMERIC(12,2) NOT NULL,
    payment_date DATE NOT NULL,
    note TEXT,
    proof_file_path VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reminder (
    id BIGSERIAL PRIMARY KEY,
    obligation_id BIGINT NOT NULL REFERENCES obligation(id) ON DELETE CASCADE,
    reminder_type VARCHAR(20) NOT NULL,
    scheduled_for DATE NOT NULL,
    sent_at TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE notification (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    read_status BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for performance
CREATE INDEX idx_obligation_user_id ON obligation(user_id);
CREATE INDEX idx_obligation_status ON obligation(status);
CREATE INDEX idx_obligation_due_date ON obligation(due_date);
CREATE INDEX idx_payment_obligation_id ON payment(obligation_id);
CREATE INDEX idx_reminder_obligation_id ON reminder(obligation_id);
CREATE INDEX idx_reminder_status ON reminder(status);
CREATE INDEX idx_notification_user_id ON notification(user_id);
CREATE INDEX idx_notification_read_status ON notification(read_status);
