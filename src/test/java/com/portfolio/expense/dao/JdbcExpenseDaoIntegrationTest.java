package com.portfolio.expense.dao;

import com.portfolio.expense.config.DataSourceFactory;
import com.portfolio.expense.model.Expense;
import com.portfolio.expense.model.ExpenseCategory;
import com.portfolio.expense.model.ExpenseFilter;
import com.portfolio.expense.model.ExpenseStatus;
import com.portfolio.expense.model.StatusSummary;
import com.portfolio.expense.model.User;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * DAO integration test against a REAL PostgreSQL (same Flyway migrations as production).
 * Database selection:
 * <ol>
 *   <li>TEST_DB_URL / TEST_DB_USER / TEST_DB_PASSWORD env vars (used in CI via a postgres service container
 *       and on machines without Docker) - the schema is cleaned and re-migrated, so never point it at real data;</li>
 *   <li>otherwise Testcontainers (postgres:16-alpine) when Docker is available;</li>
 *   <li>otherwise the test is skipped (reported as skipped, not passed).</li>
 * </ol>
 */
class JdbcExpenseDaoIntegrationTest {

    private static PostgreSQLContainer<?> container;
    private static HikariDataSource dataSource;
    private static Flyway flyway;

    private JdbcExpenseDao dao;
    private long aliceId;
    private long bobId;
    private long mariaId;

    @BeforeAll
    static void startDatabase() {
        String url = System.getenv("TEST_DB_URL");
        String user = System.getenv().getOrDefault("TEST_DB_USER", "expense");
        String password = System.getenv().getOrDefault("TEST_DB_PASSWORD", "");
        if (url == null || url.isBlank()) {
            assumeTrue(isDockerAvailable(), "No TEST_DB_URL and no Docker - skipping DAO integration test");
            container = new PostgreSQLContainer<>("postgres:16-alpine");
            container.start();
            url = container.getJdbcUrl();
            user = container.getUsername();
            password = container.getPassword();
        }
        dataSource = DataSourceFactory.create(url, user, password, 4);
        flyway = Flyway.configure().dataSource(dataSource).cleanDisabled(false).load();
    }

    private static boolean isDockerAvailable() {
        try {
            return DockerClientFactory.instance().isDockerAvailable();
        } catch (Throwable t) {
            return false;
        }
    }

    @AfterAll
    static void stopDatabase() {
        if (dataSource != null) {
            dataSource.close();
        }
        if (container != null) {
            container.stop();
        }
    }

    @BeforeEach
    void resetSchema() {
        flyway.clean();
        flyway.migrate();          // V1 schema + V2 seed data
        dao = new JdbcExpenseDao(dataSource);
        JdbcUserDao users = new JdbcUserDao(dataSource);
        aliceId = users.findByUsername("alice").map(User::getId).orElseThrow();
        bobId = users.findByUsername("bob").map(User::getId).orElseThrow();
        mariaId = users.findByUsername("maria").map(User::getId).orElseThrow();
    }

    private long insertPending(long employeeId, String title, ExpenseCategory category, String amount) {
        Expense e = new Expense();
        e.setEmployeeId(employeeId);
        e.setTitle(title);
        e.setCategory(category);
        e.setAmount(new BigDecimal(amount));
        e.setExpenseDate(LocalDate.now().minusDays(1));
        e.setDescription("integration test");
        return dao.insert(e);
    }

    @Test
    void seededUsersHaveBcryptPasswords() {
        User alice = new JdbcUserDao(dataSource).findByUsername("alice").orElseThrow();
        assertThat(BCrypt.checkpw("Alice@2026", alice.getPasswordHash())).isTrue();
        assertThat(new JdbcUserDao(dataSource).findByUsername("nobody")).isEmpty();
    }

    @Test
    void insertAndFindById() {
        long id = insertPending(aliceId, "Parking at client site", ExpenseCategory.TRAVEL, "18.50");

        Expense e = dao.findById(id).orElseThrow();
        assertThat(e.getStatus()).isEqualTo(ExpenseStatus.PENDING);
        assertThat(e.getEmployeeName()).isEqualTo("Alice Johnson");
        assertThat(e.getAmount()).isEqualByComparingTo("18.50");
        assertThat(e.getReviewedById()).isNull();
        assertThat(e.getSubmittedAt()).isNotNull();
    }

    @Test
    void reviewIsConditionalAndHappensOnlyOnce() {
        long id = insertPending(bobId, "Team offsite snacks", ExpenseCategory.MEALS, "42.00");

        assertThat(dao.review(id, ExpenseStatus.APPROVED, mariaId, "ok")).isTrue();
        // Second attempt (double click / second manager / replay) touches 0 rows.
        assertThat(dao.review(id, ExpenseStatus.REJECTED, mariaId, "too late")).isFalse();

        Expense e = dao.findById(id).orElseThrow();
        assertThat(e.getStatus()).isEqualTo(ExpenseStatus.APPROVED);
        assertThat(e.getReviewedByName()).isEqualTo("Maria Chen");
        assertThat(e.getReviewedAt()).isNotNull();
        assertThat(e.getReviewComment()).isEqualTo("ok");
    }

    @Test
    void databaseRejectsRejectionWithoutComment() {
        long id = insertPending(bobId, "Mystery charge", ExpenseCategory.OTHER, "10.00");
        assertThatThrownBy(() -> dao.review(id, ExpenseStatus.REJECTED, mariaId, null))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    void filtersByEmployeeStatusCategoryAndSearch() {
        List<Expense> alicePending = dao.find(new ExpenseFilter().employeeId(aliceId).status(ExpenseStatus.PENDING));
        assertThat(alicePending).isNotEmpty().allMatch(e -> e.getEmployeeId() == aliceId && e.isPending());

        assertThat(dao.find(new ExpenseFilter().category(ExpenseCategory.TRAINING)))
                .isNotEmpty().allMatch(e -> e.getCategory() == ExpenseCategory.TRAINING);

        assertThat(dao.find(new ExpenseFilter().search("bob")))
                .isNotEmpty().allMatch(e -> e.getEmployeeName().equals("Bob Martinez"));

        // LIKE wildcards in user input are escaped, not interpreted
        assertThat(dao.count(new ExpenseFilter().search("%"))).isZero();
    }

    @Test
    void paginationAndCountsAgree() {
        long total = dao.count(new ExpenseFilter());
        assertThat(total).isEqualTo(11);   // V2 seed
        assertThat(dao.find(new ExpenseFilter().pageSize(5).page(1))).hasSize(5);
        assertThat(dao.find(new ExpenseFilter().pageSize(5).page(3))).hasSize(1);
    }

    @Test
    void summariesMatchRows() {
        List<StatusSummary> summary = dao.summarizeByStatus(null);
        long sum = summary.stream().mapToLong(StatusSummary::getCount).sum();
        assertThat(sum).isEqualTo(dao.count(new ExpenseFilter()));

        long aliceCount = dao.summarizeByStatus(aliceId).stream().mapToLong(StatusSummary::getCount).sum();
        assertThat(aliceCount).isEqualTo(dao.count(new ExpenseFilter().employeeId(aliceId)));
        assertThat(dao.summarizeByCategory(bobId)).isNotEmpty();
    }

    @Test
    void schemaEnforcesAmountLimit() throws SQLException {
        try (Connection c = dataSource.getConnection(); Statement st = c.createStatement()) {
            assertThatThrownBy(() -> st.executeUpdate(
                    "INSERT INTO expenses (employee_id, title, category, amount, expense_date) VALUES ("
                            + aliceId + ", 'Too big', 'OTHER', 10000.01, CURRENT_DATE)"))
                    .isInstanceOf(SQLException.class);
        }
    }
}
