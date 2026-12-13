package com.saw.obitalfm.service;


import com.saw.obitalfm.mapper.StateMapper;
import com.saw.obitalfm.model.State;
import com.saw.obitalfm.model.dto.request.PageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.saw.obitalfm.util.QueryUtil.normalizeSearch;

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