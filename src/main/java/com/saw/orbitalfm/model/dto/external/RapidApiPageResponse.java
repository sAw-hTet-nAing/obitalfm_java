package com.saw.orbitalfm.model.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RapidApiPageResponse<T> {
    private boolean success;
    private List<T> data;
    private Meta meta;


    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Meta {
        private int page;
        private int limit;
        private int total;
        private int totalPages;
    }
}
