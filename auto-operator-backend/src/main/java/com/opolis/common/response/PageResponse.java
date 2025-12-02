package com.opolis.common.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 分页响应结果封装类
 * 
 * @author Auto Operator Team
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 数据列表
     */
    private List<T> items;
    
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 当前页码
     */
    private Integer pageNum;
    
    /**
     * 每页大小
     */
    private Integer pageSize;
    
    /**
     * 总页数
     */
    private Integer pages;
    
    /**
     * 是否有下一页
     */
    private Boolean hasNext;
    
    /**
     * 是否有上一页
     */
    private Boolean hasPrevious;
    
    /**
     * 空分页响应
     */
    public static <T> PageResponse<T> empty() {
        PageResponse<T> response = new PageResponse<>();
        response.items = List.of();
        response.total = 0L;
        response.pageNum = 1;
        response.pageSize = 10;
        response.pages = 0;
        response.hasNext = false;
        response.hasPrevious = false;
        return response;
    }
    
    /**
     * 创建分页响应
     */
    public static <T> PageResponse<T> of(List<T> items, Long total, Integer pageNum, Integer pageSize) {
        if (items == null) {
            items = List.of();
        }
        
        if (total == null) {
            total = 0L;
        }
        
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        
        // 计算总页数
        int pages = (int) Math.ceil((double) total / pageSize);
        
        // 判断是否有上一页和下一页
        boolean hasNext = pageNum < pages;
        boolean hasPrevious = pageNum > 1;
        
        PageResponse<T> response = new PageResponse<>();
        response.items = items;
        response.total = total;
        response.pageNum = pageNum;
        response.pageSize = pageSize;
        response.pages = pages;
        response.hasNext = hasNext;
        response.hasPrevious = hasPrevious;
        return response;
    }
}