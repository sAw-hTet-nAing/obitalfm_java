package com.saw.obitalfm.service;

import com.saw.obitalfm.mapper.CountryMapper;
import com.saw.obitalfm.model.Country;
import com.saw.obitalfm.model.dto.request.PageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CountryService {
    private final CountryMapper countryMapper;

    public List<Country> getAll(String search, PageRequest pageRequest) {

        return countryMapper.getAll(
                search, pageRequest
        );


    }
}


