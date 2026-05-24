
# Westbank Loan System

REST-based Loan Application System built with Spring Boot, PostgreSQL, and JWT Authentication.

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- PostgreSQL 12+

## Setup

### 1. Database Setup

Create a PostgreSQL database:
```sql
CREATE DATABASE loan_system;
```

Update database credentials in `src/main/resources/application.properties` if needed:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/loan_system
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 2. Build and Run

```bash
mvn clean install
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Authentication

#### Register User
```
POST /api/auth/register
Content-Type: application/json

{
  "email": "customer@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER",
  "phone": "1234567890"
}
```

#### Login
```
POST /api/auth/login
Content-Type: application/json

{
  "email": "customer@example.com",
  "password": "password123"
}
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "userId": 1,
  "email": "customer@example.com",
  "role": "CUSTOMER"
}
```

### Customer Endpoints

#### Create Loan Application
```
POST /api/loans
Authorization: Bearer &lt;token&gt;
Content-Type: application/json

{
  "loanReason": "Home Purchase",
  "propertyType": "HOUSE",
  "address": "123 Main St, City",
  "purchasePrice": 500000,
  "loanAmount": 400000,
  "loanTermMonths": 360,
  "dataAccessConsent": true
}
```

#### Get My Loan Applications
```
GET /api/loans
Authorization: Bearer &lt;token&gt;
```

#### Sign/Cancel Contract
```
PATCH /api/loans/{id}/customer-sign?sign=true
Authorization: Bearer &lt;token&gt;
```

### Broker Endpoints

#### Get Initialized Loans
```
GET /api/broker/loans
Authorization: Bearer &lt;token&gt;
```

#### Accept Loan Application
```
PATCH /api/broker/loans/{id}/accept
Authorization: Bearer &lt;token&gt;
```

### Clerk/Supvervisor Endpoints

#### Get Under Consideration Loans
```
GET /api/clerk/loans
Authorization: Bearer &lt;token&gt;
```

#### Process Loan Application
```
PATCH /api/clerk/loans/{id}/process
Authorization: Bearer &lt;token&gt;
```

### Manager Endpoints

#### Get Worthiness Analysis Loans
```
GET /api/manager/loans
Authorization: Bearer &lt;token&gt;
```

#### Approve/Reject Loan
```
PATCH /api/manager/loans/{id}/decision?approve=true
Authorization: Bearer &lt;token&gt;
```

#### Get Accepted Loans
```
GET /api/manager/accepted-loans
Authorization: Bearer &lt;token&gt;
```

#### Sign Contract
```
PATCH /api/manager/loans/{id}/sign
Authorization: Bearer &lt;token&gt;
```

## User Roles

- **CUSTOMER**: Can create loan applications and sign contracts
- **BROKER**: Can accept initial loan applications
- **CLERK**: Can process loans under $1M
- **SUPERVISOR**: Can process loans $1M and above
- **MANAGER**: Can approve/reject high-risk loans and sign contracts

## Loan Status Flow

1. **INITIALIZED** - Customer submits application
2. **UNDER_CONSIDERATION** - Broker accepts
3. **WORTHINESS_ANALYSIS** - Clerk/supervisor processes (only high risk)
4. **APPROVED** - System or manager approves
5. **ACCEPTED** - Customer signs
6. **SETTLED** - Manager signs and settlement complete
7. **REJECTED** - Manager rejects
8. **CANCELED** - Customer cancels

## Automated Checks

- **Credit Worthiness**: First name == "Alice"
- **Bank Privilege**: Last name == "Power"
- **Risk Assessment**: HOUSE = High Risk, Other = Low Risk
- **Monthly Payment**: Calculated using amortization formula (5% annual rate)
