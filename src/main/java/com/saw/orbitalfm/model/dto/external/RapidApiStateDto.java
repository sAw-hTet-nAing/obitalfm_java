package com.saw.orbitalfm.model.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RapidApiStateDto {
    private long id;
    private long countryId;
    private String fullName;
    private String shortName;
    private String countryName;
    private long radioCount;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
