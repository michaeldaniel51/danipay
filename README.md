# Danipay

Danipay is a bill payment and utilities application built with Spring Boot.

## Table of Contents

- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Installation](#installation)
- [Running the Application](#running-the-application)
- [Configuration](#configuration)
- [API Endpoints](#api-endpoints)
  - [Authentication & Verification](#authentication--verification)
  - [Wallet](#wallet)
  - [Transactions & Transfers](#transactions--transfers)
  - [Bills](#bills)
  - [KYC](#kyc)
  - [Admin](#admin)
    - [Approvals](#approvals)
    - [Users](#users)
    - [Transactions](#admin-transactions)
    - [Wallets](#admin-wallets)
- [Example Requests and Responses](#example-requests-and-responses)

## Getting Started

### Prerequisites

- Java 21
- Maven

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/dannycodes/danipay.git
   ```
2. Navigate to the project directory:
   ```bash
   cd danipay
   ```
3. Install the dependencies:
   ```bash
   mvn install
   ```

## Running the Application

You can run the application using the following command:

```bash
mvn spring-boot:run
```

The application will be available at `http://localhost:8080`.

### Profiles

Profile-specific configs are available at:
- `src/main/resources/application-dev.properties`
- `src/main/resources/application-test.properties`
- `src/main/resources/application-prod.properties`

Select a profile before starting the app:

```powershell
$env:SPRING_PROFILES_ACTIVE="dev"
```

### Postman Collection

You can generate a full collection directly from OpenAPI:

1. Run the app.
2. Open `http://localhost:8080/v3/api-docs` to confirm the spec is available.
3. In Postman, click **Import** and paste the URL above (or download and import the JSON file).

For authenticated endpoints, set a collection variable `accessToken` and use Bearer auth with `{{accessToken}}`.

A full ready-made collection is also included at:
- `postman/Danipay.postman_collection.json`

To regenerate it from controllers:
```powershell
./scripts/generate-postman-collection.ps1
```

## Configuration

The application uses `application.properties` for configuration. For production, you should override these using environment variables.

| Property | Environment Variable | Description |
| :--- | :--- | :--- |
| `danipay.jwt.secretBase64` | `DANIPAY_JWT_SECRET_BASE64` | Base64 encoded secret for JWT signing. |
| `danipay.bootstrap.superAdmin.enabled` | `DANIPAY_BOOTSTRAP_SUPERADMIN_ENABLED` | Enable startup super-admin seeding. |
| `danipay.bootstrap.superAdmin.identifier` | `DANIPAY_BOOTSTRAP_SUPERADMIN_IDENTIFIER` | Default super-admin login identifier. |
| `danipay.bootstrap.superAdmin.phoneNumber` | `DANIPAY_BOOTSTRAP_SUPERADMIN_PHONENUMBER` | Default super-admin phone number. |
| `danipay.bootstrap.superAdmin.password` | `DANIPAY_BOOTSTRAP_SUPERADMIN_PASSWORD` | Default super-admin password (change in production). |
| `danipay.paystack.secretKey` | `DANIPAY_PAYSTACK_SECRET_KEY` | Paystack Secret Key. |
| `danipay.vtpass.apiKey` | `DANIPAY_VTPASS_API_KEY` | VTpass API Key. |
| `danipay.sendgrid.apiKey` | `DANIPAY_SENDGRID_API_KEY` | SendGrid API Key for emails. |
| `danipay.termii.apiKey` | `DANIPAY_TERMII_API_KEY` | Termii API Key for SMS. |

Super-admin bootstrap is enabled by default with `admin` / `password`.
The seeded super user is kept `ACTIVE`, verified, and assigned all available RBAC roles at startup.
You can override credentials via environment variables:

```powershell
$env:DANIPAY_BOOTSTRAP_SUPERADMIN_ENABLED="true"
$env:DANIPAY_BOOTSTRAP_SUPERADMIN_IDENTIFIER="admin"
$env:DANIPAY_BOOTSTRAP_SUPERADMIN_PHONENUMBER="+2348000000000"
$env:DANIPAY_BOOTSTRAP_SUPERADMIN_PASSWORD="ChangeThisNow!"
```

## API Endpoints

### Authentication & Verification

- `POST /api/auth/register`: Register a new user.
- `POST /api/auth/login`: Authenticate a user and get a JWT token.
- `POST /api/auth/refresh`: Refresh a JWT token.
- `POST /api/auth/logout`: Log out the current user.
- `POST /api/auth/verify-otp`: Verify an OTP sent via Email or SMS.
- `POST /api/auth/resend-otp`: Resend an OTP.
- `otpChannel` can be passed on register/login (`EMAIL` or `SMS`) to control where OTP is sent.
- If a user is already registered but still `UNVERIFIED`, calling register again with the same credentials resumes onboarding and sends a new OTP.

### Wallet

- `POST /api/wallets`: Create a new wallet.
- `GET /api/wallets/me`: Get current user's default wallet.
- `GET /api/wallets/me/balance`: Get current user's wallet balance.
- `POST /api/wallets/me/fund`: Fund current user's default wallet.
- `GET /api/wallets/{walletId}`: Get wallet details.
- `GET /api/wallets/{walletId}/balance`: Get wallet balance.
- `POST /api/wallets/{walletId}/fund`: Fund a wallet.

### Transactions & Transfers

- `GET /api/transactions`: Get a paginated list of transactions (`walletId` is now optional for self-service).
- `GET /api/transactions/{reference}`: Get a transaction by its reference.
- `POST /api/transfers`: Initiate a transfer to another wallet (`fromWalletId` is optional for self-service).
- `GET /api/transfers/{reference}`: Get transfer details.

### Bills

- `GET /api/bills/catalog/categories`: Get bill categories.
- `GET /api/bills/catalog/services`: Get services for a category (e.g., MTN, DSTV).
- `GET /api/bills/catalog/variations/{serviceId}`: Get variations (plans) for a service.
- `POST /api/bills/catalog/verify-customer`: Verify customer details (e.g., meter number).
- `POST /api/bills/data`: Purchase mobile data.
- `POST /api/bills/airtime`: Purchase airtime.
- `POST /api/bills/electricity`: Pay electricity bill.
- `POST /api/bills/tv`: Pay TV subscription.
- All bill purchase endpoints support self-service by allowing `walletId` to be omitted.
- `GET /api/bills/payments`: List bill payments.

### KYC

- `POST /api/kyc/submit`: Submit KYC details.
- `GET /api/kyc/me`: Get current user's KYC status.

### Admin

#### Approvals

- `GET /api/admin/approvals/pending`: Get a list of pending approvals.
- `GET /api/admin/approvals`: Get a paginated list of approvals.
- `POST /api/admin/approvals/tier-upgrade`: Request a tier upgrade for a user.
- `POST /api/admin/approvals/reversal`: Request a transaction reversal.
- `POST /api/admin/approvals/{id}/approve`: Approve an approval request.
- `POST /api/admin/approvals/{id}/reject`: Reject an approval request.

#### Users

- `PUT /api/admin/users/{userId}/status`: Update a user's status.

#### Admin Transactions

- `GET /api/admin/transactions`: Get a paginated list of all transactions.
- `GET /api/admin/transactions/export.csv`: Export transactions to a CSV file.

#### Admin Wallets

- `GET /api/admin/wallets`: Get a paginated list of all wallets.
- `GET /api/admin/wallets/{walletId}`: Get details of a specific wallet.
- `PUT /api/admin/wallets/{walletId}/status`: Update the status of a wallet.
- `GET /api/admin/wallets/export.csv`: Export wallets to a CSV file.

## Example Requests and Responses

### Register a new user

**Request:**

```bash
curl -X POST http://localhost:8080/api/auth/register \
-H "Content-Type: application/json" \
-d '{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "password": "password123",
  "phoneNumber": "+2348012345678"
}'
```

### Login

**Request:**

```bash
curl -X POST http://localhost:8080/api/auth/login \
-H "Content-Type: application/json" \
-d '{
  "email": "john.doe@example.com",
  "password": "password123"
}'
```

### Fund a wallet

**Request:**

```bash
curl -X POST http://localhost:8080/api/wallets/1/fund \
-H "Content-Type: application/json" \
-H "Authorization: Bearer <token>" \
-d '{
  "reference": "funding-ref-123",
  "amount": 1000.00
}'
```

### Submit KYC

**Request:**

```bash
curl -X POST http://localhost:8080/api/kyc/submit \
-H "Content-Type: application/json" \
-H "Authorization: Bearer <token>" \
-d '{
  "fullName": "John Doe",
  "dateOfBirth": "1990-01-01",
  "bvn": "12345678901",
  "nin": "12345678901"
}'
```

### Verify OTP

**Request:**

```bash
curl -X POST http://localhost:8080/api/auth/verify-otp \
-H "Content-Type: application/json" \
-d '{
  "channel": "EMAIL",
  "code": "123456"
}'
```
