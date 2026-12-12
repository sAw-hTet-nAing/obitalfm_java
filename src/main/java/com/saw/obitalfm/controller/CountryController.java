package com.saw.obitalfm.controller;

import com.saw.obitalfm.model.Country;
import com.saw.obitalfm.model.api.ApiPageResponse;
import com.saw.obitalfm.model.dto.request.PageRequest;
import com.saw.obitalfm.service.CountryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/countries")
@RequiredArgsConstructor
public class CountryController {

    private final CountryService countryService;

    @GetMapping
    public ResponseEntity<ApiPageResponse<Country>> getAll(@RequestParam(value = "search", required = false) String search,
                                                           @Valid PageRequest pageRequest
    ) {
        List<Country> countries = countryService.getAll(search, pageRequest);

        ApiPageResponse<Country> response = ApiPageResponse.<Country>builder()
                .data(countries)
                .meta(ApiPageResponse.Meta.builder()
                        .page(1)
                        .limit(countries.size())
                        .total(countries.size())
                        .totalPages(1)
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }

}
