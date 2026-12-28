package com.planchella.shared.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public final class PaginationUtils {

    private PaginationUtils() {
    }

    /**
     * Converts count/offset parameters into a Spring Data {@link Pageable}.
     * Returns {@link Pageable#unpaged()} when {@code count <= 0}.
     */
    public static Pageable toPageable(int count, int offset) {
        if (count <= 0) {
            return Pageable.unpaged();
        }
        int safeOffset = Math.max(0, offset);
        return PageRequest.of(safeOffset / count, count);
    }
}
