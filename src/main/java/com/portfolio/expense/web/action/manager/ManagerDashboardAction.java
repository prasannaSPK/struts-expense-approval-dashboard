package com.portfolio.expense.web.action.manager;

import com.portfolio.expense.config.ServiceRegistry;
import com.portfolio.expense.model.CategoryTotal;
import com.portfolio.expense.model.DashboardStats;
import com.portfolio.expense.model.Expense;
import com.portfolio.expense.service.ExpenseService;
import com.portfolio.expense.web.BaseAction;

import java.util.List;
import java.util.stream.Collectors;

/** GET /manager/dashboard - team KPIs, charts and the review queue. */
public class ManagerDashboardAction extends BaseAction {

    private final ExpenseService expenseService;
    private DashboardStats stats;
    private List<Expense> pendingQueue;

    public ManagerDashboardAction() { this(ServiceRegistry.get().expenseService()); }

    public ManagerDashboardAction(ExpenseService expenseService) { this.expenseService = expenseService; }

    @Override
    public String execute() {
        stats = expenseService.teamDashboard(getCurrentUser());
        pendingQueue = expenseService.recentPending(getCurrentUser(), 5);
        return SUCCESS;
    }

    /**
     * Chart.js data as JSON. Contains only enum labels (server constants) and numbers, so it is
     * safe to emit unescaped inside a {@code <script type="application/json">} block.
     */
    public String getChartJson() {
        String catLabels = stats.getByCategory().stream()
                .map(c -> "\"" + c.getCategory().getLabel().replace("\"", "") + "\"")
                .collect(Collectors.joining(","));
        String catTotals = stats.getByCategory().stream()
                .map(CategoryTotal::getTotal).map(Object::toString)
                .collect(Collectors.joining(","));
        return "{\"status\":{\"labels\":[\"Pending\",\"Approved\",\"Rejected\"],\"counts\":["
                + stats.getPending().getCount() + "," + stats.getApproved().getCount() + "," + stats.getRejected().getCount()
                + "],\"amounts\":[" + stats.getPending().getTotal() + "," + stats.getApproved().getTotal() + "," + stats.getRejected().getTotal()
                + "]},\"category\":{\"labels\":[" + catLabels + "],\"totals\":[" + catTotals + "]}}";
    }

    public DashboardStats getStats() { return stats; }
    public List<Expense> getPendingQueue() { return pendingQueue; }
    public boolean isPendingQueueEmpty() { return pendingQueue == null || pendingQueue.isEmpty(); }
}
