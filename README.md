# 💰 Finance Data Processing & Access Control Backend
> A  REST API backend for a multi-role finance dashboard  built with Spring Boot, JWT authentication, and strict role-based access control.

---

## 📌 Quick Demo

```
1. Register a user     →  POST /api/users/register
2. Login               →  POST /api/users/login  →  receive JWT token
3. Open Swagger UI     →  http://localhost:8080/swagger-ui/index.html
4. Authorize with JWT  →  Click "Authorize" → paste "Bearer <token>"
5. Create a record     →  POST /api/records  (Admin only)
6. View dashboard      →  GET /api/records/summary  (All roles)
```

---

## 🚀 Features

### 🔐 Authentication & Security
- JWT-based stateless authentication
- BCrypt password hashing
- Token expiry with 24-hour window
- Stateless session management (no cookies/sessions)

### 👥 Role-Based Access Control
- Three distinct roles: **Viewer**, **Analyst**, **Admin**
- Method-level security using `@PreAuthorize`
- Role enforcement at every endpoint  not just the filter level

### 📁 Financial Records Management
- Full CRUD for financial transactions (income/expense)
- Category, date, type, amount, and notes per record
- Admins see all records globally; Analysts see all records; Viewers see only summaries
- **Soft delete**  records are flagged `is_deleted = true`, never physically removed

### 📊 Dashboard & Analytics
- Total income, total expense, net balance
- Category-wise expense breakdown
- Monthly trends (last 6 months)
- Weekly trends (last 4 weeks)
- Recent activity (last 5 transactions)

### 🔍 Filtering, Search & Pagination
- Filter records by type, category, date range
- Keyword search across category and notes fields
- Paginated responses with configurable page size, sorted by date descending

### 🛡️ Admin Panel
- List all users
- Update any user's role
- Activate or deactivate user accounts

### ⚡ Rate Limiting
- In-memory rate limiter: **10 requests per minute** per user/IP
- Authenticated users tracked by user ID; anonymous by IP address
- Returns HTTP `429 Too Many Requests` with JSON payload on breach

### ✅ Validation & Error Handling
- Input validation via `@Valid` and Jakarta Bean Validation annotations
- Global exception handler for validation errors, business logic errors, and unexpected failures
- Consistent JSON error responses with appropriate HTTP status codes

### 📄 API Documentation
- Swagger UI via SpringDoc OpenAPI 3
- Accessible without authentication at `/swagger-ui/index.html`



## 🧱 System Architecture
```mermaid
flowchart TD
    Client(["🌐 Client / Swagger UI"])

    subgraph Security["🔒 Security Layer"]
        JWTFilter["JwtAuthenticationFilter\n(validates Bearer token)"]
        RateLimit["RateLimitFilter\n(10 req/min per user/IP)"]
    end

    subgraph Controllers["📡 Controller Layer"]
        UC["UserController\n/api/users"]
        RC["FinancialRecordController\n/api/records"]
        AC["AdminUserController\n/api/admin/users"]
    end

    subgraph Services["⚙️ Service Layer"]
        US["UserService"]
        RS["FinancialRecordService"]
        RLS["RateLimiterService"]
    end

    subgraph Repositories["🗄️ Repository Layer"]
        UR["UserRepository"]
        FR["FinancialRecordRepository"]
    end

    DB[("🐘 PostgreSQL\nfinance_db")]

    %% Security Flow
    Client --> JWTFilter
    JWTFilter --> RateLimit
    
    %% Filter calling the Rate Limiter Service (The missing link!)
    RateLimit -.->|checks limit| RLS

    %% Filter passing requests to Controllers (Fixed syntax!)
    RateLimit --> UC
    RateLimit --> RC
    RateLimit --> AC

    %% Controller to Service
    UC --> US
    RC --> RS
    AC --> US

    %% Service to Repository
    US --> UR
    RS --> FR

    %% Repository to Database
    UR --> DB
    FR --> DB
```


## 🗄️ Database Design

```mermaid
erDiagram
    USER {
        bigint id PK
        varchar email UK
        varchar password
        varchar role
        boolean is_active
        timestamp created_at
    }

    FINANCIAL_RECORD {
        bigint id PK
        decimal amount
        varchar type
        varchar category
        date transaction_date
        varchar notes
        boolean is_deleted
        timestamp created_at
        bigint user_id FK
    }

    USER ||--o{ FINANCIAL_RECORD : "creates"
```

**Key Design Decisions:**
- `role` stored as `ENUM STRING` (`VIEWER`, `ANALYST`, `ADMIN`) — readable and queryable
- `is_deleted` flag enables soft delete via `@SQLDelete` + `@SQLRestriction` (Hibernate)
- `user_id` foreign key enforces data ownership at the database level
- `created_at` is immutable (`updatable = false`) — set only on creation

---

## 🔐 Roles & Permissions

| Action | VIEWER | ANALYST | ADMIN |
|---|:---:|:---:|:---:|
| Login / Register | ✅ | ✅ | ✅ |
| View dashboard summary | ✅ | ✅ | ✅ |
| View all financial records | ❌ | ✅ | ✅ |
| Filter & search records | ❌ | ✅ | ✅ |
| Create financial records | ❌ | ❌ | ✅ |
| Update financial records | ❌ | ❌ | ✅ |
| Delete financial records | ❌ | ❌ | ✅ |
| List all users | ❌ | ❌ | ✅ |
| Update user roles | ❌ | ❌ | ✅ |
| Activate / deactivate users | ❌ | ❌ | ✅ |

---

## 📊 API Overview

### 👤 User Endpoints — `/api/users`

| Method | Endpoint | Auth Required | Description |
|---|---|:---:|---|
| `POST` | `/api/users/register` | ❌ | Register a new user |
| `POST` | `/api/users/login` | ❌ | Login and receive JWT token |

### 💸 Financial Record Endpoints — `/api/records`

| Method | Endpoint | Roles | Description |
|---|---|---|---|
| `POST` | `/api/records` | ADMIN | Create a financial record |
| `GET` | `/api/records` | ADMIN, ANALYST | List records with filters & pagination |
| `GET` | `/api/records/summary` | ALL | Dashboard summary |
| `PUT` | `/api/records/{id}` | ADMIN | Update a record |
| `DELETE` | `/api/records/{id}` | ADMIN | Soft delete a record |

**Available Query Parameters for `GET /api/records`:**

| Parameter | Type | Description |
|---|---|---|
| `type` | `INCOME` / `EXPENSE` | Filter by transaction type |
| `category` | `string` | Filter by category (partial match) |
| `startDate` | `YYYY-MM-DD` | Filter from date |
| `endDate` | `YYYY-MM-DD` | Filter to date |
| `keyword` | `string` | Search in category and notes |
| `page` | `int` | Page number (default: 0) |
| `size` | `int` | Page size (default: 10) |

### 🛡️ Admin Endpoints — `/api/admin/users`

| Method | Endpoint | Roles | Description |
|---|---|---|---|
| `GET` | `/api/admin/users` | ADMIN | List all users |
| `PUT` | `/api/admin/users/{id}/role` | ADMIN | Update a user's role |
| `PUT` | `/api/admin/users/{id}/status` | ADMIN | Activate / deactivate a user |

---

## ⚙️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.x |
| Security | Spring Security + JWT (jjwt 0.12.5) |
| Database | PostgreSQL 17 |
| ORM | Spring Data JPA + Hibernate 7 |
| Validation | Jakarta Bean Validation |
| API Docs | SpringDoc OpenAPI 3 (Swagger UI) |
| Testing | JUnit 5 + Mockito |
| Build | Maven |
| Containerization | Docker + Dockerfile included |

---

## 🚀 Setup Instructions

### Prerequisites
- Java 17+
- Maven 3.9+
- PostgreSQL 14+ running locally

### 1. Clone the Repository

```bash
git clone https://github.com/OmkarKathile007/Finance-Data-Processing-and-Access-Control.git
cd finance
```

### 2. Create the PostgreSQL Database IN YOUR LOCAL

```sql
CREATE DATABASE finance_db;
```

### 3. Configure `application.yml`

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/finance_db
    username: postgres
    password: your_password_here

jwt:
  secret: 4A614E645267556B58703273357638792F423F4528482B4D6251655468576D5A
  expiration: 86400000   # 24 hours in ms
```

> ⚠️ The schema is auto-created by Hibernate on first run (`ddl-auto: update`). No manual migration needed.

### 4. Run the Application

```bash
./mvnw spring-boot:run
```

Or build and run the JAR:

```bash
./mvnw clean package -DskipTests
java -jar target/finance-0.0.1-SNAPSHOT.jar
```

### 5. Run with Docker

```bash
docker build -t finance-backend .
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/finance_db \
  -e SPRING_DATASOURCE_PASSWORD=your_password \
  finance-backend
```

### 6. Access the Application

| URL | Description |
|---|---|
| `http://localhost:8080/swagger-ui/index.html` | Swagger UI |
| `http://localhost:8080/v3/api-docs` | OpenAPI JSON |
| `http://localhost:8080/api/users/login` | Login endpoint |

---

## 🔑 Sample Credentials

Register users via the `/api/users/register` endpoint with the following payloads:

**Admin User:**
```json
{
  "email": "admin@finance.com",
  "password": "admin123",
  "role": "ADMIN"
}
```

**Analyst User:**
```json
{
  "email": "analyst@finance.com",
  "password": "analyst123",
  "role": "ANALYST"
}
```

**Viewer User:**
```json
{
  "email": "viewer@finance.com",
  "password": "viewer123",
  "role": "VIEWER"
}
```

---

## 📄 API Documentation

### Using Swagger UI

1. Open `http://localhost:8080/swagger-ui/index.html`
2. Call `POST /api/users/login` with your credentials
3. Copy the `token` value from the response
4. Click the **Authorize 🔒** button at the top right
5. Enter: `Bearer <your_token_here>`
6. Click **Authorize**  all subsequent requests will include your JWT

### Sample Login Request

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@finance.com", "password": "admin123"}'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "admin@finance.com",
  "role": "ADMIN"
}
```

### Sample Authenticated Request

```bash
curl -X GET http://localhost:8080/api/records/summary \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

---

## 🧪 Testing

### Running Tests

```bash
./mvnw test
```

### Test Coverage

| Test Class | Type | Tests | What's Covered |
|---|---|:---:|---|
| `UserServiceImplTest` | Unit | 7 | Registration, role update, status update, duplicate email, not-found cases |
| `FinancialRecordServiceImplTest` | Unit | 13 | CRUD, dashboard totals, admin vs non-admin access, soft delete, keyword search |

### Testing Approach

- **Unit tests** use Mockito to isolate the service layer — no database, no Spring context
- All repository calls are mocked with `@Mock` + `@InjectMocks`
- Tests cover both **happy paths** and **failure/edge cases**
- Entity IDs are set explicitly via `setId()` to simulate persisted state

### Example Test

```java
@Test
void updateRecord_NonAdmin_CannotUpdateOthersRecord() {
    User anotherUser = new User("other@example.com", "hashed", Role.ANALYST);
    anotherUser.setId(99L);
    sampleRecord.setUser(anotherUser);
    when(recordRepository.findById(1L)).thenReturn(Optional.of(sampleRecord));

    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
        () -> recordService.updateRecord(1L, sampleRequest, 2L, Role.ANALYST));

    assertEquals("You do not have permission to modify this record", ex.getMessage());
    verify(recordRepository, never()).save(any(FinancialRecord.class));
}
```

---

## ⚡ Rate Limiting

The system enforces **10 requests per minute** per client using an in-memory sliding window algorithm.

**How it works:**
- Authenticated users → tracked by `USER_{id}`
- Anonymous users → tracked by `IP_{remoteAddr}`
- Implemented as a `OncePerRequestFilter` applied after JWT authentication
- Thread-safe using `ConcurrentHashMap.compute()`

**When limit is exceeded:**

```json
HTTP 429 Too Many Requests

{
  "status": 429,
  "message": "Too many requests. Please try again later."
}
```

> Swagger UI and API docs endpoints are excluded from rate limiting.

---

## 🤔 Assumptions Made

| Area | Assumption |
|---|---|
| Record ownership | Any Admin can create, update, or delete any record regardless of which admin created it |
| Dashboard scope | All roles (VIEWER, ANALYST, ADMIN) see the same global dashboard data — no per-user filtering on summary |
| Soft delete | Deleted records are hidden from all queries via Hibernate `@SQLRestriction` but remain in the database |
| Registration | Any role can be assigned at registration — in production, this would be locked to Admin-only |
| Token invalidation | JWT tokens are stateless; logout is handled client-side (no token blacklist implemented) |
| Rate limit storage | Rate limit data is in-memory and resets on server restart — a production system would use Redis |

---

## 🌟 Future Improvements

| Feature | Description |
|---|---|
| 🔴 Redis Rate Limiting | Replace in-memory map with Redis for distributed, persistent rate limiting |
| 🔑 Refresh Tokens | Add token refresh mechanism to avoid forced re-login after 24 hours |
| 📧 Email Verification | Send verification email on registration before activating accounts |
| 📈 More Analytics | Income-by-category breakdown, monthly income vs expense comparison charts |
| 🔒 Admin-only Registration | Restrict role assignment to ADMIN users only |
| 📦 Liquibase / Flyway | Replace `ddl-auto: update` with proper database migration management |
| 🐳 Docker Compose | Add `docker-compose.yml` to spin up app + PostgreSQL together |
| 🧪 Integration Tests | Add controller-layer integration tests using `@SpringBootTest` + real H2 database |

---

## 🏆 PROJECT FUNCTIONALITY

### 1. 🏗️ Clean Architecture Not Just Functional
Every layer has a single, clear responsibility. Controllers handle HTTP, services handle business logic, repositories handle persistence. DTOs are used at every boundary to prevent entity leakage.

### 2. 🔒 Security Done Right
JWT authentication is implemented from scratch custom filter, custom `UserDetails`, proper stateless session configuration, and BCrypt password hashing. Role enforcement happens at the method level, not just at the URL pattern level.

### 3. 🧠 Thoughtful Data Design
- Soft delete prevents accidental data loss while keeping audit trails intact
- `@SQLDelete` + `@SQLRestriction` handle this transparently at the ORM level  no service-layer `if (isDeleted)` checks scattered everywhere
- BigDecimal (not float/double) for all monetary values — a critical correctness decision for financial systems

### 4. ⚡ Production-Aware Features
Rate limiting, Swagger documentation, Dockerfile, and global exception handling are not afterthoughts — they are integrated as first-class features, reflecting how real backend systems are built.

### 5. 🧪 Meaningful Tests
Tests verify actual business logic, not just that methods were called. Edge cases like "can an analyst modify another user's record?" are explicitly tested because that's what actually matters in a finance system.

### 6. 🤔 Engineering Transparency
Assumptions are documented. Tradeoffs are acknowledged. The README explains _why_ decisions were made, not just _what_ was built  the same standard expected in a professional engineering team.

---

<div align="center">

**Built with ❤️ by Omkar Kathile**

*Finance Backend *

</div>