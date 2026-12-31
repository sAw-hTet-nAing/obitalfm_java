package com.saw.orbitalfm.service;

import com.saw.orbitalfm.client.RapidApiClient;
import com.saw.orbitalfm.mapper.CityMapper;
import com.saw.orbitalfm.mapper.StateMapper;
import com.saw.orbitalfm.model.City;
import com.saw.orbitalfm.model.State;
import com.saw.orbitalfm.model.dto.external.RapidApiCityDto;
import com.saw.orbitalfm.model.dto.external.RapidApiPageResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CityIngestionService {

    private static final int MAX_PAGES = 2500;
    private static final ParameterizedTypeReference<RapidApiPageResponse<RapidApiCityDto>> RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {
            };

    private final RapidApiClient rapidApiClient;
    private final CityMapper cityMapper;
    private final StateMapper stateMapper;
    private final TransactionTemplate transactionTemplate;

    public int syncAllCities() {
        int page = 1;
        int totalPages = 1;
        int syncedCount = 0;

        Map<Long, State> stateByExternalId = stateMapper.selectList(null).stream()
                .collect(Collectors.toMap(State::getExternalId, Function.identity()));

        while (page <= totalPages && page <= MAX_PAGES) {
            log.info("Fetching cities from RapidAPI page {}/{}", page, totalPages);
            RapidApiPageResponse<RapidApiCityDto> response;
            try {
                response = rapidApiClient.get("/cities?page=" + page + "&limit=100", RESPONSE_TYPE);
            } catch (HttpClientErrorException.TooManyRequests e) {
                log.warn("RapidAPI quota exceeded while syncing cities at page {}. Stopping gracefully.", page);
                break;
            }

            if (response == null || response.getData() == null || response.getData().isEmpty()) {
                log.warn("No city data received from RapidAPI for page {}", page);
                break;
            }

            List<RapidApiCityDto> items = response.getData();
            transactionTemplate.executeWithoutResult(status -> {
                for (RapidApiCityDto dto : items) {
                    State state = dto.getStateId() != null ? stateByExternalId.get(dto.getStateId()) : null;
                    cityMapper.upsert(toEntity(dto, state));
                }
            });
            syncedCount += items.size();

            if (response.getMeta() != null && response.getMeta().getTotalPages() > 0) {
                totalPages = response.getMeta().getTotalPages();
            }

            page++;
            if (page <= totalPages) {
                rapidApiClient.sleepForRateLimit();
            }
        }

        log.info("Synced {} cities from RapidAPI", syncedCount);
        return syncedCount;
    }

    private City toEntity(RapidApiCityDto dto, State state) {
        String countryName = dto.getCountryName();
        if ((countryName == null || countryName.isBlank()) && state != null) {
            countryName = state.getCountryName();
        }

        return City.builder()
                .externalId(dto.getId())
                .stateId(state != null ? state.getId() : null)
                .name(dto.getName())
                .latitude(parseDouble(dto.getLatitude()))
                .longitude(parseDouble(dto.getLongitude()))
                .stateName(dto.getStateName())
                .countryName(countryName)
                .sourceCreatedAt(dto.getCreatedAt())
                .sourceUpdatedAt(dto.getUpdatedAt())
                .build();
    }

    private Double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}