# Expense Tracker

## 1. Topic and purpose
A small web app for a student to record daily expenses and see **how much was spent per category**.
User: a student tracking pocket money. Data: fictional expenses and categories.

## 2. Team and contributions
| Member | Role | Practical contribution |
|---|---|---|
| Student 1 | Frontend | `static/` (HTML, CSS, JS), forms, table, error messages, fetch calls |
| Student 2 | Backend / API | controllers, services, DTOs, validation, exception handler |
| Student 3 | Database / integration | entities, JPA repositories, PostgreSQL setup, persistence check |
| Student 4 | Visualization / testing | summary query, Chart.js chart, Postman/curl tests, README |

> Replace with real names and what each person actually did.

## 3. Prerequisites
- JDK 17, PostgreSQL 14+ (or Docker), Git
- Gradle wrapper must be in the repo (generate once with `gradle wrapper` if missing)

## 4. PostgreSQL setup
```sql
CREATE DATABASE expense_tracker;
CREATE USER expense_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE expense_tracker TO expense_user;
\c expense_tracker
GRANT ALL ON SCHEMA public TO expense_user;
```
Or with Docker: copy `.env.example` to `.env`, edit the password, then
`docker compose --env-file .env up -d` (data is kept in the `pgdata` volume).

**Environment variables:** `DB_URL` (optional), `DB_USER`, `DB_PASSWORD`. Never commit real values.

## 5. Run
```bash
# Linux/macOS
export DB_USER=expense_user DB_PASSWORD=your_password
./gradlew bootRun

# Windows PowerShell
$env:DB_USER="expense_user"; $env:DB_PASSWORD="your_password"
.\gradlew.bat bootRun
```
Open http://localhost:8080

## 6. Data model
- `categories(id PK, name UNIQUE)`
- `expenses(id PK, title, amount, date, category_id FK -> categories.id)`

One category has many expenses (`@ManyToOne` on `Expense.category`). The primary key identifies a row;
the foreign key `category_id` links an expense to its category and stops it pointing to a missing one.

## 7. Endpoints
| Method | URL | Description | Status |
|---|---|---|---|
| GET | /api/expenses | list expenses | 200 |
| GET | /api/expenses/{id} | one expense | 200 / 404 |
| POST | /api/expenses | create | 201 / 400 |
| PUT | /api/expenses/{id} | update | 200 / 400 / 404 |
| DELETE | /api/expenses/{id} | delete | 204 / 404 |
| GET | /api/categories | list categories | 200 |
| POST | /api/categories | create category | 201 / 400 / 409 |
| DELETE | /api/categories/{id} | delete (409 if in use) | 204 / 404 / 409 |
| GET | /api/summary/by-category | total per category | 200 |

Sample request:
```bash
curl -X POST http://localhost:8080/api/expenses -H "Content-Type: application/json" \
  -d '{"title":"Lunch","amount":2500.50,"date":"2026-11-28","categoryId":1}'
```
Sample error (400):
```json
{"status":400,"error":"Bad Request","message":"Validation failed","fieldErrors":{"amount":"Amount must be greater than 0"}}
```

## 8. Visualization
The bar chart calls `GET /api/summary/by-category`. The server runs `SUM(amount) GROUP BY category`
and the frontend draws one bar per category. The header shows the grand total of all expenses.

## 9. Validation and security
Server-side Bean Validation (`@NotBlank`, `@Positive`, `@PastOrPresent`, ...), JSON error responses,
no secrets in the repo (environment variables), frontend inserts data with `textContent` (no HTML injection).
No login in this version.

## 10. Sources and permitted assistance
Spring Boot and Chart.js documentation. Lab code reused: _list it_. AI assistance: _describe what the
instructor allows and what you used it for_. Every member must be able to explain all code they submit.
