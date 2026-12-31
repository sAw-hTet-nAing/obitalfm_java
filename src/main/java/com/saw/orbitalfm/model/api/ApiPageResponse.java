package com.saw.orbitalfm.model.api;


import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiPageResponse<T> {
    @NonNull
    @Valid
    private List<T> data;
    @NonNull
    @Valid
    private Meta meta;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Meta {
        @Min(1)
        private int page;
        @Min(1)
        @Max(500)
        private int limit;
        @Min(0)
        private int total;
        @Min(0)
        private long totalPages;


    }
}