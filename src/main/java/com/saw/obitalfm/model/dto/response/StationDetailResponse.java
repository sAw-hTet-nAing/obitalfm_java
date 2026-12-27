package com.saw.obitalfm.model.dto.response;

import com.saw.obitalfm.model.Station;
import com.saw.obitalfm.model.StationLanguage;
import com.saw.obitalfm.model.StationStream;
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
