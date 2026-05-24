# WestBank Loan System - Technical Documentation

## 1. Project Overview

**Project Name:** WestBank Loan System
**Type:** REST-based Loan Application Processing System
**Technology Stack:** Spring Boot 3.2.0, Java 21, PostgreSQL, JWT Authentication
**Base URL:** `http://localhost:8081/api`

## 2. System Architecture

### 2.1 Project Structure

```
com.westbank.loan/
├── controller/          # REST API Controllers
│   ├── AuthController.java
│   ├── LoanApplicationController.java
│   ├── BrokerController.java
│   ├── ClerkController.java
│   └── ManagerController.java
├── dto/                  # Data Transfer Objects
│   ├── AuthResponse.java
│   ├── LoanApplicationRequest.java
│   ├── LoanApplicationResponse.java
│   ├── LoginRequest.java
│   └── RegisterRequest.java
├── entity/               # JPA Entities
│   ├── User.java
│   ├── LoanApplication.java
│   ├── Contract.java
│   ├── Role.java (enum)
│   ├── LoanStatus.java (enum)
│   └── PropertyType.java (enum)
├── repository/           # JPA Repositories
│   ├── UserRepository.java
│   ├── LoanApplicationRepository.java
│   └── ContractRepository.java
├── service/              # Business Logic
│   ├── UserService.java
│   ├── LoanApplicationService.java
│   ├── ContractService.java
│   └── UserDetailsServiceImpl.java
├── security/             # Security Configuration
│   ├── JwtUtil.java
│   ├── JwtAuthenticationFilter.java
│   └── SecurityConfig.java
└── WestbankLoanApplication.java
```

### 2.2 Dependencies

- **Spring Boot Starter Web** - REST API support
- **Spring Boot Starter Data JPA** - Database ORM
- **Spring Boot Starter Security** - Authentication & Authorization
- **Spring Boot Starter Validation** - Input validation
- **PostgreSQL Driver** - Database connectivity
- **JJWT 0.12.3** - JWT token generation/validation
- **Lombok** - Boilerplate reduction

## 3. Database Configuration

```
Database: PostgreSQL
Host: localhost:5432
Database Name: loan_system
Username: postgres
Password: 2026@15LPA
Port: 8081
JPA: hibernate.ddl-auto=update
```

## 4. Database Entities

### 4.1 User Entity

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | PK, Auto | User identifier |
| email | String | Unique, Not Null | User email address |
| password | String | Not Null | BCrypt encoded password |
| firstName | String | Not Null | First name |
| lastName | String | Not Null | Last name |
| role | Role | Not Null | CUSTOMER, BROKER, CLERK, SUPERVISOR, MANAGER |
| phone | String | Optional | Phone number |

### 4.2 LoanApplication Entity

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | PK, Auto | Loan application identifier |
| loanReason | String | Not Null | Reason for loan |
| propertyType | PropertyType | Not Null | HOUSE, APARTMENT, LAND, COMMERCIAL |
| address | String | Not Null | Property address |
| purchasePrice | BigDecimal | Not Null | Property purchase price |
| loanAmount | BigDecimal | Not Null | Requested loan amount |
| loanTermMonths | Integer | Not Null | Loan term in months |
| customer_id | Long | FK, Not Null | Reference to User (customer) |
| coBorrowerFirstName | String | Optional | Co-borrower first name |
| coBorrowerLastName | String | Optional | Co-borrower last name |
| coBorrowerEmail | String | Optional | Co-borrower email |
| dataAccessConsent | Boolean | Not Null | Data protection consent |
| status | LoanStatus | Not Null | Current loan status |
| approvalDeadline | LocalDate | Optional | Deadline for approval |
| createdAt | LocalDateTime | Auto | Creation timestamp |
| updatedAt | LocalDateTime | Auto | Last update timestamp |

### 4.3 Contract Entity

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| id | Long | PK, Auto | Contract identifier |
| loan_application_id | Long | FK, Not Null | Reference to LoanApplication |
| monthlyPayment | BigDecimal | Not Null | Calculated monthly payment |
| customerSigned | Boolean | Optional | Customer signature status |
| customerSignedAt | LocalDateTime | Optional | Customer signature timestamp |
| managerSigned | Boolean | Optional | Manager signature status |
| managerSignedAt | LocalDateTime | Optional | Manager signature timestamp |
| createdAt | LocalDateTime | Auto | Creation timestamp |
| updatedAt | LocalDateTime | Auto | Last update timestamp |

### 4.4 Enumerations

**Role:**
- `CUSTOMER` - Loan applicant
- `BROKER` - Initial review agent
- `CLERK` - Application processor
- `SUPERVISOR` - Senior application processor
- `MANAGER` - Final approval authority

**LoanStatus:**
- `INITIALIZED` - Newly created application
- `UNDER_CONSIDERATION` - Broker accepted, under review
- `WORTHINESS_ANALYSIS` - High-risk (HOUSE) requiring manager review
- `APPROVED` - Loan approved
- `REJECTED` - Loan rejected
- `ACCEPTED` - Customer signed contract
- `CANCELED` - Customer canceled
- `SETTLED` - Manager countersigned, loan settled
- `COMPLETED` - Loan process completed

**PropertyType:**
- `HOUSE` - Residential house (high-risk)
- `APARTMENT` - Apartment/condo
- `LAND` - Undeveloped land
- `COMMERCIAL` - Commercial property

## 5. API Endpoints

### 5.1 Authentication APIs

**Base Path:** `/api/auth`

#### POST /api/auth/register
Register a new user.

Request Body:
```json
{
    "email": "user@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "role": "CUSTOMER",
    "phone": "+1234567890"
}
```

Roles supported: `CUSTOMER`, `BROKER`, `CLERK`, `SUPERVISOR`, `MANAGER`

Response: User object with id

#### POST /api/auth/login
Login and receive JWT token.

Request Body:
```json
{
    "email": "user@example.com",
    "password": "password123"
}
```

Response:
```json
{
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "userId": 1,
    "email": "user@example.com",
    "role": "CUSTOMER"
}
```

---

### 5.2 Customer APIs

**Base Path:** `/api/loans`
**Required Role:** CUSTOMER

#### POST /api/loans
Create a new loan application.

Request Body:
```json
{
    "loanReason": "Home Purchase",
    "propertyType": "HOUSE",
    "address": "123 Main Street, New York",
    "purchasePrice": 500000,
    "loanAmount": 400000,
    "loanTermMonths": 360,
    "dataAccessConsent": true,
    "coBorrowerFirstName": "Jane",
    "coBorrowerLastName": "Doe",
    "coBorrowerEmail": "jane@example.com"
}
```

#### GET /api/loans
Get all loan applications for the current customer.

#### GET /api/loans/{id}
Get a specific loan application by ID.

#### PATCH /api/loans/{id}/customer-sign?sign=true
Sign or cancel an approved loan contract.

Query Parameters:
- `sign=true` - Sign the contract (changes status to ACCEPTED)
- `sign=false` - Cancel the contract (changes status to CANCELED)

---

### 5.3 Broker APIs

**Base Path:** `/api/broker`
**Required Role:** BROKER

#### GET /api/broker/loans
Get all loans with INITIALIZED status awaiting broker acceptance.

#### PATCH /api/broker/loans/{id}/accept
Accept a loan application, changing status from INITIALIZED to UNDER_CONSIDERATION.

---

### 5.4 Clerk/Supervisor APIs

**Base Path:** `/api/clerk`
**Required Role:** CLERK or SUPERVISOR

#### GET /api/clerk/loans
Get all loans with UNDER_CONSIDERATION status.

#### PATCH /api/clerk/loans/{id}/process
Process a loan application.

Business Logic:
- If `propertyType == HOUSE` → Status changes to WORTHINESS_ANALYSIS (requires manager review)
- Otherwise → Status changes to APPROVED, Contract is created, approvalDeadline set to +7 days

---

### 5.5 Manager APIs

**Base Path:** `/api/manager`
**Required Role:** MANAGER

#### GET /api/manager/loans
Get all loans with WORTHINESS_ANALYSIS status (high-risk loans).

#### GET /api/manager/accepted-loans
Get all loans that have been signed by customers (ACCEPTED status).

#### PATCH /api/manager/loans/{id}/decision?approve=true
Make a decision on a high-risk loan.

Query Parameters:
- `approve=true` → Status changes to APPROVED, Contract is created
- `approve=false` → Status changes to REJECTED

#### PATCH /api/manager/loans/{id}/sign
Countersign a customer-signed contract (changes status to SETTLED).

---

## 6. Loan Workflow State Machine

```
                           ┌─────────────────────────────────────────────────┐
                           │                                                 │
                           ▼                                                 │
┌──────────────┐     ┌──────────────────┐     ┌─────────────────────┐     ┌──────────┐     ┌──────────┐     ┌──────────┐
│ INITIALIZED  │────▶│UNDER_CONSIDERATION│────▶│   WORTHINESS_      │────▶│ APPROVED │────▶│ ACCEPTED │────▶│ SETTLED  │
└──────────────┘     └──────────────────┘     │    ANALYSIS        │     └──────────┘     └──────────┘     └──────────┘
     │                                             └─────────────────────┘            │
     │                                                   │                     │
     │                                                   │                     │
     │                                                   ▼                     │
     │                                          ┌──────────────────┐              │
     └──────────────────────────────────────────│    REJECTED      │◀─────────────┘
                                                  └──────────────────┘

                    ┌──────────┐
                    │ CANCELED  │◀────────────────────────────┘
                    └──────────┘
```

### 6.1 Workflow Transitions

| Current State | Action | Next State | Actor |
|--------------|--------|------------|-------|
| INITIALIZED | accept | UNDER_CONSIDERATION | Broker |
| UNDER_CONSIDERATION | process (non-HOUSE) | APPROVED | Clerk/Supervisor |
| UNDER_CONSIDERATION | process (HOUSE) | WORTHINESS_ANALYSIS | Clerk/Supervisor |
| WORTHINESS_ANALYSIS | decision(approve=true) | APPROVED | Manager |
| WORTHINESS_ANALYSIS | decision(approve=false) | REJECTED | Manager |
| APPROVED | customer-sign(true) | ACCEPTED | Customer |
| APPROVED | customer-sign(false) | CANCELED | Customer |
| ACCEPTED | sign | SETTLED | Manager |

### 6.2 Credit Worthiness Rules

During loan processing, the system checks:
- Customer with first name "Alice" → Automatically credit worthy
- Customer with last name "Power" → Has bank privilege
- Property type "HOUSE" → High risk, requires manager review

### 6.3 Monthly Payment Calculation

Formula: Standard amortization formula
- Annual Interest Rate: 5%
- Monthly Rate = Annual Rate / 12
- Monthly Payment = (Loan Amount × Monthly Rate × (1 + Monthly Rate)^Term) / ((1 + Monthly Rate)^Term - 1)

## 7. Security Configuration

### 7.1 JWT Configuration

- **Secret Key:** Configured in application.properties
- **Token Expiration:** 86400000ms (24 hours)
- **Algorithm:** HS256

### 7.2 Role-Based Access Control

| Endpoint Pattern | Allowed Roles |
|-----------------|---------------|
| /api/auth/** | Public |
| /api/loans | CUSTOMER |
| /api/broker/** | BROKER |
| /api/clerk/** | CLERK, SUPERVISOR |
| /api/manager/** | MANAGER |

### 7.3 Password Encoding

Passwords are BCrypt encoded before storage using strength 10.

## 8. Postman Collection Usage

### 8.1 Authentication Flow

For each role, perform authentication before using role-specific endpoints:

1. **Register** → POST `/api/auth/register` with role in body
2. **Login** → POST `/api/auth/login` → Save token from response
3. **Use Token** → Add `Authorization: Bearer <token>` header to requests

### 8.2 Recommended Test Accounts

| Role | Email | Password |
|------|-------|----------|
| Customer | customer@test.com | password123 |
| Broker | broker@westbank.com | password123 |
| Clerk | clerk@westbank.com | password123 |
| Supervisor | supervisor@westbank.com | password123 |
| Manager | manager@westbank.com | password123 |

## 9. Complete API Testing Flow

### Step 1: Register All Users
```
POST /api/auth/register (Customer)
POST /api/auth/register (Broker)
POST /api/auth/register (Clerk)
POST /api/auth/register (Supervisor)
POST /api/auth/register (Manager)
```

### Step 2: Login All Users
```
POST /api/auth/login (Customer)  → Save to customerToken
POST /api/auth/login (Broker)    → Save to brokerToken
POST /api/auth/login (Clerk)    → Save to clerkToken
POST /api/auth/login (Supervisor) → Save to supervisorToken
POST /api/auth/login (Manager)  → Save to managerToken
```

### Step 3: Create and Process Loan
```
1. Customer: POST /api/loans (create application)
2. Broker: GET /api/broker/loans (view INITIALIZED loans)
3. Broker: PATCH /api/broker/loans/{id}/accept
4. Clerk: GET /api/clerk/loans (view UNDER_CONSIDERATION loans)
5. Clerk: PATCH /api/clerk/loans/{id}/process
   - If HOUSE → goes to Manager for WORTHINESS_ANALYSIS
   - Otherwise → APPROVED, contract created
6. Manager: GET /api/manager/loans (view WORTHINESS_ANALYSIS loans)
7. Manager: PATCH /api/manager/loans/{id}/decision?approve=true
8. Customer: PATCH /api/loans/{id}/customer-sign?sign=true
9. Manager: PATCH /api/manager/loans/{id}/sign
```

## 10. Error Handling

Common HTTP Status Codes:
- `200 OK` - Successful operation
- `400 Bad Request` - Invalid input data
- `401 Unauthorized` - Missing or invalid JWT token
- `403 Forbidden` - Insufficient role permissions
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

## 11. Database Tables

After JPA auto-creation, the following tables are available:
- `users` - User accounts
- `loan_applications` - Loan applications
- `contracts` - Loan contracts

JPA is configured with `ddl-auto=update`, so tables are automatically created/updated on application startup.
