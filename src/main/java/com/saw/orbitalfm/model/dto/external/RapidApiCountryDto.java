package com.saw.orbitalfm.model.dto.external;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RapidApiCountryDto {
    private long id;
    private String name;
    private String code;
    private Boolean useStateInCityName;
    private long radioCount;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
