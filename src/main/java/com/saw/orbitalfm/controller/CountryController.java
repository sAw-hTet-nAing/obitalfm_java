package com.saw.orbitalfm.controller;

import com.saw.orbitalfm.model.Country;
import com.saw.orbitalfm.model.api.ApiPageResponse;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import com.saw.orbitalfm.service.CountryService;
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
@RequestMapping("/api/v1/countries")
@RequiredArgsConstructor
@Tag(name = "Countries", description = "Browse and search countries")
public class CountryController {

    private final CountryService countryService;

    @GetMapping
    @Operation(summary = "Get all countries", description = "Retrieve a paginated list of countries with optional search functionality.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of countries.")
    public ResponseEntity<ApiPageResponse<Country>> getAll(

            @Parameter(description = "Search term for filtering countries") @RequestParam(value = "search", required = false) String search,
            @ParameterObject @Valid PageRequest page
    ) {
        List<Country> countries = countryService.getAll(search, page);

        int total = countryService.countAll(search);
        long totalPages = (total + page.getSize() - 1L) / page.getSize();

        ApiPageResponse<Country> response = ApiPageResponse.<Country>builder()
                .data(countries)
                .meta(ApiPageResponse.Meta.builder()
                        .page(page.getPage())
                        .limit(page.getSize())
                        .total(total)
                        .totalPages(totalPages)
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/popular")
    @Operation(summary = "Get popular countries by station popularity", description = "Retrieve top countries ranked by total global popularity of their active radio stations.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved popular countries.")
    public ResponseEntity<ApiPageResponse<Country>> getPopularCountries(
            @Parameter(description = "Maximum number of countries to return (1-50)")
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit
    ) {
        int safeLimit = Math.clamp(limit != null ? limit : 10, 1, 50);
        List<Country> countries = countryService.getPopularCountries(safeLimit);

        ApiPageResponse<Country> response = ApiPageResponse.<Country>builder()
                .data(countries)
                .meta(ApiPageResponse.Meta.builder()
                        .page(1)
                        .limit(safeLimit)
                        .total(countries.size())
                        .totalPages(countries.isEmpty() ? 0 : 1)
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }

}
