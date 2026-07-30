package com.cmis.common.api;

import lombok.Data;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.io.Serializable;

/**
 * 通用分页查询参数。
 */
@Data
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    private int page = 1;
    private int size = 10;
    private String sort;

    /** 通用关键字（各模块自行决定匹配的字段） */
    private String keyword;

    public Pageable toPageable() {
        return toPageable("createTime");
    }

    public Pageable toPageable(String defaultSortField) {
        int pageNum = Math.max(page - 1, 0);
        int pageSize = Math.min(Math.max(size, 1), 200);
        if (sort == null || sort.isBlank()) {
            return PageRequest.of(pageNum, pageSize, Sort.by(Sort.Direction.DESC, defaultSortField));
        }
        // 格式："field,asc" 或 "field,desc"
        String[] parts = sort.split(",");
        String field = parts[0].trim();
        Sort.Direction dir = (parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim()))
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(pageNum, pageSize, Sort.by(dir, field));
    }
}