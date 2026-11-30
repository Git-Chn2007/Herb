package io.chn.herb.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {
    private long total;
    private long page;
    private long size;
    private long pages;
    private List<T> data;

    public static<T> PageResult<T> of (long total, long page, long size, List<T> data) {
        long pages = size <= 0 ? 0 : (total + size - 1)/size;
        return new PageResult<>(total, page, size, pages, data);
    }

    public static<T> PageResult<T> empty (long page, long size) {
        return new PageResult<>(0, page, size, 0, null);
    }
}
