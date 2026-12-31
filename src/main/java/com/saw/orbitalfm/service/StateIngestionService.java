package com.saw.orbitalfm.service;


import com.saw.orbitalfm.client.RapidApiClient;
import com.saw.orbitalfm.mapper.CountryMapper;
import com.saw.orbitalfm.mapper.StateMapper;
import com.saw.orbitalfm.model.Country;
import com.saw.orbitalfm.model.State;
import com.saw.orbitalfm.model.dto.external.RapidApiPageResponse;
import com.saw.orbitalfm.model.dto.external.RapidApiStateDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StateIngestionService {
    private static final int MAX_PAGES = 200;
    private static final ParameterizedTypeReference<RapidApiPageResponse<RapidApiStateDto>> RESPONSE_TYPE = new ParameterizedTypeReference<>() {
    };


    private final RapidApiClient rapidApiClient;
    private final StateMapper stateMapper;
    private final CountryMapper countryMapper;


    @Transactional
    public int syncAllStates() {
        int page = 1;
        int totalPages = 1;
        int syncedCount = 0;

        Map<Long, Country> countryByExternalId = countryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Country::getExternalId, Function.identity()));


        while (page <= totalPages && page <= MAX_PAGES) {
            log.info("Fetching states from RapidAPI page {}/{}", page, totalPages);
            RapidApiPageResponse<RapidApiStateDto> response = rapidApiClient.get("/states?page=" + page, RESPONSE_TYPE);


            if (response == null || response.getData() == null || response.getData().isEmpty()) {
                log.warn("No data received from RapidAPI for page {}", page);
                break;
            }

            for (RapidApiStateDto dto : response.getData()) {
                Country country = countryByExternalId.get(dto.getCountryId());
                if (country == null) {
                    log.warn("Skipping state {} ({}) - unknown external countryId {}", dto.getId(), dto.getFullName(), dto.getCountryId());
                    continue;
                }
                stateMapper.upsert(toEntity(dto, country));
                syncedCount++;
            }

            if (response.getMeta() != null && response.getMeta().getTotalPages() > 0) {
                totalPages = response.getMeta().getTotalPages();
            }

            page++;

            if (page <= totalPages) {
                rapidApiClient.sleepForRateLimit();
            }

        }

        log.info("Synced {} states from RapidAPI", syncedCount);
        return syncedCount;


    }

    private State toEntity(RapidApiStateDto dto, Country country) {
        return State.builder()
                .externalId(dto.getId())
                .countryId(country.getId())
                .countryName(country.getName())
                .fullName(dto.getFullName())
                .shortName(dto.getShortName())
                .radioCount(dto.getRadioCount())
                .sourceCreatedAt(dto.getCreatedAt())
                .sourceUpdatedAt(dto.getUpdatedAt())
                .build();
    }


}
