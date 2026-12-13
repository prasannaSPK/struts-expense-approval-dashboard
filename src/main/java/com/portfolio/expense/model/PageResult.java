package com.portfolio.expense.model;

import java.util.List;

/** One page of results plus paging metadata for the JSP pager. */
public class PageResult<T> {
    private final List<T> items;
    private final long totalItems;
    private final int page;
    private final int pageSize;

    public PageResult(List<T> items, long totalItems, int page, int pageSize) {
        this.items = List.copyOf(items);
        this.totalItems = totalItems;
        this.page = page;
        this.pageSize = pageSize;
    }

    public List<T> getItems() { return items; }
    public long getTotalItems() { return totalItems; }
    public int getPage() { return page; }
    public int getPageSize() { return pageSize; }
    public int getTotalPages() { return (int) Math.max(1, (totalItems + pageSize - 1) / pageSize); }
    public boolean isHasPrevious() { return page > 1; }
    public boolean isHasNext() { return page < getTotalPages(); }
    public int getPreviousPage() { return page - 1; }
    public int getNextPage() { return page + 1; }
    public boolean isEmpty() { return items.isEmpty(); }
    public long getFirstItemNumber() { return totalItems == 0 ? 0 : (long) (page - 1) * pageSize + 1; }
    public long getLastItemNumber() { return Math.min(totalItems, (long) page * pageSize); }
}
