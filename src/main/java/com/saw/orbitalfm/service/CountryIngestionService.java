package com.saw.orbitalfm.service;


import com.saw.orbitalfm.client.RapidApiClient;
import com.saw.orbitalfm.mapper.CountryMapper;
import com.saw.orbitalfm.model.Country;
import com.saw.orbitalfm.model.dto.external.RapidApiCountryDto;
import com.saw.orbitalfm.model.dto.external.RapidApiPageResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CountryIngestionService {
    private static final int MAX_PAGES = 50;
    private static final ParameterizedTypeReference<RapidApiPageResponse<RapidApiCountryDto>> RESPONSE_TYPE = new ParameterizedTypeReference<>() {
    };


    private final RapidApiClient rapidApiClient;
    private final CountryMapper countryMapper;


    @Transactional
    public int syncAllCountries() {
        int page = 1;
        int totalPages = 1;
        int syncedCount = 0;


        while (page <= totalPages && page <= MAX_PAGES) {
            log.info("Fetching countries from RapidAPI page {}/{}", page, totalPages);
            RapidApiPageResponse<RapidApiCountryDto> response = rapidApiClient.get("/countries?page=" + page, RESPONSE_TYPE);


            if (response == null || response.getData() == null || response.getData().isEmpty()) {
                log.warn("No data received from RapidAPI for page {}", page);
                break;
            }

            for (RapidApiCountryDto dto : response.getData()) {
                countryMapper.upsert(toEntity(dto));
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

        log.info("Synced {} countries from RapidAPI", syncedCount);
        return syncedCount;


    }

    private Country toEntity(RapidApiCountryDto dto) {

        String code = (dto.getCode() != null && !dto.getCode().isBlank()) ? dto.getCode().trim() : null;
        return Country.builder()
                .externalId(dto.getId())
                .name(dto.getName())
                .code(code)
                .useStateInCityName(dto.getUseStateInCityName())
                .radioCount(dto.getRadioCount())
                .sourceCreatedAt(dto.getCreatedAt())
                .sourceUpdatedAt(dto.getUpdatedAt())
                .build();
    }


}
