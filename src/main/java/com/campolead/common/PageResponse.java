package com.campolead.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PageResponse<T> {
    List<T> content;
    int page;
    int size;
    @JsonProperty("totalElements")
    long totalElements;
    @JsonProperty("totalPages")
    int totalPages;
    boolean first;
    boolean last;

    public static <T> PageResponse<T> of(org.springframework.data.domain.Page<T> page) {
        return PageResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}
