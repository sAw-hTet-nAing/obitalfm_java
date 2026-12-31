package com.saw.orbitalfm.service;


import com.saw.orbitalfm.mapper.StateMapper;
import com.saw.orbitalfm.model.State;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.saw.orbitalfm.util.QueryUtil.normalizeSearch;

@Service
@RequiredArgsConstructor
public class StateService {
    private final StateMapper stateMapper;

    public List<State> getAllStatesByCountryId(Long countryId, String search, PageRequest page) {
        return stateMapper.getAllStatesByCountryId(countryId, normalizeSearch(search), page);
    }

    public int countAllStatesByCountryId(Long countryId, String search) {
        return stateMapper.countAllStatesByCountryId(countryId, normalizeSearch(search));
    }


}