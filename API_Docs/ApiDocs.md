# 📡 API Documentation

**Finance Data Processing & Access Control Backend**  
Built with Spring Boot · JWT Auth · Role-Based Access Control

---

## 🌐 Base URL

```
http://localhost:8080
```

---

## 🔐 Authentication Flow

All secured endpoints require a JWT token. Here's how to get one:

**Step 1** — Register a user via `POST /api/users/register`  
**Step 2** — Login via `POST /api/users/login` → copy the `token` from the response  
**Step 3** — Pass the token in every secured request header:

```
Authorization: Bearer <your_token_here>
```

> Tokens expire after **24 hours**. Login again to get a new one.

---

## 📄 Swagger UI

Interactive API explorer available at:

```
http://localhost:8080/swagger-ui/index.html
```

**Steps:**
1. Open the URL above in your browser
2. Call `POST /api/users/login` directly in Swagger
3. Copy the `token` from the response
4. Click the **🔒 Authorize** button (top right)
5. Enter: `Bearer <your_token_here>` → Click **Authorize**
6. All subsequent requests in Swagger will include your JWT automatically

---

## 📮 Postman Usage

**Base URL environment variable:**

| Variable  | Value                    |
|-----------|--------------------------|
| `baseUrl`  | `http://localhost:8080`  |
| `token`    | *(set after login)*      |

**Recommended setup:**
1. Set `{{baseUrl}}` as an environment variable
2. Call `POST {{baseUrl}}/api/users/login`
3. Copy the `token` from the response body
4. In the **Authorization** tab of each request, select `Bearer Token` and paste the token
5. Or set `{{token}}` as an environment variable and reference it across requests

---

## 👥 Roles & Permissions Summary

| Role     | View Dashboard | View Records | Create/Edit/Delete | Manage Users |
|----------|:--------------:|:------------:|:------------------:|:------------:|
| VIEWER   | ✅              | ❌            | ❌                  | ❌            |
| ANALYST  | ✅              | ✅            | ❌                  | ❌            |
| ADMIN    | ✅              | ✅            | ✅                  | ✅            |

---

## 📂 API Endpoints

---

### 🔐 Auth APIs

---

#### 🔹 POST /api/users/register

**Description:** Register a new user with a specified role.

**Access:** Public (no token required)

**Request:**
```json
{
  "email": "admin@finance.com",
  "password": "admin123",
  "role": "ADMIN"
}
```

> `role` must be one of: `ADMIN`, `ANALYST`, `VIEWER`  
> `password` must be at least 6 characters

**Response:** `201 Created`
```json
{
  "id": 1,
  "email": "admin@finance.com",
  "role": "ADMIN",
  "active": true,
  "createdAt": "2026-04-02T10:00:00"
}
```

**cURL:**
```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@finance.com",
    "password": "admin123",
    "role": "ADMIN"
  }'
```

**Errors:**
```
400 → Email is already in use
400 → Validation error (missing fields, invalid email format, short password)
```

---

#### 🔹 POST /api/users/login

**Description:** Login with email and password. Returns a JWT token.

**Access:** Public (no token required)

**Request:**
```json
{
  "email": "admin@finance.com",
  "password": "admin123"
}
```

**Response:** `200 OK`
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "admin@finance.com",
  "role": "ADMIN"
}
```

**cURL:**
```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@finance.com",
    "password": "admin123"
  }'
```

**Errors:**
```
400 → Email or password is blank
401 → Invalid credentials
403 → Account is inactive (deactivated by admin)
```

---

### 👤 Admin APIs

> All endpoints in this section require `ADMIN` role.

---

#### 🔹 GET /api/admin/users

**Description:** Get a list of all registered users in the system.

**Access:** Admin only

**Request:** No body required

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "email": "admin@finance.com",
    "role": "ADMIN",
    "active": true,
    "createdAt": "2026-04-01T09:00:00"
  },
  {
    "id": 2,
    "email": "analyst@finance.com",
    "role": "ANALYST",
    "active": true,
    "createdAt": "2026-04-01T09:30:00"
  }
]
```

**cURL:**
```bash
curl -X GET http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer <token>"
```

**Errors:**
```
401 → Missing or invalid token
403 → Insufficient role (not ADMIN)
```

---

#### 🔹 PUT /api/admin/users/{id}/role

**Description:** Update a user's role (e.g. promote VIEWER to ANALYST).

**Access:** Admin only

**Path Parameter:** `id` — the user's ID

**Request:**
```json
{
  "role": "ANALYST"
}
```

> `role` must be one of: `ADMIN`, `ANALYST`, `VIEWER`

**Response:** `200 OK`
```json
{
  "id": 2,
  "email": "analyst@finance.com",
  "role": "ANALYST",
  "active": true,
  "createdAt": "2026-04-01T09:30:00"
}
```

**cURL:**
```bash
curl -X PUT http://localhost:8080/api/admin/users/2/role \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"role": "ANALYST"}'
```

**Errors:**
```
400 → Role is required / invalid role value
401 → Missing or invalid token
403 → Insufficient role (not ADMIN)
404 → User not found with given id
```

---

#### 🔹 PUT /api/admin/users/{id}/status

**Description:** Activate or deactivate a user's account.

**Access:** Admin only

**Path Parameter:** `id` — the user's ID

**Request:**
```json
{
  "isActive": false
}
```

**Response:** `200 OK`
```json
{
  "id": 3,
  "email": "viewer@finance.com",
  "role": "VIEWER",
  "active": false,
  "createdAt": "2026-04-01T10:00:00"
}
```

**cURL:**
```bash
curl -X PUT http://localhost:8080/api/admin/users/3/status \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"isActive": false}'
```

**Errors:**
```
400 → isActive field is required
401 → Missing or invalid token
403 → Insufficient role (not ADMIN)
404 → User not found with given id
```

---

### 💰 Financial Records APIs

---

#### 🔹 POST /api/records

**Description:** Create a new financial record (income or expense).

**Access:** Admin only

**Request:**
```json
{
  "amount": 1500.00,
  "type": "EXPENSE",
  "category": "Travel",
  "transactionDate": "2026-04-01",
  "notes": "Flight to Delhi"
}
```

> `type` must be: `INCOME` or `EXPENSE`  
> `amount` must be greater than `0.01`  
> `transactionDate` format: `YYYY-MM-DD`  
> `notes` is optional

**Response:** `201 Created`
```json
{
  "id": 1,
  "amount": 1500.00,
  "type": "EXPENSE",
  "category": "Travel",
  "transactionDate": "2026-04-01",
  "notes": "Flight to Delhi"
}
```

**cURL:**
```bash
curl -X POST http://localhost:8080/api/records \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 1500.00,
    "type": "EXPENSE",
    "category": "Travel",
    "transactionDate": "2026-04-01",
    "notes": "Flight to Delhi"
  }'
```

**Errors:**
```
400 → Validation error (missing required fields, amount ≤ 0)
401 → Missing or invalid token
403 → Insufficient role (not ADMIN)
```

---

#### 🔹 GET /api/records

**Description:** Get all financial records with optional filters and pagination. Sorted by date (newest first).

**Access:** Admin, Analyst

**Query Parameters:**

| Parameter     | Type              | Required | Description                              |
|---------------|-------------------|----------|------------------------------------------|
| `type`        | `INCOME`/`EXPENSE`| No       | Filter by transaction type               |
| `category`    | string            | No       | Filter by category (partial match)       |
| `startDate`   | `YYYY-MM-DD`      | No       | Filter from this date                    |
| `endDate`     | `YYYY-MM-DD`      | No       | Filter to this date                      |
| `keyword`     | string            | No       | Search across category and notes fields  |
| `page`        | int               | No       | Page number, default: `0`               |
| `size`        | int               | No       | Records per page, default: `10`         |

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 5,
      "amount": 500.00,
      "type": "EXPENSE",
      "category": "Food",
      "transactionDate": "2026-04-02",
      "notes": "Team lunch"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "size": 10,
  "number": 0
}
```

**cURL (with filters):**
```bash
curl -X GET "http://localhost:8080/api/records?type=EXPENSE&category=Travel&startDate=2026-01-01&endDate=2026-04-01&keyword=flight&page=0&size=10" \
  -H "Authorization: Bearer <token>"
```

**cURL (no filters — all records):**
```bash
curl -X GET http://localhost:8080/api/records \
  -H "Authorization: Bearer <token>"
```

**Errors:**
```
401 → Missing or invalid token
403 → Insufficient role (VIEWER cannot access this endpoint)
```

---

#### 🔹 PUT /api/records/{id}

**Description:** Update an existing financial record by ID.

**Access:** Admin only

**Path Parameter:** `id` — the record's ID

**Request:**
```json
{
  "amount": 2000.00,
  "type": "EXPENSE",
  "category": "Travel",
  "transactionDate": "2026-04-03",
  "notes": "Updated: Return flight"
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "amount": 2000.00,
  "type": "EXPENSE",
  "category": "Travel",
  "transactionDate": "2026-04-03",
  "notes": "Updated: Return flight"
}
```

**cURL:**
```bash
curl -X PUT http://localhost:8080/api/records/1 \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 2000.00,
    "type": "EXPENSE",
    "category": "Travel",
    "transactionDate": "2026-04-03",
    "notes": "Updated: Return flight"
  }'
```

**Errors:**
```
400 → Validation error (invalid fields)
401 → Missing or invalid token
403 → Insufficient role (not ADMIN)
404 → Record not found
```

---

#### 🔹 DELETE /api/records/{id}

**Description:** Soft-delete a record by ID. The record is flagged as deleted but remains in the database.

**Access:** Admin only

**Path Parameter:** `id` — the record's ID

**Request:** No body required

**Response:** `204 No Content`

**cURL:**
```bash
curl -X DELETE http://localhost:8080/api/records/1 \
  -H "Authorization: Bearer <token>"
```

**Errors:**
```
401 → Missing or invalid token
403 → Insufficient role (not ADMIN)
404 → Record not found
```

> **Note:** Deleted records are hidden from all list/filter queries automatically via Hibernate `@SQLRestriction`. They are never physically removed.

---

### 📊 Dashboard APIs

---

#### 🔹 GET /api/records/summary

**Description:** Returns a full financial dashboard summary — totals, category breakdown, trends, and recent activity.

**Access:** Admin, Analyst, Viewer *(all authenticated roles)*

**Request:** No body or query params required

**Response:** `200 OK`
```json
{
  "totalIncome": 50000.00,
  "totalExpense": 32000.00,
  "netBalance": 18000.00,
  "expenseByCategory": {
    "Travel": 12000.00,
    "Food": 8000.00,
    "Utilities": 12000.00
  },
  "monthlyTrends": {
    "2026-04": 5000.00,
    "2026-03": 7000.00,
    "2026-02": 6500.00,
    "2026-01": 4500.00,
    "2025-12": 4000.00,
    "2025-11": 5000.00
  },
  "weeklyTrends": {
    "2026-14": 1500.00,
    "2026-13": 2000.00,
    "2026-12": 1800.00,
    "2026-11": 1700.00
  },
  "recentActivity": [
    {
      "id": 10,
      "amount": 500.00,
      "type": "EXPENSE",
      "category": "Food",
      "transactionDate": "2026-04-02",
      "notes": "Team lunch"
    }
  ]
}
```

**Field Reference:**

| Field               | Description                                      |
|---------------------|--------------------------------------------------|
| `totalIncome`       | Sum of all INCOME records                        |
| `totalExpense`      | Sum of all EXPENSE records                       |
| `netBalance`        | `totalIncome - totalExpense`                     |
| `expenseByCategory` | Expense totals grouped by category               |
| `monthlyTrends`     | Expense totals for the last 6 months (`YYYY-MM`) |
| `weeklyTrends`      | Expense totals for the last 4 weeks (`YYYY-WW`)  |
| `recentActivity`    | The 5 most recent transactions                   |

**cURL:**
```bash
curl -X GET http://localhost:8080/api/records/summary \
  -H "Authorization: Bearer <token>"
```

**Errors:**
```
401 → Missing or invalid token
403 → Not authenticated (no valid role)
```

---

## ⚡ Rate Limiting

The API enforces **10 requests per minute** per client.

- Authenticated users are tracked by **User ID**
- Unauthenticated requests are tracked by **IP address**
- Swagger UI endpoints are **excluded** from rate limiting

**When limit is exceeded:**

`429 Too Many Requests`
```json
{
  "status": 429,
  "message": "Too many requests. Please try again later."
}
```

---

## 🚨 Common Error Responses

| Status | Meaning                                          |
|--------|--------------------------------------------------|
| `400`  | Bad request — validation failed or invalid input |
| `401`  | Unauthorized — token missing, expired, or invalid|
| `403`  | Forbidden — valid token but insufficient role    |
| `404`  | Not found — resource doesn't exist               |
| `429`  | Too many requests — rate limit exceeded          |
| `500`  | Internal server error — unexpected failure       |

**Validation error format (`400`):**
```json
{
  "email": "Invalid email format",
  "password": "Password must be at least 6 characters long"
}
```

**Business logic error format (`400`):**
```json
{
  "error": "Email is already in use"
}
```

---

## 🧪 Quick Test Flow (Recommended Order)

```
1.  POST   /api/users/register          → Create ADMIN user
2.  POST   /api/users/register          → Create ANALYST user
3.  POST   /api/users/register          → Create VIEWER user
4.  POST   /api/users/login             → Login as ADMIN → copy token
5.  POST   /api/records                 → Create some financial records (ADMIN)
6.  GET    /api/records                 → View records with filters (ADMIN/ANALYST)
7.  GET    /api/records/summary         → View dashboard (all roles)
8.  PUT    /api/records/{id}            → Update a record (ADMIN)
9.  DELETE /api/records/{id}            → Soft-delete a record (ADMIN)
10. GET    /api/admin/users             → List all users (ADMIN)
11. PUT    /api/admin/users/{id}/role   → Change a user's role (ADMIN)
12. PUT    /api/admin/users/{id}/status → Deactivate a user (ADMIN)
13. POST   /api/users/login             → Try login as deactivated user → expect 403
```

---

*Finance Backend API · Built with Spring Boot 4.x · Java 17 · PostgreSQL*