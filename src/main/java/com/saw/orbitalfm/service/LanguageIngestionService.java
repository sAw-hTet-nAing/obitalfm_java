package com.saw.orbitalfm.service;

import com.saw.orbitalfm.client.RapidApiClient;
import com.saw.orbitalfm.mapper.LanguageMapper;
import com.saw.orbitalfm.model.Language;
import com.saw.orbitalfm.model.dto.external.RapidApiLanguageDto;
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
public class LanguageIngestionService {

    private static final int MAX_PAGES = 100;
    private static final ParameterizedTypeReference<RapidApiPageResponse<RapidApiLanguageDto>> RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RapidApiClient rapidApiClient;
    private final LanguageMapper languageMapper;
    private final TransactionTemplate transactionTemplate;

    public int syncAllLanguages() {
        int page = 1;
        int totalPages = 1;
        int syncedCount = 0;

        while (page <= totalPages && page <= MAX_PAGES) {
            log.info("Fetching languages from RapidAPI page {}/{}", page, totalPages);
            RapidApiPageResponse<RapidApiLanguageDto> response =
                    rapidApiClient.get("/languages?page=" + page + "&limit=100", RESPONSE_TYPE);

            if (response == null || response.getData() == null || response.getData().isEmpty()) {
                break;
            }

            List<RapidApiLanguageDto> items = response.getData();
            transactionTemplate.executeWithoutResult(status -> {
                for (RapidApiLanguageDto dto : items) {
                    languageMapper.upsert(toEntity(dto));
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

        log.info("Synced {} languages from RapidAPI", syncedCount);
        return syncedCount;
    }

    private Language toEntity(RapidApiLanguageDto dto) {
        return Language.builder()
                .externalId(dto.getId())
                .name(dto.getName())
                .code(dto.getCode())
                .radioCount(dto.getRadioCount())
                .sourceCreatedAt(dto.getCreatedAt())
                .sourceUpdatedAt(dto.getUpdatedAt())
                .build();
    }
}
