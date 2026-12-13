# Interview Cheat Sheet: Expense Approval Dashboard (Apache Struts 7.5.1)

**30-second pitch:** "This is a role-based expense approval app on **Struts 7.5.1 / Java 21 / Jakarta Servlet 6 / JDBC / PostgreSQL**. Employees submit claims that are validated against policy limits. Managers approve or reject them exactly once, with a full audit trail. I used explicit `struts.xml`, custom auth and role interceptors, the token interceptor, XML + `validate()` validation, and Struts 7's `@StrutsParameter` with the OGNL allowlist kept on. It has 56 tests, including Struts action tests and PostgreSQL DAO tests."

**Demo logins:** `alice / Alice@2026` (employee) · `maria / Maria@2026` (manager) · `http://localhost:8080`

## Files to open (in this order)
1. `src/main/resources/struts.xml`: packages per namespace, custom stacks (`employeeFormStack` = auth → role → **token** → store → defaultStack), global results and exception mappings.
2. `web/interceptor/RoleInterceptor.java`: `allowedRoles` param, returns the `forbidden` result, fails closed.
3. `web/action/manager/ReviewExpenseAction.java`: `@HttpPost`, `method="approve|reject"`, `validateReject()`, catches `BusinessRuleException`.
4. `SubmitExpenseAction-validation.xml` + `SubmitExpenseAction.validate()`: declarative rules plus policy rules.
5. `service/ExpenseService.java` → `dao/JdbcExpenseDao.review()`: `UPDATE … WHERE id=? AND status='PENDING'`.
6. `test/.../web/StrutsActionFlowTest.java`: the real `struts.xml` executed in-process.

## Talking points
| Topic | One-liner |
|---|---|
| Lifecycle | Filter → ActionMapper → ActionProxy/ActionInvocation → interceptors (recursive `invoke()`) → action → result code → Result (JSP / redirect / stream) → interceptors unwind |
| Interceptor vs filter | Filters are container-level and know nothing about actions. Interceptors see the action, annotations, value stack and result codes, and can short-circuit with a result |
| Value stack / OGNL | The action sits on top of the stack and tags read getters through OGNL. Keep the **allowlist ON**, DMI off, devMode off, and never evaluate user input |
| Validation | XML (declarative) + `validate()` / `validate<Method>()` (code) + conversion errors. `workflow` returns `input`. The service re-checks, and DB CHECK constraints are the last line of defence |
| Double submit / CSRF | `token` interceptor + `<s:token/>` (one-time) → 409 page. POST-Redirect-GET, `@HttpPost`, SameSite cookie, button disabled after click |
| Concurrency | The conditional update is atomic: 1 row means you won, 0 rows means "already approved by Maria Chen". No locks, no lost update |
| Authorization | RoleInterceptor per namespace + ownership check in the service + lists forced to `currentUser`. IDOR → 403 |
| Struts 6 → 7 | Java 17+, `jakarta.*`, xwork merged into `org.apache.struts2.*`, `@StrutsParameter` required, OGNL allowlist on by default, `withSession` |
| CVE awareness | S2-045 / CVE-2017-5638 (Equifax, OGNL via Content-Type), S2-066 / CVE-2023-50164 and S2-067 / CVE-2024-53677 (file upload). Stay on current GA, follow the bulletins, use Dependabot, keep the safe defaults |
| JDBC vs JPA | Transparent SQL for an atomic update and aggregates, PreparedStatements only, HikariCP. I'd use JPA for big CRUD domains |
| Spring Boot migration | Services and DAOs move unchanged. Actions → `@Controller`, interceptors → Spring Security, token → CSRF, XML validation → Bean Validation, global exceptions → `@ControllerAdvice`. Strangler pattern, one namespace at a time |
| Testing | Mockito service tests (fixed `Clock`) · interceptor unit tests · `StrutsJUnit4TestCase` flows (token, 403, 400, `@StrutsParameter`) · DAO on real PostgreSQL (Testcontainers / `TEST_DB_URL`) · GitHub Actions |

## Live demo moves (5 min)
1. alice → submit Meals $480 with a future date → field errors (XML + policy).
2. Fix it → PRG + flash message. Refresh → no duplicate.
3. `/employee/expense?id=7` → 403. `/manager/dashboard` → 403.
4. maria → KPI cards and charts → reject without a comment → error → approve with a comment → audit trail.
5. Open the same claim in a second session and approve → "already approved…" (conditional update).
6. Show `struts.xml` → interceptor → action → service → DAO → test.

## Honest limits (say them before they ask)
Synthetic data and seeded users (no SSO or password reset), no receipt upload yet (next: Struts 7 `UploadedFilesAware` + S3), a single team and approval level, no rate limiting. The Docker files were written but not run in the original build environment (CI builds the image on GitHub Actions).
