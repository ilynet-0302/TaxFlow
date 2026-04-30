-- Default Bulgarian Tax Rules for demo
-- These are approximate/simplified for educational purposes

-- Income Tax (10% flat rate in Bulgaria)
INSERT INTO tax_rule (name, obligation_type, user_type, rate, fixed_amount, due_day, due_month, recurrence_type, active_from, description, enabled)
VALUES ('Income Tax - Individual', 'INCOME_TAX', 'INDIVIDUAL', 10.0000, NULL, 30, 4, 'YEARLY', '2024-01-01',
        'Bulgarian flat income tax rate of 10% applied to taxable income after recognized expenses.', true);

INSERT INTO tax_rule (name, obligation_type, user_type, rate, fixed_amount, due_day, due_month, recurrence_type, active_from, description, enabled)
VALUES ('Income Tax - Freelancer', 'INCOME_TAX', 'FREELANCER', 10.0000, NULL, 30, 4, 'YEARLY', '2024-01-01',
        'Freelancer income tax at 10% with 25% recognized expenses deduction.', true);

INSERT INTO tax_rule (name, obligation_type, user_type, rate, fixed_amount, due_day, due_month, recurrence_type, active_from, description, enabled)
VALUES ('Income Tax - Self-Employed', 'INCOME_TAX', 'SELF_EMPLOYED', 10.0000, NULL, 30, 4, 'YEARLY', '2024-01-01',
        'Self-employed income tax at 10% with 25% recognized expenses deduction.', true);

-- Social Security Contributions
INSERT INTO tax_rule (name, obligation_type, user_type, rate, fixed_amount, due_day, due_month, recurrence_type, active_from, description, enabled)
VALUES ('Social Security - DOO (Pension)', 'SOCIAL_SECURITY', NULL, 14.8000, NULL, 25, NULL, 'MONTHLY', '2024-01-01',
        'State Social Security contribution (DOO) for pension fund. Employee portion.', true);

INSERT INTO tax_rule (name, obligation_type, user_type, rate, fixed_amount, due_day, due_month, recurrence_type, active_from, description, enabled)
VALUES ('Social Security - DZPO', 'SOCIAL_SECURITY', NULL, 5.0000, NULL, 25, NULL, 'MONTHLY', '2024-01-01',
        'Supplementary mandatory pension insurance (DZPO). Employee portion.', true);

-- Health Insurance
INSERT INTO tax_rule (name, obligation_type, user_type, rate, fixed_amount, due_day, due_month, recurrence_type, active_from, description, enabled)
VALUES ('Health Insurance - NZOK', 'HEALTH_INSURANCE', NULL, 8.0000, NULL, 25, NULL, 'MONTHLY', '2024-01-01',
        'National Health Insurance Fund (NZOK) contribution. Combined rate.', true);

-- Property Tax
INSERT INTO tax_rule (name, obligation_type, user_type, rate, fixed_amount, due_day, due_month, recurrence_type, active_from, description, enabled)
VALUES ('Property Tax - Annual', 'PROPERTY_TAX', 'PROPERTY_OWNER', 1.5000, NULL, 30, 6, 'YEARLY', '2024-01-01',
        'Annual property tax based on property assessment value. Rate varies by municipality (0.1-4.5 per mille).', true);

-- Vehicle Tax
INSERT INTO tax_rule (name, obligation_type, user_type, rate, fixed_amount, due_day, due_month, recurrence_type, active_from, description, enabled)
VALUES ('Vehicle Tax - Annual', 'VEHICLE_TAX', 'VEHICLE_OWNER', NULL, 150.00, 31, 3, 'YEARLY', '2024-01-01',
        'Annual vehicle tax. Amount varies based on engine power, vehicle age, and municipality.', true);

-- VAT
INSERT INTO tax_rule (name, obligation_type, user_type, rate, fixed_amount, due_day, due_month, recurrence_type, active_from, description, enabled)
VALUES ('VAT - Standard Rate', 'VAT', 'SELF_EMPLOYED', 20.0000, NULL, 14, NULL, 'MONTHLY', '2024-01-01',
        'Standard VAT rate in Bulgaria. Required for businesses with turnover above 100,000 BGN.', true);

-- Quarterly advance tax payment for self-employed
INSERT INTO tax_rule (name, obligation_type, user_type, rate, fixed_amount, due_day, due_month, recurrence_type, active_from, description, enabled)
VALUES ('Quarterly Advance Tax Payment', 'INCOME_TAX', 'SELF_EMPLOYED', 10.0000, NULL, 15, NULL, 'QUARTERLY', '2024-01-01',
        'Self-employed must make quarterly advance tax payments by the 15th of the month following the quarter end.', true);
