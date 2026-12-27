package com.saw.obitalfm.service;

import com.saw.obitalfm.mapper.CityMapper;
import com.saw.obitalfm.model.City;
import com.saw.obitalfm.model.dto.request.PageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.saw.obitalfm.util.QueryUtil.normalizeSearch;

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
}
