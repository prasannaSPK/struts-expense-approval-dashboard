package com.portfolio.expense.dao;

import com.portfolio.expense.model.CategoryTotal;
import com.portfolio.expense.model.Expense;
import com.portfolio.expense.model.ExpenseCategory;
import com.portfolio.expense.model.ExpenseFilter;
import com.portfolio.expense.model.ExpenseStatus;
import com.portfolio.expense.model.StatusSummary;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Plain JDBC DAO. Every query uses PreparedStatement placeholders; dynamic filters only append
 * fixed SQL fragments, never user input, so there is no SQL-injection surface.
 */
public class JdbcExpenseDao implements ExpenseDao {

    private static final String SELECT_BASE = """
            SELECT e.id, e.employee_id, emp.full_name AS employee_name, e.title, e.category, e.amount,
                   e.expense_date, e.description, e.status, e.submitted_at,
                   e.reviewed_by, rev.full_name AS reviewer_name, e.reviewed_at, e.review_comment
              FROM expenses e
              JOIN users emp ON emp.id = e.employee_id
              LEFT JOIN users rev ON rev.id = e.reviewed_by
            """;

    private static final String INSERT = """
            INSERT INTO expenses (employee_id, title, category, amount, expense_date, description, status)
            VALUES (?, ?, ?, ?, ?, ?, 'PENDING')
            """;

    private static final String REVIEW = """
            UPDATE expenses
               SET status = ?, reviewed_by = ?, reviewed_at = now(), review_comment = ?
             WHERE id = ? AND status = 'PENDING'
            """;

    private final DataSource dataSource;

    public JdbcExpenseDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public long insert(Expense e) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, e.getEmployeeId());
            ps.setString(2, e.getTitle());
            ps.setString(3, e.getCategory().name());
            ps.setBigDecimal(4, e.getAmount());
            ps.setDate(5, Date.valueOf(e.getExpenseDate()));
            ps.setString(6, e.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to insert expense", ex);
        }
    }

    @Override
    public Optional<Expense> findById(long id) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BASE + " WHERE e.id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load expense " + id, ex);
        }
    }

    @Override
    public List<Expense> find(ExpenseFilter filter) {
        List<Object> params = new ArrayList<>();
        String sql = SELECT_BASE + where(filter, params)
                + " ORDER BY e.submitted_at DESC, e.id DESC LIMIT ? OFFSET ?";
        params.add(filter.getPageSize());
        params.add(filter.getOffset());
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            List<Expense> result = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
            return result;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to search expenses", ex);
        }
    }

    @Override
    public long count(ExpenseFilter filter) {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT count(*) FROM expenses e JOIN users emp ON emp.id = e.employee_id" + where(filter, params);
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count expenses", ex);
        }
    }

    @Override
    public List<StatusSummary> summarizeByStatus(Long employeeId) {
        String sql = "SELECT status, count(*) AS cnt, COALESCE(sum(amount), 0) AS total FROM expenses"
                + (employeeId != null ? " WHERE employee_id = ?" : "") + " GROUP BY status";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (employeeId != null) {
                ps.setLong(1, employeeId);
            }
            List<StatusSummary> rows = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new StatusSummary(ExpenseStatus.valueOf(rs.getString("status")),
                            rs.getLong("cnt"), rs.getBigDecimal("total")));
                }
            }
            return rows;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to summarize by status", ex);
        }
    }

    @Override
    public List<CategoryTotal> summarizeByCategory(Long employeeId) {
        String sql = "SELECT category, count(*) AS cnt, COALESCE(sum(amount), 0) AS total FROM expenses"
                + (employeeId != null ? " WHERE employee_id = ?" : "") + " GROUP BY category ORDER BY total DESC";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (employeeId != null) {
                ps.setLong(1, employeeId);
            }
            List<CategoryTotal> rows = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new CategoryTotal(ExpenseCategory.valueOf(rs.getString("category")),
                            rs.getLong("cnt"), rs.getBigDecimal("total")));
                }
            }
            return rows;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to summarize by category", ex);
        }
    }

    @Override
    public boolean review(long expenseId, ExpenseStatus newStatus, long reviewerId, String comment) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(REVIEW)) {
            ps.setString(1, newStatus.name());
            ps.setLong(2, reviewerId);
            ps.setString(3, comment);
            ps.setLong(4, expenseId);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to review expense " + expenseId, ex);
        }
    }

    /** Builds a WHERE clause from fixed fragments and collects bind values in order. */
    private static String where(ExpenseFilter f, List<Object> params) {
        StringBuilder sb = new StringBuilder(" WHERE 1=1");
        if (f.getEmployeeId() != null) {
            sb.append(" AND e.employee_id = ?");
            params.add(f.getEmployeeId());
        }
        if (f.getStatus() != null) {
            sb.append(" AND e.status = ?");
            params.add(f.getStatus().name());
        }
        if (f.getCategory() != null) {
            sb.append(" AND e.category = ?");
            params.add(f.getCategory().name());
        }
        if (f.getSearch() != null) {
            sb.append(" AND (e.title ILIKE ? OR emp.full_name ILIKE ?)");
            String like = "%" + escapeLike(f.getSearch()) + "%";
            params.add(like);
            params.add(like);
        }
        return sb.toString();
    }

    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private static Expense map(ResultSet rs) throws SQLException {
        Expense e = new Expense();
        e.setId(rs.getLong("id"));
        e.setEmployeeId(rs.getLong("employee_id"));
        e.setEmployeeName(rs.getString("employee_name"));
        e.setTitle(rs.getString("title"));
        e.setCategory(ExpenseCategory.valueOf(rs.getString("category")));
        e.setAmount(rs.getBigDecimal("amount"));
        e.setExpenseDate(rs.getDate("expense_date").toLocalDate());
        e.setDescription(rs.getString("description"));
        e.setStatus(ExpenseStatus.valueOf(rs.getString("status")));
        e.setSubmittedAt(rs.getObject("submitted_at", OffsetDateTime.class));
        long reviewer = rs.getLong("reviewed_by");
        e.setReviewedById(rs.wasNull() ? null : reviewer);
        e.setReviewedByName(rs.getString("reviewer_name"));
        e.setReviewedAt(rs.getObject("reviewed_at", OffsetDateTime.class));
        e.setReviewComment(rs.getString("review_comment"));
        return e;
    }
}
