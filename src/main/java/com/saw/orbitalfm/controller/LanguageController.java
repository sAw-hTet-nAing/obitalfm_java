package com.saw.orbitalfm.controller;

import com.saw.orbitalfm.model.Language;
import com.saw.orbitalfm.model.api.ApiPageResponse;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import com.saw.orbitalfm.service.LanguageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/languages")
@RequiredArgsConstructor
@Tag(name = "Languages", description = "Browse and search languages")
public class LanguageController {

    private final LanguageService languageService;

    @GetMapping
    @Operation(summary = "Get all languages", description = "Retrieve a paginated list of languages with optional search functionality.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of languages.")
    public ResponseEntity<ApiPageResponse<Language>> getAll(
            @Parameter(description = "Search term for filtering languages by name or code")
            @RequestParam(value = "search", required = false) String search,
            @ParameterObject @Valid PageRequest page
    ) {
        List<Language> languages = languageService.getAll(search, page);
        int total = languageService.countAll(search);
        long totalPages = (total + page.getSize() - 1L) / page.getSize();

        ApiPageResponse<Language> response = ApiPageResponse.<Language>builder()
                .data(languages)
                .meta(ApiPageResponse.Meta.builder()
                        .page(page.getPage())
                        .limit(page.getSize())
                        .total(total)
                        .totalPages(totalPages)
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }
}
