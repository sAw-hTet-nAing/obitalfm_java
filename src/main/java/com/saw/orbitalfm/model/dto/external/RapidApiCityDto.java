package com.saw.orbitalfm.model.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RapidApiCityDto {
    private Long id;
    private Long stateId;
    private String name;
    private String latitude;
    private String longitude;
    private String stateName;
    private String countryName;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}