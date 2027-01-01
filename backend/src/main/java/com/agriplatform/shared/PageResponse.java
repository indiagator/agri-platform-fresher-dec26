package com.agriplatform.shared;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.function.Function;

/** Every list in the API has this shape. */
public record PageResponse<T>(List<T> items, int page, int size, long total) {

    public static final int MAX_SIZE = 50;

    public static <E, T> PageResponse<T> of(Page<E> page, Function<E, T> view) {
        return new PageResponse<>(page.getContent().stream().map(view).toList(), page.getNumber(), page.getSize(), page.getTotalElements());
    }

    /** One page of a list already in memory, for example a sample answer. The same limits as {@link #newestFirst}. */
    public static <T> PageResponse<T> fromList(List<T> all, int page, int size) {
        int p = Math.max(page, 0);
        int s = Math.clamp(size, 1, MAX_SIZE);
        long from = Math.min((long) p * s, all.size());
        List<T> items = all.subList((int) from, (int) Math.min(from + s, all.size()));
        return new PageResponse<>(List.copyOf(items), p, s, all.size());
    }

    /** A safe page request, newest first. */
    public static PageRequest newestFirst(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_SIZE), Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
