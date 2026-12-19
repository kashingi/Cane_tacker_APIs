<div align="center">

# Cane Tracker Backend API

REST API for managing cane plantations, cutting cycles, expenses, revenues, dashboards, authentication, and audit logs.

</div>

## Overview

- **Framework:** Spring Boot 4.1.3
- **Language:** Java 25
- **Database:** MySQL
- **Authentication:** JWT bearer tokens
- **Base URL:** `http://localhost:8085`
- **API prefix:** `/v1/api`

## Running the API

1. Create a MySQL database named `canetrackerdb`.
2. Update the database and mail settings in `src/main/resources/application.properties`.
3. Run the application:

   ```bash
   ./mvnw spring-boot:run
   ```

The application listens on port `8085` by default.

## Authentication

The following authentication endpoints are public:

- `POST /v1/api/auth/signup`
- `POST /v1/api/auth/login`
- `POST /v1/api/auth/verify-email`
- `POST /v1/api/auth/resend-verificationToken`
- `POST /v1/api/auth/forgot-password`
- `POST /v1/api/auth/reset-password`

All other endpoints require:

```http
Authorization: Bearer <jwt-token>
```

The JWT is returned by the login endpoint and is valid for 24 hours.

## Response Format

Endpoints that return an object or collection use this envelope:

```json
{
  "message": "Human-readable message",
  "payLoad": {},
  "status": "SUCCESS"
}
```

For errors, `status` is `"ERROR"` and `payLoad` is omitted by most endpoints.

Some authentication endpoints return a simple JSON object:

```json
{
  "message": "Operation completed"
}
```

The login endpoint returns:

```json
{
  "token": "<jwt-token>"
}
```

## Roles and Access

The application recognizes `ADMIN`, `OWNER`, and `USER` authorities.

| Area | Access rule |
| --- | --- |
| Authentication | Public except password change |
| Plantations | Admins can manage all plantations; owners can read/update their own |
| Cutting cycles | Admins and the plantation owner |
| Expenses and revenues | Admins and the plantation owner |
| Dashboard | Admins and owners |
| Audit logs | Admins only |

> A new signup is created with the `USER` role. The current implementation does not expose a public endpoint for assigning `ADMIN` or `OWNER` roles.

---

# Authentication APIs

Base path: `/v1/api/auth`

## Sign Up

```http
POST /v1/api/auth/signup
```

Creates a user, sends an email verification token, and returns `201 Created`.

```json
{
  "email": "owner@example.com",
  "fullName": "Jane Owner",
  "password": "StrongPassword123",
  "role": "USER",
  "active": "false"
}
```

The server forces the role to `USER` and sets the account to inactive and unverified. The `role` and `active` request fields are accepted by the DTO but are ignored by the signup service.

## Login

```http
POST /v1/api/auth/login
```

```json
{
  "email": "owner@example.com",
  "password": "StrongPassword123"
}
```

Returns `200 OK` with the JWT:

```json
{
  "token": "<jwt-token>"
}
```

The account must be active and its email must be verified.

## Verify Email

```http
POST /v1/api/auth/verify-email?token=<verification-token>
```

The token is sent by email and expires after 24 hours.

## Resend Verification Token

```http
POST /v1/api/auth/resend-verificationToken
```

```json
{
  "email": "owner@example.com"
}
```

## Forgot Password

```http
POST /v1/api/auth/forgot-password
```

```json
{
  "email": "owner@example.com"
}
```

The current implementation sends the verification email flow for this request.

## Reset Password

```http
POST /v1/api/auth/reset-password
```

```json
{
  "token": "<reset-token>",
  "newPassword": "NewStrongPassword123"
}
```

## Change Password

```http
POST /v1/api/auth/change-password
Authorization: Bearer <jwt-token>
```

```json
{
  "currentPassword": "StrongPassword123",
  "newPassword": "NewStrongPassword123"
}
```

---

# Plantation APIs

Base path: `/v1/api/plantations`

## Create Plantation

```http
POST /v1/api/plantations/createPlantation
Authorization: Bearer <jwt-token>
```

```json
{
  "locationName": "Kibinge",
  "totalAcres": 120.50,
  "leasingStartDate": "2026-01-15",
  "status": "ACTIVE",
  "ownerId": 10
}
```

- `locationName` is trimmed.
- The plantation is created with `ACTIVE` status.
- `ownerId` is not used when creating; the authenticated user becomes the owner.
- A duplicate location name for the same owner is rejected.

## Get All Plantations

```http
GET /v1/api/plantations/getAllPlantations
Authorization: Bearer <jwt-token>
```

Admins receive all plantations. Owners receive their own plantations. Other roles receive an empty list.

## Get Plantation by ID

```http
GET /v1/api/plantations/getPlantationById/{id}
Authorization: Bearer <jwt-token>
```

## Update Plantation

```http
PUT /v1/api/plantations/updatePlantation/{id}
Authorization: Bearer <jwt-token>
```

```json
{
  "locationName": "Kibinge East",
  "totalAcres": 125.00,
  "leasingStartDate": "2026-01-15",
  "status": "ACTIVE",
  "ownerId": 10
}
```

Only an admin can reassign `ownerId`.

## Delete Plantation

```http
DELETE /v1/api/plantations/deletePlantation/{id}
Authorization: Bearer <jwt-token>
```

This is a soft delete. The plantation status is changed to `INACTIVE`.

## Plantation Response

```json
{
  "id": 1,
  "locationName": "Kibinge",
  "totalAcres": 120.50,
  "leasingStartDate": "2026-01-15",
  "status": "ACTIVE",
  "cuttingCycles": null,
  "createdAt": "2026-01-15T10:30:00Z",
  "updatedAt": "2026-01-15T10:30:00Z"
}
```

`cuttingCycles` is currently not populated by the plantation mapper.

---

# Cutting Cycle APIs

Base path: `/v1/api/cutting-cycles`

## Cutting Cycle Request

```json
{
  "cycleType": "FIRST_CUTTING",
  "harvestDate": "2026-07-10",
  "quantityHarvestedTons": 450.75,
  "notes": "Good harvest"
}
```

`cycleType` is trimmed and converted to uppercase. Cycle numbers are assigned automatically in ascending order.

## Add Cutting Cycle

```http
POST /v1/api/cutting-cycles/addCuttingCycles
Authorization: Bearer <jwt-token>
```

## Get Cutting Cycles

```http
GET /v1/api/cutting-cycles/getCuttingCycle
Authorization: Bearer <jwt-token>
```

## Update Cutting Cycle

```http
PUT /v1/api/cutting-cycles/updateCuttingCycle/{id}
Authorization: Bearer <jwt-token>
```

## Delete Cutting Cycle

```http
DELETE /v1/api/cutting-cycles/deleteCuttingCycle
Authorization: Bearer <jwt-token>
```

Delete is a soft delete; the cycle status is changed to `INACTIVE`.

## Cutting Cycle Response

```json
{
  "id": 15,
  "cycleType": "FIRST_CUTTING",
  "cycleNumber": 1,
  "harvestDate": "2026-07-10",
  "quantityHarvestedTons": 450.75,
  "notes": "Good harvest",
  "createdAt": "2026-07-10T08:15:00Z"
}
```

> **Implementation caveat:** The cutting-cycle controller declares `plantationId` as a `@PathVariable`, but none of its route templates contains `{plantationId}`. The update method also declares the cycle ID in its path but its service expects that ID, while the controller's `plantationId` variable is not present in the route. Before these endpoints can be used reliably, the controller route templates and parameter bindings need to be aligned (for example, `/.../{plantationId}` for create/list/delete and `/.../{id}` for update/delete with the cycle ID).

---

# Expense APIs

Base path: `/v1/api/expenses`

## Expense Request

```json
{
  "plantationId": 1,
  "cuttingCycleId": 15,
  "category": "LABOUR",
  "description": "Harvest labour",
  "transactionDate": "2026-07-10",
  "amount": 125000.00
}
```

`cuttingCycleId` is optional. When supplied, the cycle must belong to the selected plantation.

## Create Expense

```http
POST /v1/api/expenses/createExpense
Authorization: Bearer <jwt-token>
```

## Get Expenses by Plantation

```http
GET /v1/api/expenses/getByPlantation/{plantationId}
Authorization: Bearer <jwt-token>
```

Returns active expenses ordered by transaction date descending.

## Get My Expenses

```http
GET /v1/api/expenses/getMyExpenses
Authorization: Bearer <jwt-token>
```

Returns active expenses for plantations owned by the authenticated user.

## Get Expense by ID

```http
GET /v1/api/expenses/getExpenseById/{id}
Authorization: Bearer <jwt-token>
```

## Update Expense

```http
PUT /v1/api/expenses/updateExpense/{id}
Authorization: Bearer <jwt-token>
```

The request body uses the expense request schema above.

## Delete Expense

```http
DELETE /v1/api/expenses/deleteExpense/{id}
Authorization: Bearer <jwt-token>
```

This is a soft delete; the expense status is changed to `INACTIVE`.

## Expense Response

```json
{
  "id": 25,
  "plantationId": 1,
  "plantationName": "Kibinge",
  "cuttingCycleId": 15,
  "cycleType": "FIRST_CUTTING",
  "category": "LABOUR",
  "description": "Harvest labour",
  "transactionDate": "2026-07-10",
  "amount": 125000.00,
  "status": "ACTIVE",
  "createdAt": "2026-07-10T10:00:00Z"
}
```

---

# Revenue APIs

Base path: `/v1/api/revenues`

## Revenue Request

```json
{
  "plantationId": 1,
  "cuttingCycleId": 15,
  "buyerName": "Cane Buyer Ltd",
  "quantityTons": 420.50,
  "amount": 950000.00,
  "transactionDate": "2026-07-11"
}
```

`cuttingCycleId` is optional. When supplied, the cycle must belong to the selected plantation.

## Create Revenue

```http
POST /v1/api/revenues/createRevenue
Authorization: Bearer <jwt-token>
```

## Get Revenues by Plantation

```http
GET /v1/api/revenues/getRevenuesByPlantation/{plantationId}
Authorization: Bearer <jwt-token>
```

Returns active revenues ordered by transaction date descending.

## Get My Revenues

```http
GET /v1/api/revenues/getMyRevenues
Authorization: Bearer <jwt-token>
```

Returns active revenues for plantations owned by the authenticated user.

## Get Revenue by ID

```http
GET /v1/api/revenues/getRevenueById/{id}
Authorization: Bearer <jwt-token>
```

## Update Revenue

```http
PUT /v1/api/revenues/updateRevenue/{id}
Authorization: Bearer <jwt-token>
```

The request body uses the revenue request schema above.

## Delete Revenue

```http
DELETE /v1/api/revenues/deleteRevenue/{id}
Authorization: Bearer <jwt-token>
```

This is a soft delete; the revenue status is changed to `INACTIVE`.

## Revenue Response

```json
{
  "id": 30,
  "plantationId": 1,
  "plantationName": "Kibinge",
  "cuttingCycleId": 15,
  "cycleType": "FIRST_CUTTING",
  "buyerName": "Cane Buyer Ltd",
  "quantityTons": 420.50,
  "amount": 950000.00,
  "transactionDate": "2026-07-11",
  "status": "ACTIVE",
  "createdAt": "2026-07-11T11:00:00Z"
}
```

---

# Dashboard API

## Get Dashboard

```http
GET /v1/api/dashboard
Authorization: Bearer <jwt-token>
```

Optional query parameters:

```http
GET /v1/api/dashboard?year=2026&period=YEAR
```

`year` and `period` are accepted by the controller, but the current dashboard service does not use them.

Admins receive dashboard data for all plantations. Owners receive data for plantations they own.

```json
{
  "message": "Dashboard data retrieved successfully",
  "payLoad": {
    "summary": {
      "totalExpenses": 125000.00,
      "totalRevenue": 950000.00,
      "totalSales": 950000.00,
      "netProfit": 825000.00
    },
    "performanceByLocation": [
      {
        "plantationId": 1,
        "locationName": "Kibinge",
        "acres": 120.50,
        "sales": 950000.00,
        "expenses": 125000.00,
        "revenue": 950000.00,
        "netProfit": 825000.00
      }
    ],
    "recentExpenses": [],
    "recentRevenues": []
  },
  "status": "SUCCESS"
}
```

Only plantations with `ACTIVE` status are included.

---

# Audit Log APIs

Base path: `/v1/api/audit-logs`

Both endpoints require an `ADMIN` role.

## Get All Logs

```http
GET /v1/api/audit-logs/getAllLogs?page=0&size=20&sort=createdAt,desc
Authorization: Bearer <jwt-token>
```

The default page size is 20.

## Search Logs by Username

```http
GET /v1/api/audit-logs/search?username=<username>&page=0&size=20
Authorization: Bearer <jwt-token>
```

The username search is case-insensitive and uses a contains match.

## Audit Log Response

```json
{
  "id": 100,
  "username": "admin@example.com",
  "action": "CREATE",
  "entityName": "Plantation",
  "entityId": 1,
  "details": "Created plantation: Kibinge",
  "ipAddress": null,
  "createdAt": "2026-01-15T10:30:00Z"
}
```

The audit log page is returned inside the standard `payLoad` field and uses Spring Data's page structure (`content`, `pageable`, `totalElements`, `totalPages`, and so on).

---

# Common HTTP Status Codes

| Status | Meaning |
| --- | --- |
| `200 OK` | Request completed successfully |
| `201 Created` | Resource created successfully |
| `400 Bad Request` | Invalid input, duplicate resource, or invalid/expired token |
| `401 Unauthorized` | Missing/invalid credentials or unauthenticated access |
| `403 Forbidden` | Authenticated user does not have access to the resource |
| `404 Not Found` | Requested entity does not exist |
| `500 Internal Server Error` | Unexpected server-side error |

## Data Types

| Type | Format |
| --- | --- |
| Date | ISO-8601 date, for example `2026-07-10` |
| Timestamp | ISO-8601 instant, for example `2026-07-10T10:00:00Z` |
| Decimal | JSON number, for example `450.75` |
| ID | Integer/long value |

## CORS

Cross-origin requests are enabled on all controllers. CORS configuration is also provided in `CorsConfig`.