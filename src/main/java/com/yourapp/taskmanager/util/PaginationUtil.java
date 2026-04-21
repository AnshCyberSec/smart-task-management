package com.yourapp.taskmanager.util;

import com.yourapp.taskmanager.dto.response.PageResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PaginationUtil {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    public static Pageable createPageable(int page, int size, String sortBy, String sortDir) {
        int pageNumber = Math.max(page, 0);
        int pageSize = Math.min(size > 0 ? size : DEFAULT_PAGE_SIZE, MAX_PAGE_SIZE);

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        return PageRequest.of(pageNumber, pageSize, sort);
    }

    public static Pageable createPageable(int page, int size) {
        return createPageable(page, size, "createdAt", "desc");
    }

    public static <T> PageResponseDto<T> toPageResponse(Page<T> page) {
        PageResponseDto<T> response = new PageResponseDto<>();
        response.setContent(page.getContent());
        response.setPageNumber(page.getNumber());
        response.setPageSize(page.getSize());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        response.setFirst(page.isFirst());
        response.setLast(page.isLast());
        response.setHasNext(page.hasNext());
        response.setHasPrevious(page.hasPrevious());

        return response;
    }

    public static <T> PageResponseDto<T> toPageResponse(List<T> content, long total, int page, int size) {
        PageResponseDto<T> response = new PageResponseDto<>();
        response.setContent(content);
        response.setPageNumber(page);
        response.setPageSize(size);
        response.setTotalElements(total);
        response.setTotalPages((int) Math.ceil((double) total / size));
        response.setFirst(page == 0);
        response.setLast((long) (page + 1) * size >= total);
        response.setHasNext((long) (page + 1) * size < total);
        response.setHasPrevious(page > 0);

        return response;
    }
}