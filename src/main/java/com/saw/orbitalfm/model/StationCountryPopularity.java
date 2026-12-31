package com.saw.orbitalfm.model;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("station_country_popularity")
public class StationCountryPopularity {

    private Long stationId;
    private String countryCode;
    private Integer popularityScore;
}
