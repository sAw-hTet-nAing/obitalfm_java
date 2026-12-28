package com.saw.obitalfm.service;

import com.saw.obitalfm.client.RapidApiClient;
import com.saw.obitalfm.mapper.CityMapper;
import com.saw.obitalfm.mapper.StationMapper;
import com.saw.obitalfm.mapper.StationStreamMapper;
import com.saw.obitalfm.model.Station;
import com.saw.obitalfm.model.StationCountryPopularity;
import com.saw.obitalfm.model.StationLanguage;
import com.saw.obitalfm.model.StationStream;
import com.saw.obitalfm.model.dto.external.RapidApiPageResponse;
import com.saw.obitalfm.model.dto.external.RapidApiStationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StationIngestionService {

    private static final int MAX_PAGES = 1000;
    private static final ParameterizedTypeReference<RapidApiPageResponse<RapidApiStationDto>> RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {
            };

    private final RapidApiClient rapidApiClient;
    private final StationMapper stationMapper;
    private final StationStreamMapper stationStreamMapper;
    private final CityMapper cityMapper;
    private final TransactionTemplate transactionTemplate;

    public int syncAllStations() {
        return syncStations(1, MAX_PAGES).synced();
    }

    public StationSyncResult syncStations(int startPage, int maxPages) {
        int page = Math.max(1, startPage);
        int endPage = page + Math.max(1, maxPages) - 1;
        int totalPages = page;
        int syncedCount = 0;
        int lastCompletedPage = page - 1;
        boolean quotaExceeded = false;

        while (page <= totalPages && page <= endPage) {
            log.info("Fetching radios from RapidAPI page {}/{}", page, totalPages);
            RapidApiPageResponse<RapidApiStationDto> response;
            try {
                response = rapidApiClient.get("/radios?page=" + page + "&limit=100", RESPONSE_TYPE);
            } catch (HttpClientErrorException.TooManyRequests e) {
                log.warn("RapidAPI quota exceeded at page {}. Resume later with startPage={}", page, page);
                quotaExceeded = true;
                break;
            }

            if (response == null || response.getData() == null || response.getData().isEmpty()) {
                log.warn("No station data received from RapidAPI for page {}", page);
                break;
            }

            List<RapidApiStationDto> items = response.getData();
            transactionTemplate.executeWithoutResult(status -> {
                for (RapidApiStationDto dto : items) {
                    Station station = toEntity(dto);
                    stationMapper.upsert(station);
                    upsertChildren(station.getId(), dto);
                }
            });
            syncedCount += items.size();
            lastCompletedPage = page;

            if (response.getMeta() != null && response.getMeta().getTotalPages() > 0) {
                totalPages = response.getMeta().getTotalPages();
            }

            page++;
            if (page <= totalPages && page <= endPage) {
                rapidApiClient.sleepForRateLimit();
            }
        }

        int updatedCities = cityMapper.refreshRadioCounts();
        log.info("Synced {} stations (lastPage={}, totalPages={}, quotaExceeded={}) and refreshed radio counts for {} cities",
                syncedCount, lastCompletedPage, totalPages, quotaExceeded, updatedCities);

        int nextPage = lastCompletedPage + 1;
        return new StationSyncResult(syncedCount, startPage, lastCompletedPage, nextPage, totalPages, quotaExceeded);
    }

    public record StationSyncResult(
            int synced,
            int startPage,
            int lastCompletedPage,
            int nextPage,
            int totalPages,
            boolean quotaExceeded
    ) {
    }

    private void upsertChildren(Long stationId, RapidApiStationDto dto) {
        if (dto.getStreams() != null) {
            for (RapidApiStationDto.StreamDto s : dto.getStreams()) {
                if (s.getId() == null || s.getStreamUrl() == null || s.getStreamUrl().isBlank()) {
                    continue;
                }
                stationStreamMapper.upsert(StationStream.builder()
                        .stationId(stationId)
                        .externalStreamId(s.getId())
                        .streamUrl(s.getStreamUrl())
                        .isHttps(s.getIsHttps())
                        .protocol(s.getProtocol())
                        .codec(s.getCodec())
                        .bitrate(s.getBitrate())
                        .contentType(s.getContentType())
                        .works(s.getWorks())
                        .build());
            }
        }

        if (dto.getLanguages() != null) {
            for (RapidApiStationDto.LanguageDto l : dto.getLanguages()) {
                if (l.getCode() == null || l.getCode().isBlank() || l.getName() == null || l.getName().isBlank()) {
                    continue;
                }
                stationMapper.upsertLanguage(StationLanguage.builder()
                        .stationId(stationId)
                        .languageCode(l.getCode())
                        .languageName(l.getName())
                        .build());
            }
        }

        if (dto.getCountryPopularity() != null) {
            for (RapidApiStationDto.CountryPopularityDto cp : dto.getCountryPopularity()) {
                if (cp.getCountryCode() == null || cp.getCountryCode().isBlank()) {
                    continue;
                }
                stationMapper.upsertCountryPopularity(StationCountryPopularity.builder()
                        .stationId(stationId)
                        .countryCode(cp.getCountryCode())
                        .popularityScore(cp.getPopularityScore())
                        .build());
            }
        }
    }

    private Station toEntity(RapidApiStationDto dto) {
        return Station.builder()
                .externalId(dto.getId())
                .name(dto.getName())
                .slug(dto.getSlug())
                .isActive(dto.getIsActive())
                .logoUrl(dto.getLogoUrl())
                .dialBand(dto.getDialBand())
                .dialValue(dto.getDialValue())
                .dialStripped(dto.getDialStripped())
                .cleanName(dto.getCleanName())
                .alsoKnownAs(dto.getAlsoKnownAs())
                .cityExternalId(dto.getCityId())
                .cityName(dto.getCityName())
                .countryName(dto.getCountryName())
                .countryCode(dto.getCountryCode())
                .locationText(dto.getLocationText())
                .latitude(parseDouble(dto.getLatitude()))
                .longitude(parseDouble(dto.getLongitude()))
                .genreText(dto.getGenreText())
                .globalPopularity(dto.getGlobalPopularity())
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
