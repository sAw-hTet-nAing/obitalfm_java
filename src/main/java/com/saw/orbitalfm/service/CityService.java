package com.saw.orbitalfm.service;

import com.saw.orbitalfm.mapper.CityMapper;
import com.saw.orbitalfm.model.City;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import com.saw.orbitalfm.model.dto.response.CityBeaconResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.saw.orbitalfm.util.QueryUtil.normalizeSearch;

@Service
@RequiredArgsConstructor
public class CityService {

    private final CityMapper cityMapper;

    public List<City> getAllCitiesByStateId(Long stateId, String search, PageRequest page) {
        return cityMapper.getAllCitiesByStateId(stateId, normalizeSearch(search), page);
    }

    public int countAllCitiesByStateId(Long stateId, String search) {
        return cityMapper.countAllCitiesByStateId(stateId, normalizeSearch(search));
    }

    public List<CityBeaconResponse> getGlobeCities(Double minLat, Double maxLat, Double minLon, Double maxLon, Integer limit) {
        int safeLimit = Math.clamp(limit, 1, 500);
        return cityMapper.getGlobeCities(minLat, maxLat, minLon, maxLon, safeLimit);
    }

    public List<CityBeaconResponse> getPopularCities(Integer limit) {
        int safeLimit = Math.clamp(limit != null ? limit : 12, 1, 100);
        return cityMapper.getPopularCities(safeLimit);
    }
}
