package com.saw.obitalfm.service;

import com.saw.obitalfm.mapper.CountryMapper;
import com.saw.obitalfm.model.Country;
import com.saw.obitalfm.model.dto.request.PageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.saw.obitalfm.util.QueryUtil.normalizeSearch;

@Service
@RequiredArgsConstructor
public class CountryService {
    private final CountryMapper countryMapper;

    public List<Country> getAll(String search, PageRequest page) {

        return countryMapper.getAll(normalizeSearch(search), page);

    }

    public int countAll(String search) {
        return countryMapper.countAll(normalizeSearch(search));
    }


}


