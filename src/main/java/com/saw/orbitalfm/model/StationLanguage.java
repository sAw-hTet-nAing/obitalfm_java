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
@TableName("station_languages")
public class StationLanguage {

    private Long stationId;
    private String languageCode;
    private String languageName;
}
