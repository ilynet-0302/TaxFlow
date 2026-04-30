# Assignment: Tax & Obligation Tracking System

## 1. Project Title

**TaxFlow BG — Tax Calculator and Payment Reminder System**

## 2. Project Overview

The goal of this project is to build a web application that helps individuals, freelancers, and self-employed users calculate estimated tax obligations, track payment deadlines, manage paid and unpaid obligations, and receive reminders before important due dates.

The system should not be just a simple tax calculator. It should behave like a personal financial obligation planner that combines tax estimation, deadline tracking, payment history, and automated reminders.

This project is designed to demonstrate practical backend development, database design, authentication, scheduled jobs, API design, and a real-world business use case.

## 3. Problem Statement

Many people struggle not only with calculating how much tax they may owe, but also with remembering when different obligations must be declared or paid. Missing a deadline may lead to penalties, stress, and poor financial planning.

The application should solve the following problems:

- Help users estimate upcoming tax and social/security obligations.
- Track different types of obligations in one dashboard.
- Notify users before payment or declaration deadlines.
- Allow users to mark obligations as paid.
- Keep a history of past payments and generated reports.
- Allow administrators to manage configurable tax rules and deadlines.

## 4. Target Users

The system should support at least the following user types:

- Individual users
- Freelancers
- Self-employed users
- Property owners
- Vehicle owners
- Administrators

## 5. Main Features

### 5.1 User Authentication and Authorization

The application should include secure user authentication.

Required functionality:

- User registration
- User login
- JWT-based authentication
- Role-based access control
- User roles:
  - `USER`
  - `ADMIN`

Users should only access their own obligations, payments, and reminders. Administrators should be able to manage tax rules and system-level configuration.

---

### 5.2 User Profile

Each user should be able to create and update a profile containing information relevant to obligation calculation.

Example profile fields:

- Full name
- Email
- User type
- Monthly income estimate
- Yearly income estimate
- Has property
- Has vehicle
- Self-employed status
- Preferred reminder method

The profile should be used to generate personalized obligations and dashboard information.

---

### 5.3 Tax and Obligation Calculator

The system should provide a calculator for estimating taxes and other obligations.

Required functionality:

- Enter income amount
- Choose user type
- Choose obligation type
- Calculate estimated taxable amount
- Calculate estimated tax amount
- Calculate estimated social/security contributions if applicable
- Show a calculation breakdown

The calculator must be based on configurable rules rather than hardcoded values in the business logic.

Example calculation output:

```text
Gross income: 3000.00
Recognized expenses: 750.00
Taxable income: 2250.00
Estimated tax: 225.00
Estimated total obligation: 225.00
```

---

### 5.4 Obligation Management

Users should be able to view, create, edit, and track their obligations.

Each obligation should include:

- Obligation type
- Amount
- Due date
- Status
- Description
- Related tax rule
- Payment date
- Notes

Possible statuses:

- `UPCOMING`
- `DUE_SOON`
- `PAID`
- `OVERDUE`
- `CANCELLED`

The system should automatically mark obligations as overdue when the due date has passed and the obligation is not paid.

---

### 5.5 Calendar and Deadline Tracking

The application should provide a calendar view of all upcoming obligations.

Required functionality:

- Monthly calendar view
- List of upcoming deadlines
- Filter by obligation type
- Filter by status
- Highlight overdue obligations
- Highlight obligations due soon

The calendar should help users quickly understand what must be paid or declared in the current month.

---

### 5.6 Reminder System

The system should send reminders before important deadlines.

Required reminder intervals:

- 30 days before the deadline
- 7 days before the deadline
- 1 day before the deadline
- On the due date
- After the due date if unpaid

Reminder rules:

- Do not send reminders for paid obligations.
- Do not send duplicate reminders for the same interval.
- Mark reminders as sent.
- Allow the user to enable or disable reminders.

Reminder methods may include:

- Email reminder
- In-app notification

Optional advanced feature:

- SMS reminder integration
- Push notification integration

---

### 5.7 Payment Tracking

Users should be able to mark obligations as paid.

Required functionality:

- Mark obligation as paid
- Store payment date
- Store paid amount
- Add payment note
- Attach proof of payment, if implemented
- View payment history

The payment history should allow users to review what they have already paid during a selected period.

---

### 5.8 Admin Panel for Tax Rules

The system should include an admin panel where administrators can manage tax and obligation rules.

Tax rules should not be hardcoded directly in Java service classes. They should be stored in the database and loaded dynamically.

Example tax rule fields:

- Rule name
- Obligation type
- User type
- Percentage rate
- Fixed amount
- Due day
- Due month
- Recurrence type
- Active from date
- Active to date
- Source URL
- Description
- Enabled/disabled status

Example recurrence types:

- `MONTHLY`
- `QUARTERLY`
- `YEARLY`
- `CUSTOM`

This feature is important because tax deadlines and rules may change over time.

---

### 5.9 Dashboard

The dashboard should summarize the user’s current financial obligations.

Required dashboard widgets:

- Total unpaid amount
- Total paid amount for the current year
- Next upcoming deadline
- Number of overdue obligations
- Number of obligations due this month
- Latest reminders

The dashboard should be simple, clear, and useful.

---

### 5.10 Reports and Export

The system should support basic reports.

Required reports:

- Monthly obligation summary
- Yearly payment summary
- Paid vs unpaid obligations
- Overdue obligations report

Export formats:

- PDF
- CSV or Excel

A generated report should include:

- User information
- Reporting period
- Obligation list
- Payment status
- Total paid amount
- Total unpaid amount

## 6. Suggested Technology Stack

### Backend

- Java 17+
- Spring Boot
- Spring Security
- JWT authentication
- Spring Data JPA
- PostgreSQL
- Flyway or Liquibase
- Spring Scheduler or Quartz
- Swagger/OpenAPI

### Frontend

Recommended options:

- React
- Angular
- Vue

The frontend should include:

- Login and registration pages
- Dashboard
- Calendar view
- Obligation list
- Calculator page
- Payment history page
- Admin tax rules page

### Database

Recommended database:

- PostgreSQL

### Optional Integrations

- Email provider for reminders
- PDF generation library
- Docker
- CI/CD pipeline

## 7. Suggested Database Entities

### User

```text
id
full_name
email
password_hash
role
created_at
updated_at
```

### UserProfile

```text
id
user_id
user_type
monthly_income_estimate
yearly_income_estimate
has_property
has_vehicle
self_employed
reminders_enabled
preferred_reminder_method
created_at
updated_at
```

### TaxRule

```text
id
name
obligation_type
user_type
rate
fixed_amount
due_day
due_month
recurrence_type
active_from
active_to
source_url
description
enabled
created_at
updated_at
```

### Obligation

```text
id
user_id
tax_rule_id
obligation_type
amount
due_date
status
description
created_at
updated_at
```

### Payment

```text
id
obligation_id
paid_amount
payment_date
note
proof_file_path
created_at
```

### Reminder

```text
id
obligation_id
reminder_type
scheduled_for
sent_at
status
created_at
```

### Notification

```text
id
user_id
title
message
read_status
created_at
```

## 8. Suggested REST API Endpoints

### Authentication

```http
POST /api/auth/register
POST /api/auth/login
POST /api/auth/refresh-token
```

### User Profile

```http
GET /api/profile
PUT /api/profile
```

### Calculator

```http
POST /api/calculator/estimate
```

### Obligations

```http
GET /api/obligations
GET /api/obligations/{id}
POST /api/obligations
PUT /api/obligations/{id}
DELETE /api/obligations/{id}
PATCH /api/obligations/{id}/mark-paid
```

### Payments

```http
GET /api/payments
GET /api/payments/{id}
POST /api/payments
```

### Reminders

```http
GET /api/reminders
PATCH /api/reminders/{id}/mark-read
```

### Reports

```http
GET /api/reports/monthly
GET /api/reports/yearly
GET /api/reports/export/pdf
GET /api/reports/export/csv
```

### Admin Tax Rules

```http
GET /api/admin/tax-rules
GET /api/admin/tax-rules/{id}
POST /api/admin/tax-rules
PUT /api/admin/tax-rules/{id}
DELETE /api/admin/tax-rules/{id}
PATCH /api/admin/tax-rules/{id}/enable
PATCH /api/admin/tax-rules/{id}/disable
```

## 9. Business Rules

The application should follow these business rules:

1. A user can only view and modify their own obligations.
2. An administrator can manage tax rules but should not directly modify user payments.
3. Paid obligations should not trigger future reminders.
4. Overdue obligations should be detected automatically.
5. Tax rules must support active date ranges.
6. Disabled tax rules should not be used in new calculations.
7. Calculation results should show a clear breakdown.
8. Every generated obligation should have a due date.
9. Reminder records should prevent duplicate notifications.
10. All sensitive endpoints must require authentication.

## 10. Non-Functional Requirements

### Security

- Passwords must be hashed.
- JWT tokens must be validated on protected endpoints.
- Users must not access other users’ financial data.
- Admin endpoints must be protected by role-based authorization.

### Maintainability

- Business logic should be separated into service classes.
- Controllers should not contain complex business logic.
- Tax rules should be configurable.
- Database migrations should be versioned.

### Reliability

- Scheduled jobs should be safe to run multiple times.
- Reminder sending should not create duplicates.
- Failed reminders should be logged and retryable.

### Usability

- The dashboard should be easy to understand.
- Overdue obligations should be clearly visible.
- Users should be able to find the next deadline quickly.

### Performance

- Dashboard data should load quickly.
- Obligations should support pagination and filtering.
- Reports should support date range filters.

## 11. Testing Requirements

The project should include tests for the most important functionality.

Required tests:

- Authentication tests
- Calculator service tests
- Tax rule validation tests
- Obligation status update tests
- Reminder scheduling tests
- Payment marking tests
- Access control tests

Recommended testing tools:

- JUnit 5
- Mockito
- Testcontainers
- Spring Boot Test

## 12. Example User Stories

### User Story 1

As a freelancer, I want to enter my monthly income so that I can estimate my upcoming tax obligation.

### User Story 2

As a user, I want to see all upcoming payment deadlines so that I do not miss important dates.

### User Story 3

As a user, I want to receive reminders before a deadline so that I can pay on time.

### User Story 4

As a user, I want to mark an obligation as paid so that it no longer appears as unpaid.

### User Story 5

As an administrator, I want to manage tax rules so that the system can adapt when rules change.

### User Story 6

As a user, I want to export a yearly payment report so that I can keep personal financial records.

## 13. Minimum Viable Product

The minimum viable product should include:

- User registration and login
- User profile
- Tax calculator
- Obligation list
- Obligation statuses
- Calendar or deadline list
- Reminder generation
- Mark as paid functionality
- Admin tax rule management
- Basic dashboard
- Swagger documentation

## 14. Advanced Features

The following features are optional but recommended if the base system is complete:

- PDF report generation
- Email reminders
- File attachment for payment proof
- CSV/Excel export
- In-app notification center
- Multi-currency support
- AI assistant for explaining obligations
- OCR for reading payment documents
- Mobile-friendly responsive UI
- Dockerized deployment
- CI/CD pipeline

## 15. Legal and Accuracy Disclaimer

The application should clearly state that all calculations are estimates and should not be treated as official tax, legal, or accounting advice.

The system should display a disclaimer such as:

```text
This application provides estimated tax calculations and deadline tracking for informational purposes only. It does not replace professional accounting, tax, or legal advice. Users are responsible for verifying their obligations with official institutions or qualified professionals.
```

## 16. Expected Deliverables

The final project should include:

- Backend source code
- Frontend source code
- PostgreSQL database schema
- Database migration scripts
- API documentation with Swagger/OpenAPI
- README file with setup instructions
- Screenshots of the application
- Demo users
- Example tax rules
- Example obligations and payments
- Test cases
- Deployment instructions

## 17. Suggested Repository Structure

```text
taxflow-bg/
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── README.md
├── frontend/
│   ├── src/
│   ├── package.json
│   └── README.md
├── docs/
│   ├── assignment.md
│   ├── database-schema.md
│   ├── api-spec.md
│   └── screenshots/
├── docker-compose.yml
└── README.md
```

## 18. Evaluation Criteria

The project can be evaluated based on the following criteria:

| Criterion | Weight |
|---|---:|
| Backend architecture | 20% |
| Database design | 15% |
| Authentication and authorization | 15% |
| Business logic correctness | 20% |
| Reminder system | 10% |
| Frontend usability | 10% |
| Testing and documentation | 10% |

## 19. Success Criteria

The project is considered successful if:

- A user can register and log in.
- A user can calculate an estimated obligation.
- A user can see upcoming obligations.
- A user can mark obligations as paid.
- The system can generate reminders.
- Overdue obligations are detected automatically.
- An administrator can manage tax rules.
- The API is documented and testable.
- The project can be run locally by following the README.

## 20. Final Notes

This project should be treated as a real product, not as a basic school exercise. The strongest part of the project is the combination of calculation logic, configurable tax rules, deadlines, reminders, and payment tracking.

A simple tax calculator would be too weak for a portfolio. A full tax and obligation tracking system is much stronger because it demonstrates real business logic, scheduled processing, security, database relationships, and user-centered design.
