package com.saw.orbitalfm.model.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RapidApiGenreDto {
    private Long id;
    private String name;
    private String slug;
    private Long radioCount;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
