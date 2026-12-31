package com.saw.orbitalfm.model.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CityBeaconResponse {
    private Long cityExternalId;
    private String name;
    private String countryName;
    private Double latitude;
    private Double longitude;
    private Long radioCount;
}
