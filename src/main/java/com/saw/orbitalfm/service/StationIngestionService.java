package com.saw.orbitalfm.service;

import com.saw.orbitalfm.client.RapidApiClient;
import com.saw.orbitalfm.mapper.CityMapper;
import com.saw.orbitalfm.mapper.StationMapper;
import com.saw.orbitalfm.mapper.StationStreamMapper;
import com.saw.orbitalfm.model.Station;
import com.saw.orbitalfm.model.StationCountryPopularity;
import com.saw.orbitalfm.model.StationLanguage;
import com.saw.orbitalfm.model.StationStream;
import com.saw.orbitalfm.model.dto.external.RapidApiPageResponse;
import com.saw.orbitalfm.model.dto.external.RapidApiStationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;
import java.util.Locale;
import java.util.Map;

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
                if (s.getId() == null || s.getUrl() == null || s.getUrl().isBlank()) {
                    continue;
                }
                stationStreamMapper.upsert(StationStream.builder()
                        .stationId(stationId)
                        .externalStreamId(s.getId())
                        .streamUrl(s.getUrl())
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

        if (dto.getPopularity() != null && dto.getPopularity().getByCountry() != null) {
            for (Map.Entry<String, Integer> entry : dto.getPopularity().getByCountry().entrySet()) {
                String code = entry.getKey();
                Integer score = entry.getValue();
                if (code == null || code.isBlank() || score == null) {
                    continue;
                }
                stationMapper.upsertCountryPopularity(StationCountryPopularity.builder()
                        .stationId(stationId)
                        .countryCode(code.trim().toUpperCase(Locale.ROOT))
                        .popularityScore(score)
                        .build());
            }
        }
    }

    private Station toEntity(RapidApiStationDto dto) {
        var dial = dto.getDial();
        var aliases = dto.getAliases();
        var loc = dto.getLocation();
        var coords = loc != null ? loc.getCoordinates() : null;
        var genre = dto.getGenre();
        var pop = dto.getPopularity();

        return Station.builder()
                .externalId(dto.getId())
                .name(dto.getName())
                .slug(dto.getSlug())
                .isActive(dto.getIsActive())
                .logoUrl(dto.getLogo())
                .dialBand(dial != null ? dial.getBand() : null)
                .dialValue(dial != null ? dial.getDial() : null)
                .dialStripped(dial != null ? dial.getDialStripped() : null)
                .cleanName(aliases != null ? aliases.getCleanName() : null)
                .alsoKnownAs(aliases != null ? aliases.getAlsoKnownAs() : null)
                .cityExternalId(loc != null ? loc.getCityId() : null)
                .cityName(loc != null ? loc.getCityName() : null)
                .countryName(loc != null ? loc.getCountryName() : null)
                .countryCode(loc != null ? loc.getCountryCode() : null)
                .locationText(loc != null ? loc.getLocationText() : null)
                .latitude(coords != null ? parseDouble(coords.getLatitude()) : null)
                .longitude(coords != null ? parseDouble(coords.getLongitude()) : null)
                .genreText(genre != null ? genre.getText() : null)
                .globalPopularity(pop != null && pop.getGlobal() != null ? pop.getGlobal() : 0)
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
