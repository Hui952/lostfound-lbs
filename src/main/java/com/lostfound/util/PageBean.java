package com.lostfound.util;

import java.util.List;

/**
 * 分页封装工具类
 *
 * @param <T> 分页数据的元素类型
 */
public class PageBean<T> {

    /** 当前页（从1开始） */
    private int currentPage = 1;
    /** 每页条数 */
    private int pageSize = 10;
    /** 总记录数 */
    private long totalCount;
    /** 总页数 */
    private int totalPage;
    /** 当前页数据 */
    private List<T> list;

    public PageBean() {
    }

    /**
     * 根据总记录数计算总页数
     */
    public void calcTotalPage() {
        this.totalPage = (int) Math.ceil((double) totalCount / pageSize);
        if (this.totalPage < 1) {
            this.totalPage = 1;
        }
        if (this.currentPage > this.totalPage) {
            this.currentPage = this.totalPage;
        }
        if (this.currentPage < 1) {
            this.currentPage = 1;
        }
    }

    /**
     * SQL 中 LIMIT 的起始偏移量
     */
    public int getOffset() {
        return (currentPage - 1) * pageSize;
    }

    public int getCurrentPage() { return currentPage; }
    public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public long getTotalCount() { return totalCount; }
    public void setTotalCount(long totalCount) { this.totalCount = totalCount; }
    public int getTotalPage() { return totalPage; }
    public void setTotalPage(int totalPage) { this.totalPage = totalPage; }
    public List<T> getList() { return list; }
    public void setList(List<T> list) { this.list = list; }
}
