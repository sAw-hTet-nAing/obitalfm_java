package com.saw.orbitalfm.model.dto.response;

import com.saw.orbitalfm.model.Station;
import com.saw.orbitalfm.model.StationLanguage;
import com.saw.orbitalfm.model.StationStream;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StationDetailResponse {

    private Station station;
    private List<StationStream> streams;
    private List<StationLanguage> languages;
}
