package com.saw.obitalfm.controller;

import com.saw.obitalfm.service.CityService;
import com.saw.obitalfm.model.City;
import com.saw.obitalfm.model.api.ApiPageResponse;
import com.saw.obitalfm.model.dto.request.PageRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cities")
@Tag(name = "Cities", description = "Browse and search cities")
@RequiredArgsConstructor
public class CityController {
    private final CityService cityService;


    @GetMapping("/{stateId}")
    @Operation(summary = "Get all cities by state ID", description = "Retrieve a paginated list of cities for a specific state with optional search functionality.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of cities for the specified state.")
    public ResponseEntity<ApiPageResponse<City>> getCities(
            @Parameter(description = "State ID to filter cities")
            @PathVariable(value = "stateId") Long stateId,
            @Parameter(description = "Search term for filtering cities")
            @RequestParam(value = "search", required = false) String search,
            @ParameterObject
            @Valid PageRequest page

    ) {

        List<City> cities = cityService.getAllCitiesByStateId(
                stateId, search, page
        );

        int total = cityService.countAllCitiesByStateId(stateId, search);
        long totalPages = (total + page.getSize() - 1L) / page.getSize();

        ApiPageResponse<City> response = ApiPageResponse.<City>builder()
                .data(cities)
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
