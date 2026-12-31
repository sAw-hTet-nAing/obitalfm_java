package com.saw.orbitalfm.service;

import com.saw.orbitalfm.client.RapidApiClient;
import com.saw.orbitalfm.mapper.GenreMapper;
import com.saw.orbitalfm.model.Genre;
import com.saw.orbitalfm.model.dto.external.RapidApiGenreDto;
import com.saw.orbitalfm.model.dto.external.RapidApiPageResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenreIngestionService {

    private static final int MAX_PAGES = 100;
    private static final ParameterizedTypeReference<RapidApiPageResponse<RapidApiGenreDto>> RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RapidApiClient rapidApiClient;
    private final GenreMapper genreMapper;
    private final TransactionTemplate transactionTemplate;

    public int syncAllGenres() {
        int page = 1;
        int totalPages = 1;
        int syncedCount = 0;

        while (page <= totalPages && page <= MAX_PAGES) {
            log.info("Fetching genres from RapidAPI page {}/{}", page, totalPages);
            RapidApiPageResponse<RapidApiGenreDto> response =
                    rapidApiClient.get("/genres?page=" + page + "&limit=100", RESPONSE_TYPE);

            if (response == null || response.getData() == null || response.getData().isEmpty()) {
                break;
            }

            List<RapidApiGenreDto> items = response.getData();
            transactionTemplate.executeWithoutResult(status -> {
                for (RapidApiGenreDto dto : items) {
                    genreMapper.upsert(toEntity(dto));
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

        log.info("Synced {} genres from RapidAPI", syncedCount);
        return syncedCount;
    }

    private Genre toEntity(RapidApiGenreDto dto) {
        return Genre.builder()
                .externalId(dto.getId())
                .name(dto.getName())
                .slug(dto.getSlug())
                .radioCount(dto.getRadioCount())
                .sourceCreatedAt(dto.getCreatedAt())
                .sourceUpdatedAt(dto.getUpdatedAt())
                .build();
    }
}
