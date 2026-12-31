package com.saw.orbitalfm.service;

import com.saw.orbitalfm.mapper.CountryMapper;
import com.saw.orbitalfm.model.Country;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.saw.orbitalfm.util.QueryUtil.normalizeSearch;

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

    public List<Country> getPopularCountries(Integer limit) {
        int safeLimit = Math.clamp(limit != null ? limit : 10, 1, 50);
        return countryMapper.getPopularCountries(safeLimit);
    }
}


