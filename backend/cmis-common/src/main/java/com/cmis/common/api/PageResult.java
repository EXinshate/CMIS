package com.cmis.common.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分页结果。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private long total;
    private int page;
    private int size;
    private List<T> records;

    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(0L, page, size, Collections.emptyList());
    }

    public static <T> PageResult<T> of(Page<T> page) {
        return new PageResult<>(page.getTotalElements(), page.getNumber() + 1,
                page.getSize(), page.getContent());
    }

    /** 把 Page 中的实体映射为 VO */
    public static <E, V> PageResult<V> of(Page<E> page, Function<E, V> mapper) {
        List<V> mapped = page.getContent().stream().map(mapper).collect(Collectors.toList());
        return new PageResult<>(page.getTotalElements(), page.getNumber() + 1,
                page.getSize(), mapped);
    }
}