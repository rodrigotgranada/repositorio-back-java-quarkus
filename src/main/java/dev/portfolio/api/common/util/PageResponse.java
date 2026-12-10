package dev.portfolio.api.common.util;

import java.util.List;

/**
 * Envelope padrao imutavel para respostas paginadas.
 */
public record PageResponse<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {

    public PageResponse {
        items = items != null ? List.copyOf(items) : List.of();
    }

    public static <T> PageResponse<T> of(List<T> items, int page, int size, long totalElements) {
        int safeSize = Math.max(size, 1);
        int totalPages = (int) Math.ceil((double) totalElements / safeSize);
        return new PageResponse<>(items, Math.max(page, 0), safeSize, totalElements, totalPages);
    }
}
