# Expense Approval Dashboard — Apache Struts 7

> A role-based expense submission and approval web app built with **Apache Struts 7.5.1** on **Java 21**. It uses explicit `struts.xml` mappings, custom interceptors, XML and programmatic validation, CSRF tokens, plain JDBC on PostgreSQL, and real tests.

![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Apache Struts 7.5.1](https://img.shields.io/badge/Apache%20Struts-7.5.1-blue?logo=apache)
![Jakarta EE](https://img.shields.io/badge/Jakarta%20Servlet-6.0-informational)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16%2B-336791?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-multi--stage-2496ED?logo=docker&logoColor=white)
![Tests](https://img.shields.io/badge/tests-56%20passing-brightgreen)

---

## Table of contents
1. [Business problem & users](#1-business-problem--users)
2. [Screenshots](#2-screenshots)
3. [Tech stack](#3-tech-stack)
4. [Architecture](#4-architecture)
5. [Struts implementation details](#5-struts-implementation-details)
6. [Security decisions](#6-security-decisions)
7. [Database schema & seed data](#7-database-schema--seed-data)
8. [Engineering decisions & trade-offs](#8-engineering-decisions--trade-offs)
9. [How to run](#9-how-to-run)
10. [Deployment guide](#10-deployment-guide)
11. [Testing](#11-testing)
12. [Project structure](#12-project-structure)
13. [Roadmap](#13-roadmap)

---

## 1. Business problem & users

Small teams often track expense claims in spreadsheets and email threads. That causes lost receipts, duplicate approvals, no audit trail, and employees who can see each other's claims. This app replaces that with a simple workflow: **submit → review once → audited decision**.

| Role | Sample user | What they can do |
|---|---|---|
| **Employee** | `alice`, `bob` | Sign in and see a personal dashboard (count and total per status). List and filter **their own** expenses. Submit a new expense (title, category, amount, date, description), which is checked against the company policy limits. View details and the audit trail of their own claims. |
| **Manager** | `maria` | See a team dashboard with KPI cards (Pending / Approved / Rejected counts and amounts), a doughnut chart by status, a bar chart by category, and a review queue. Use a filterable, searchable, paginated table of all team expenses. Approve an expense (comment optional) or reject it (comment **required**). See who reviewed what, and when. |

**Business rules enforced on the server**

- An employee can never see or act on another employee's expense. Changing `?id=` in the URL returns **403**.
- An expense can be reviewed **exactly once**. This is enforced in `ExpenseService` *and* by a conditional SQL update (`WHERE status = 'PENDING'`), so two managers clicking at the same moment cannot both win.
- Rejection requires a comment. This is checked in action validation, in the service layer, and by a DB `CHECK` constraint.
- Policy limits: the amount must be greater than $0 with at most 2 decimals, at most $10,000 per claim, and within the category limit (for example, Meals $250). The expense date cannot be in the future and must be within the last 90 days.

---

## 2. Screenshots

Captured from the app running on Jetty 12 + PostgreSQL with the seed data.

| | |
|---|---|
| **Login**<br>![Login](docs/screenshots/01-login.png) | **Employee dashboard**<br>![Employee dashboard](docs/screenshots/02-employee-dashboard.png) |
| **Submit form with validation errors** (XML + `validate()` + policy)<br>![Validation errors](docs/screenshots/03-submit-validation-errors.png) | **After a valid submit** (POST-Redirect-GET + flash message)<br>![Submit success](docs/screenshots/03b-submit-success.png) |
| **Manager dashboard** (KPI cards, Chart.js, review queue)<br>![Manager dashboard](docs/screenshots/04-manager-dashboard.png) | **Expense detail with audit trail** (after approval)<br>![Expense detail with audit](docs/screenshots/05-expense-detail-audit.png) |
| **All team expenses** (filters + pagination)<br>![Team expenses](docs/screenshots/06-team-expenses.png) | **Reject without a comment** (validation on the review action)<br>![Reject requires comment](docs/screenshots/08-reject-requires-comment.png) |
| **Employee opens the manager area → 403** (RoleInterceptor)<br>![403](docs/screenshots/07-forbidden-403.png) | **Second manager session tries to review the same claim** (conditional update)<br>![Already reviewed](docs/screenshots/09-already-reviewed.png) |

---

## 3. Tech stack

| Layer | Technology | Notes |
|---|---|---|
| Language | Java 21 | Records, text blocks, switch expressions |
| Web framework | **Apache Struts 7.5.1** (`struts2-core`) | Explicit `struts.xml`. No Convention plugin, so every mapping is visible |
| Servlet API | Jakarta Servlet 6.0 / JSP 3.1 | Runs on **Jetty 12** (`mvn jetty:run`) or **Tomcat 11** (Docker image) |
| View | JSP + Struts tags (`s:form`, `s:iterator`, `s:property`, `s:token`, `s:url`, `s:fielderror`) | Bootstrap 5.3 + Bootstrap Icons + Chart.js 4 (CDN) |
| Data access | Plain **JDBC** DAO pattern, `PreparedStatement` only | No ORM, so the SQL is easy to read and review |
| Database | PostgreSQL (16 in Docker; also runs on newer versions) | CHECK constraints, FKs, indexes |
| Migrations | Flyway 11 | `V1__create_schema.sql` (schema), `V2__seed_demo_data.sql` (sample data), run at startup |
| Connection pool | HikariCP 6 | Size set by environment variable |
| Password hashing | BCrypt (jBCrypt, cost 10) | Same response time for unknown users (dummy hash check) |
| Logging | Log4j 2.25 (+ SLF4J bridge) | No stack traces shown to users |
| Build | Maven, WAR packaging | `expense-dashboard.war` |
| Tests | JUnit 5, Mockito, AssertJ, `struts2-junit-plugin`, Testcontainers | 56 tests (see [Testing](#11-testing)) |
| Container | Multi-stage Dockerfile (Maven → Tomcat 11 JRE 21), docker-compose (app + Postgres) | Non-root user, `HEALTHCHECK` on `/health` |

---

## 4. Architecture

### Layers

```mermaid
flowchart TB
    subgraph Browser
        UI["JSP pages rendered as HTML<br/>Bootstrap 5 + Chart.js"]
    end

    subgraph Container["Servlet container (Jetty 12 / Tomcat 11)"]
        F["EnvAwareStrutsFilter<br/>(extends StrutsPrepareAndExecuteFilter)"]
        subgraph Struts["Struts 7"]
            I["Interceptor stacks<br/>authentication → role → token → store → defaultStack<br/>(params, conversion, validation, workflow, httpMethod)"]
            A["Actions<br/>web/action/{auth,employee,manager,ops}"]
            R["Results<br/>dispatcher → /WEB-INF/jsp/**, redirectAction, stream"]
        end
        S["Services<br/>ExpenseService · AuthService · ExpensePolicy"]
        D["DAOs (JDBC)<br/>JdbcExpenseDao · JdbcUserDao"]
        L["AppBootstrapListener<br/>HikariCP + Flyway + ServiceRegistry"]
    end

    DB[("PostgreSQL<br/>users · expenses")]

    UI -- "HTTP (GET pages / POST commands)" --> F --> I --> A --> S --> D --> DB
    A --> R --> UI
    L -. "wires at startup" .-> S
    L -. "migrates" .-> DB
```

### Struts request lifecycle (for example, a manager rejecting an expense)

```mermaid
sequenceDiagram
    autonumber
    participant B as Browser
    participant F as StrutsPrepareAndExecuteFilter
    participant M as ActionMapper
    participant AU as AuthenticationInterceptor
    participant RO as RoleInterceptor
    participant TK as TokenInterceptor
    participant P as params (@StrutsParameter + OGNL allowlist)
    participant V as validation + workflow
    participant A as ReviewExpenseAction
    participant S as ExpenseService
    participant D as JdbcExpenseDao
    participant DB as PostgreSQL
    participant J as JSP (Result)

    B->>F: POST /manager/reject (id, comment, token)
    F->>M: getMapping(request)
    M-->>F: namespace=/manager, action=reject, method=reject
    F->>AU: invoke stack (ActionInvocation)
    AU->>AU: SessionUser in session?
    alt not logged in
        AU-->>B: result "login" → redirect /auth/login
    end
    AU->>RO: invocation.invoke()
    RO->>RO: role in allowedRoles=MANAGER?
    alt wrong role
        RO-->>B: result "forbidden" → 403.jsp
    end
    RO->>TK: invoke()
    TK->>TK: token matches session? (one-time use)
    alt missing / replayed token
        TK-->>B: result "invalid.token" → 409 page
    end
    TK->>P: invoke()
    P->>P: set only @StrutsParameter setters (id, comment)
    P->>V: invoke()
    V->>A: validate() + validateReject()
    alt field errors
        V-->>J: result "input" → expense-detail.jsp with errors
    end
    V->>A: reject()
    A->>S: reject(manager, id, comment)
    S->>D: review(id, REJECTED, managerId, comment)
    D->>DB: UPDATE expenses SET ... WHERE id=? AND status='PENDING'
    DB-->>D: 1 row updated (or 0 → already reviewed)
    D-->>S: true / false
    S-->>A: ok / BusinessRuleException
    A-->>F: "success"
    F-->>B: 302 redirectAction expense?id=… (POST-Redirect-GET)
    B->>F: GET /manager/expense?id=…
    F->>J: dispatcher → /WEB-INF/jsp/manager/expense-detail.jsp (value stack → s:property)
    J-->>B: HTML with flash message + audit trail
```

---

## 5. Struts implementation details

| Concept | Where (file) | Why it matters |
|---|---|---|
| Explicit XML configuration: packages, namespaces, `extends`, abstract base package | [`src/main/resources/struts.xml`](src/main/resources/struts.xml) | Every URL → action → result mapping is visible in one file and is easy to review. `app-base` is an abstract package that holds the shared stacks, results and exception mappings |
| **Custom interceptors** | [`AuthenticationInterceptor`](src/main/java/com/spk/expense/web/interceptor/AuthenticationInterceptor.java), [`RoleInterceptor`](src/main/java/com/spk/expense/web/interceptor/RoleInterceptor.java) | Cross-cutting security lives in one place instead of in every action. `RoleInterceptor` is configured per stack with an `allowedRoles` parameter |
| **Custom interceptor stacks** | `publicStack`, `employeeStack`, `managerStack`, `employeeFormStack`, `managerFormStack` in `struts.xml` | Composition: each form stack adds `token`. The order matters (authentication before role, role before token) |
| `token` interceptor (CSRF + double submit) | `struts.xml` (form stacks), `<s:token/>` in [`expense-form.jsp`](src/main/webapp/WEB-INF/jsp/employee/expense-form.jsp) and [`manager/expense-detail.jsp`](src/main/webapp/WEB-INF/jsp/manager/expense-detail.jsp) | A one-time synchronizer token. It blocks cross-site form posts and duplicate submits (the `invalid.token` result is mapped to a 409 page) |
| `@StrutsParameter` (Struts 7 parameter allowlist) | Setters in [`SubmitExpenseAction`](src/main/java/com/spk/expense/web/action/employee/SubmitExpenseAction.java), [`ReviewExpenseAction`](src/main/java/com/spk/expense/web/action/manager/ReviewExpenseAction.java), [`LoginAction`](src/main/java/com/spk/expense/web/action/auth/LoginAction.java), … | With `struts.parameters.requireAnnotations=true`, only annotated setters can be filled from request parameters. This prevents mass assignment (for example, `employeeId=2` or `status=APPROVED` is ignored) |
| HTTP method restriction (`@HttpPost`, `@HttpGetOrPost`) | `LoginAction.execute`, `LogoutAction`, `SubmitExpenseAction.execute`, `ReviewExpenseAction` (class level) | State changes are POST-only. A GET returns the `bad-request` result (400) |
| XML validation (`ActionClass-validation.xml`) | [`SubmitExpenseAction-validation.xml`](src/main/resources/com/spk/expense/web/action/employee/SubmitExpenseAction-validation.xml), [`LoginAction-validation.xml`](src/main/resources/com/spk/expense/web/action/auth/LoginAction-validation.xml) | Declarative rules: `requiredstring`, `stringlength`, `regex`, short-circuit |
| Programmatic validation (`validate()`, `validate<Method>()`) | `SubmitExpenseAction.validate()`, `ReviewExpenseAction.validate()` + `validateReject()` | Rules that need code or a service (policy limits per category, future dates, "a reject needs a comment") |
| Type conversion errors | `amount` as `BigDecimal` + `invalid.fieldvalue.amount` in [`messages.properties`](src/main/resources/messages.properties) | `conversionError` turns "abc" into a friendly field error instead of a crash |
| `workflow` interceptor + `input` result | `expense-submit`, `approve`, `reject` mappings | If there are field or action errors, the action method is never called and the user goes back to the form with their values |
| POST-Redirect-GET + `store` interceptor (flash messages) | `publicStack` (`store` in `AUTOMATIC` mode), `redirectAction` results | Refreshing the page never re-submits. Action messages survive the redirect |
| Global results and global exception mappings | `<global-results>`, `<global-exception-mappings>` in `struts.xml` | `AccessDeniedException` → 403, `NotFoundException` → 404, anything else → a friendly 500 page with no stack trace |
| Result types: `dispatcher`, `redirectAction` (with OGNL params), `stream` | `struts.xml`, [`HealthAction`](src/main/java/com/spk/expense/web/action/ops/HealthAction.java) | `/health` streams JSON (200/503) for load balancers without needing a JSP |
| Multiple methods per action class (`method="approve"` / `method="reject"`) | `ReviewExpenseAction` | One class holds two commands, each with its own validation (`validateReject`). DMI stays **disabled** |
| `SessionAware` (Struts 7 `withSession`) | [`BaseAction`](src/main/java/com/spk/expense/web/BaseAction.java) | The session is injected, so actions stay testable without the Servlet API |
| Session fixation protection | `LoginAction.execute()` → `SessionMap.invalidate()` before storing the user | A new session ID after login |
| Value stack + OGNL in JSP | JSPs: `<s:property value="expense.amountDisplay"/>`, `<s:iterator value="page.items">`, `<s:if test="currentUser.manager">` | The action is on top of the value stack, so JSPs read getters directly with automatic HTML escaping |
| OGNL **allowlist kept on** | `struts.allowlist.enable=true` + `struts.allowlist.packageNames=com.spk.expense.model` | OGNL can only call methods on known classes. This is the opposite of the "turn it off to make it work" anti-pattern |
| i18n resource bundle | `messages.properties`, `struts.custom.i18n.resources` | Validation messages are kept out of code |
| Customising the dispatcher filter | [`EnvAwareStrutsFilter`](src/main/java/com/spk/expense/config/EnvAwareStrutsFilter.java) | Sets `struts.devMode` from an env var, so it can never be accidentally on in production |
| Struts action testing | [`StrutsActionFlowTest`](src/test/java/com/spk/expense/web/StrutsActionFlowTest.java) (`StrutsJUnit4TestCase`) | Runs **real** `struts.xml` mappings and interceptor stacks in-process (token, validation, `@StrutsParameter`, 403, 400) |

---

## 6. Security decisions

| Risk | Decision | Where |
|---|---|---|
| Mass assignment / parameter tampering | `struts.parameters.requireAnnotations=true`. Only `@StrutsParameter` setters are bound. Ownership (`employeeId`) and `status` are **never** taken from the request | Actions, `struts.xml` |
| OGNL injection (the root cause of famous Struts CVEs) | The OGNL **allowlist stays on**. DMI is disabled. There is no `%{}` evaluation of user input. `devMode=false` by default | `struts.xml`, `EnvAwareStrutsFilter` |
| Broken access control / IDOR | `RoleInterceptor` per namespace, **plus** ownership checks in `ExpenseService.getForEmployee()`, **plus** `listForEmployee()` forcing `employeeId = currentUser` | Interceptors, service |
| CSRF / double submit | Struts `token` interceptor on every state-changing form, a `SameSite=Lax` + `HttpOnly` session cookie, and the button is disabled after the first click | `struts.xml`, `web.xml`, `app.js` |
| Unsafe HTTP methods | `@HttpPost` on login, logout, submit, approve and reject. Logout is a POST form, not a link | Actions |
| Password storage | BCrypt hashes only. A dummy-hash comparison for unknown usernames keeps response time uniform. The same generic "Invalid username or password" message is shown in both cases | `AuthService` |
| Session fixation | The session is invalidated and recreated on login. Timeout is 30 min. Tracking mode is cookie-only (no `;jsessionid` in URLs) | `LoginAction`, `web.xml` |
| SQL injection | Only `PreparedStatement`. Dynamic filters are built from **fixed** SQL fragments. `LIKE` wildcards are escaped | `JdbcExpenseDao` |
| XSS | `<s:property>` escapes HTML by default. Chart data is a JSON block (`type="application/json"`) built only from enum labels and numbers, never from user input | JSPs, `ManagerDashboardAction` |
| Direct JSP access | All JSPs are under `/WEB-INF/jsp`, so they can only be reached through an action | `webapp/WEB-INF` |
| Information leakage | Friendly 400/403/404/409/500 pages. Exceptions are logged on the server and never shown. Static fallbacks in `web.xml` | `struts.xml`, `web.xml` |
| Secrets | DB URL, user and password come from **environment variables**. `.env` is git-ignored. docker-compose refuses to start without `DB_PASSWORD` | `AppConfig`, `.env.example`, `docker-compose.yml` |
| Data integrity | DB `CHECK` constraints mirror the business rules (amount range, review consistency, reject ⇒ comment) | `V1__create_schema.sql` |
| Container | Non-root user in the runtime image. The healthcheck uses `/health` | `Dockerfile` |

---

## 7. Database schema & seed data

```mermaid
erDiagram
    USERS ||--o{ EXPENSES : "submits (employee_id)"
    USERS ||--o{ EXPENSES : "reviews (reviewed_by)"

    USERS {
        bigserial id PK
        varchar username UK
        varchar password_hash "BCrypt"
        varchar full_name
        varchar email UK
        varchar role "EMPLOYEE | MANAGER"
        timestamptz created_at
    }
    EXPENSES {
        bigserial id PK
        bigint employee_id FK
        varchar title
        varchar category "TRAVEL, LODGING, MEALS, ..."
        numeric amount "0 < amount <= 10000"
        date expense_date
        varchar description
        varchar status "PENDING | APPROVED | REJECTED"
        timestamptz submitted_at
        bigint reviewed_by FK "audit"
        timestamptz reviewed_at "audit"
        varchar review_comment "required when REJECTED"
    }
```

- **`users`**: application users with a role and a BCrypt `password_hash`.
- **`expenses`**: one row per claim, plus the review audit columns (`reviewed_by`, `reviewed_at`, `review_comment`). The constraint `chk_review_consistency` guarantees that a pending row has no reviewer and a reviewed row always has one. `chk_reject_has_comment` enforces the comment rule at the DB level.
- Indexes: `(employee_id, status)` for employee dashboards and `(status, submitted_at DESC)` for the manager queue.
- Migrations run automatically at startup with Flyway (`DB_MIGRATE=false` turns this off).

**Seed data** (`V2__seed_demo_data.sql`). Dates are relative to `CURRENT_DATE`, so the sample data always looks recent:

| User | Name | Role | Password |
|---|---|---|---|
| `alice` | Alice Johnson | EMPLOYEE | `Alice@2026` |
| `bob` | Bob Martinez | EMPLOYEE | `Bob@2026` |
| `maria` | Maria Chen | MANAGER | `Maria@2026` |

The seed also contains 11 expenses: 5 pending, 4 approved and 2 rejected, spread across all categories, with review comments and audit data.

---

## 8. Engineering decisions & trade-offs

| Decision | Why | Trade-off |
|---|---|---|
| **Plain JDBC DAO** instead of JPA/Hibernate | The SQL is visible and easy to review. It makes the conditional update and the aggregate queries obvious, with no hidden N+1 queries or lazy-loading surprises | More boilerplate (row mapping). For a larger domain I would use jOOQ, Spring JDBC, or JPA for CRUD |
| **Explicit `struts.xml`** instead of the Convention plugin or annotations | Anyone reading the code can see every route, stack and result in one file. Interceptor order is explicit | A longer XML file. Convention is less code but more "magic" |
| **Plain action properties** instead of `ModelDriven` | Works cleanly with the `@StrutsParameter` allowlist. The action decides exactly which fields are bindable, and then builds a `NewExpenseRequest` record | A few more getters and setters |
| **Server-rendered JSP** instead of an SPA | This is what most real Struts code bases look like. There is no API layer to secure separately, the token interceptor works naturally, and the app is fast to build | Less interactive. The next step would be to expose JSON actions (or migrate to Spring Boot REST) for a React front end |
| **Conditional update** (`WHERE id=? AND status='PENDING'`) for "review once" | It is atomic in the DB, so it is race-free without locks or `SELECT … FOR UPDATE`. A result of 0 rows becomes a friendly "already approved by Maria Chen" message | It needs a follow-up read to explain *who* won. That is fine for this volume |
| Rules in **three layers** (validation → service → DB constraint) | Validation gives good UX. The service is the source of truth for business rules. The DB is the last line of defence | Some duplication, kept small through `ExpensePolicy` |
| Small `ServiceRegistry` instead of a DI container | Keeps the focus on Struts. Struts' own container is used for interceptors and actions, and services are wired once in a `ServletContextListener` | Manual wiring. With a larger app I would add the Struts Spring plugin or move to Spring Boot |
| Flyway migrations at startup | A new environment works with zero manual steps | In production with many replicas, migrations should run as a separate deploy step (`DB_MIGRATE=false` is supported) |
| `java.time.Clock` injected into the service | "Not in the future / within 90 days" can be tested deterministically | — |
| Money as `BigDecimal` with `NUMERIC(10,2)` | No floating-point rounding bugs | — |

---

## 9. How to run

### Get the code

```bash
git clone https://github.com/prasannaSPK/struts-expense-approval-dashboard.git
cd struts-expense-approval-dashboard
```

### Option A: Docker Compose (app + PostgreSQL)

```bash
cp .env.example .env            # then set DB_PASSWORD to any local value
docker compose up --build       # app on http://localhost:8080
```

### Option B: Local Maven + Jetty 12

Prerequisites: JDK 21, Maven 3.9+, and a running PostgreSQL.

```bash
# 1. Create a database and user (one time)
psql -U postgres -c "CREATE USER expense WITH PASSWORD 'change-me-local-only';"
psql -U postgres -c "CREATE DATABASE expense_db OWNER expense;"

# 2. Run (Flyway creates the schema and seed data on startup)
export DB_URL=jdbc:postgresql://localhost:5432/expense_db
export DB_USER=expense
export DB_PASSWORD=change-me-local-only
mvn jetty:run                    # http://localhost:8080
```

Or build the WAR (`mvn package` → `target/expense-dashboard.war`) and deploy it to **Tomcat 10.1+ / 11** (it needs Jakarta Servlet 6).

### Environment variables

| Variable | Required | Default | Purpose |
|---|---|---|---|
| `DB_URL` | yes | — | JDBC URL, for example `jdbc:postgresql://host:5432/expense_db` |
| `DB_USER` | yes | — | DB user |
| `DB_PASSWORD` | yes | — | DB password (never committed) |
| `DB_POOL_SIZE` | no | `10` | HikariCP maximum pool size |
| `DB_MIGRATE` | no | `true` | Run Flyway migrations on startup |
| `STRUTS_DEV_MODE` | no | `false` | Struts dev mode. **Never** enable it outside your laptop |

All of them can also be passed as JVM system properties (`-DDB_URL=…`).

### Sample users

| Username | Password | Role |
|---|---|---|
| `alice` | `Alice@2026` | Employee |
| `bob` | `Bob@2026` | Employee |
| `maria` | `Maria@2026` | Manager |

### Health check

```bash
curl http://localhost:8080/health      # {"status":"UP","database":"UP"}  (503 if the DB is down)
```

### Running tests

```bash
mvn test                               # unit + Struts action tests; DAO tests use Testcontainers if Docker exists, else they are skipped

# DAO integration tests against an existing, THROWAWAY PostgreSQL database (its schema is cleaned):
TEST_DB_URL=jdbc:postgresql://localhost:5432/expense_test \
TEST_DB_USER=expense TEST_DB_PASSWORD=change-me-local-only mvn test
```

---

## 10. Deployment guide

The app is a standard container listening on port **8080**, with a health endpoint at **`/health`**. It needs one PostgreSQL database.

### 1. Build and push the image

```bash
docker build -t expense-dashboard:1.0.0 .
# AWS ECR example
aws ecr create-repository --repository-name expense-dashboard
aws ecr get-login-password | docker login --username AWS --password-stdin <acct>.dkr.ecr.<region>.amazonaws.com
docker tag expense-dashboard:1.0.0 <acct>.dkr.ecr.<region>.amazonaws.com/expense-dashboard:1.0.0
docker push <acct>.dkr.ecr.<region>.amazonaws.com/expense-dashboard:1.0.0
```

### 2a. AWS: App Runner (simplest) or ECS Fargate + RDS

1. Create an **RDS for PostgreSQL** instance (db.t4g.micro is enough) in private subnets and create the database `expense_db`.
2. Store `DB_PASSWORD` in **AWS Secrets Manager** (or SSM Parameter Store).
3. **App Runner:** create a service from the ECR image, port `8080`, health check path `/health`. Add a VPC connector so it can reach RDS. Set `DB_URL`, `DB_USER`, `DB_POOL_SIZE` as env vars, and reference `DB_PASSWORD` from Secrets Manager.
4. **ECS Fargate alternative:** a task definition with the same env vars and secrets, behind an ALB whose target group health check is `/health`. Run 2+ tasks in different AZs. The RDS security group only allows the ECS task security group.
5. With several replicas, set `DB_MIGRATE=false` on the service and run migrations as a one-off task (or keep `true`; Flyway uses a DB lock).

### 2b. Render / Railway

1. Create a managed **PostgreSQL** instance on the platform.
2. Create a **Web Service from the Dockerfile** (connect the GitHub repo). Port `8080`, health check path `/health`.
3. Set env vars: `DB_URL=jdbc:postgresql://<host>:5432/<db>` (note the `jdbc:` prefix. These platforms often give a `postgres://` URL, so convert it), `DB_USER`, `DB_PASSWORD`.

### Production checklist

- **Replace the seeded sample users and passwords** (for example with a migration) before exposing the app publicly.
- Serve over HTTPS (App Runner/ALB/Render terminate TLS) and add `<secure>true</secure>` to the session cookie config in `web.xml`.
- Keep `STRUTS_DEV_MODE=false`. Subscribe to the [Struts security bulletins](https://cwiki.apache.org/confluence/display/WW/Security+Bulletins) and keep `struts2.version` current (Dependabot or Renovate).
- Pin the image by digest and scan it (ECR scan / Trivy).

---

## 11. Testing

**56 tests, 0 failures**, with `mvn test` against a real local PostgreSQL via `TEST_DB_URL`. Without a database or Docker, 48 tests run and the DAO class is skipped.

| Test class | Type | What it proves |
|---|---|---|
| `ExpenseServiceTest` (nested: Review / Ownership / Submission) | Unit (JUnit 5 + Mockito) | Review-once handling, manager-only review, reject needs a comment, ownership → `AccessDeniedException`, the employee list is forced to their own ID |
| `ExpensePolicyTest` | Unit (parameterized) | Category limits, max claim, decimals, future / older-than-90-days dates |
| `AuthServiceTest` | Unit | BCrypt verification, wrong password, unknown user, blank input, hash never exposed in the session user |
| `SecurityInterceptorsTest` | Unit (mocked `ActionInvocation`) | `login` / `forbidden` short-circuits, `allowedRoles` parsing, fails closed without a user |
| `StrutsActionFlowTest` | Struts integration (`StrutsJUnit4TestCase`, real `struts.xml`) | 10 end-to-end action flows through real interceptor stacks: auth redirect, 403, missing token, XML + programmatic validation, conversion error, valid submit redirect, `@StrutsParameter` blocking an unannotated param, reject without a comment, approve redirect, GET → 400 |
| `JdbcExpenseDaoIntegrationTest` | DB integration (real PostgreSQL) | Seeded BCrypt users, insert/find, conditional update (only the first review wins), DB constraints (reject needs a comment, amount limit), filters + search, pagination, dashboard aggregates |

**DAO test database choice:** these tests use a **real PostgreSQL**, not H2. They look for `TEST_DB_URL` first, then fall back to **Testcontainers** when Docker is available, and otherwise skip themselves.

**Manual end-to-end checks performed** (curl + a real browser on the running app): login/logout, invalid then valid submit, replayed token → 409, URL tampering → 403/404, manager approve/reject, reject without a comment, a double review → friendly message, the health endpoint, and direct JSP access → 404.


---

## 12. Project structure

```
struts-expense-approval-dashboard/
├── pom.xml                         # Struts 7.5.1, Jakarta 6, Jetty 12 plugin, test deps
├── Dockerfile                      # multi-stage: Maven build → Tomcat 11 / JRE 21 (non-root)
├── docker-compose.yml              # app + postgres:16
├── .env.example                    # env var template (copy to .env)
├── docs/screenshots/               # screenshots used in this README
└── src
    ├── main
    │   ├── java/com/spk/expense
    │   │   ├── config/             # AppConfig (env), DataSourceFactory (Hikari), AppBootstrapListener (Flyway),
    │   │   │                       # ServiceRegistry, EnvAwareStrutsFilter
    │   │   ├── model/              # User, SessionUser, Expense, ExpenseStatus, ExpenseCategory, Money, ...
    │   │   ├── dao/                # ExpenseDao / UserDao + JDBC implementations
    │   │   ├── service/            # ExpenseService, AuthService, ExpensePolicy, domain exceptions
    │   │   └── web
    │   │       ├── BaseAction.java
    │   │       ├── interceptor/    # AuthenticationInterceptor, RoleInterceptor
    │   │       └── action
    │   │           ├── auth/       # LoginAction, LogoutAction
    │   │           ├── employee/   # EmployeeDashboard, MyExpenses, SubmitExpense, EmployeeExpenseDetail
    │   │           ├── manager/    # ManagerDashboard, TeamExpenses, ManagerExpenseDetail, ReviewExpense
    │   │           └── ops/        # HealthAction, HomeAction
    │   ├── resources
    │   │   ├── struts.xml          # ← start reading here
    │   │   ├── messages.properties
    │   │   ├── log4j2.xml
    │   │   ├── com/spk/expense/web/action/**/*-validation.xml
    │   │   └── db/migration/       # V1 schema, V2 seed data
    │   └── webapp
    │       ├── assets/             # app.css, app.js
    │       └── WEB-INF
    │           ├── web.xml
    │           ├── jsp/{auth,employee,manager,common,error}/
    │           └── static-errors/  # container-level fallback pages
    └── test/java/com/spk/expense
        ├── service/                # ExpenseServiceTest, ExpensePolicyTest, AuthServiceTest
        ├── web/                    # StrutsActionFlowTest, interceptor/SecurityInterceptorsTest
        └── dao/                    # JdbcExpenseDaoIntegrationTest
```

---

## 13. Roadmap

- No receipt upload yet. The next step is the Struts 7 action-based file upload (`UploadedFilesAware`) with size and type limits and S3 storage.
- Single manager and single team. Next: teams/departments, manager → team mapping, and approval thresholds (a second approver above $X).
- Users are seeded, so there is no registration or password reset. In a real company: SSO (OIDC/SAML) through a filter or Spring Security.
- No email or Slack notifications on approve/reject.
- No login rate limiting or account lockout. I'd add it in `AuthService` or at the gateway.
- Only an English locale (the i18n bundle is in place for more).
- Basic accessibility. A full WCAG audit is a next step.
- CSV export and date-range filters for the finance team.
- Observability: structured JSON logs, a request-ID interceptor, and Micrometer metrics.
