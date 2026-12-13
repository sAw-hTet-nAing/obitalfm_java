package com.saw.obitalfm.controller;

import com.saw.obitalfm.model.Country;
import com.saw.obitalfm.model.api.ApiPageResponse;
import com.saw.obitalfm.model.dto.request.PageRequest;
import com.saw.obitalfm.service.CountryService;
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

}
