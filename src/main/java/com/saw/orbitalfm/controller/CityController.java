package com.saw.orbitalfm.controller;

import com.saw.orbitalfm.model.City;
import com.saw.orbitalfm.model.api.ApiPageResponse;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import com.saw.orbitalfm.model.dto.response.CityBeaconResponse;
import com.saw.orbitalfm.service.CityService;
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


    @GetMapping("/globe")
    @Operation(summary = "Get cities within a geographical bounding box", description = "Retrieve a list of cities that fall within the specified latitude and longitude boundaries, with an optional limit on the number of results returned.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of cities within the specified geographical bounding box.")
    public ResponseEntity<ApiPageResponse<CityBeaconResponse>> getGlobeCities(
            @Parameter(description = "Minimum latitude of the bounding box")
            @RequestParam(value = "minLat", required = false) Double minLat,
            @Parameter(description = "Maximum latitude of the bounding box")
            @RequestParam(value = "maxLat", required = false) Double maxLat,
            @Parameter(description = "Minimum longitude of the bounding box")
            @RequestParam(value = "minLon", required = false) Double minLon,
            @Parameter(description = "Maximum longitude of the bounding box")
            @RequestParam(value = "maxLon", required = false) Double maxLon,
            @Parameter(description = "Maximum number of cities to return (default is 100, max is 500)")
            @RequestParam(value = "limit", required = false, defaultValue = "250") Integer limit
    ) {
        List<CityBeaconResponse> beacons = cityService.getGlobeCities(minLat, maxLat, minLon, maxLon, limit);

        ApiPageResponse<CityBeaconResponse> response = ApiPageResponse.<CityBeaconResponse>builder()
                .data(beacons)
                .meta(ApiPageResponse.Meta.builder()
                        .page(1)
                        .limit(limit)
                        .total(beacons.size())
                        .totalPages(beacons.isEmpty() ? 0 : 1)
                        .build())
                .build();

        return ResponseEntity.ok(response);

    }

    @GetMapping("/popular")
    @Operation(summary = "Get popular cities by station popularity", description = "Retrieve top cities ranked by total global popularity of their active radio stations.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved popular cities.")
    public ResponseEntity<ApiPageResponse<CityBeaconResponse>> getPopularCities(
            @Parameter(description = "Maximum number of cities to return (1-100)")
            @RequestParam(value = "limit", required = false, defaultValue = "12") Integer limit
    ) {
        int safeLimit = Math.clamp(limit != null ? limit : 12, 1, 100);
        List<CityBeaconResponse> cities = cityService.getPopularCities(safeLimit);

        ApiPageResponse<CityBeaconResponse> response = ApiPageResponse.<CityBeaconResponse>builder()
                .data(cities)
                .meta(ApiPageResponse.Meta.builder()
                        .page(1)
                        .limit(safeLimit)
                        .total(cities.size())
                        .totalPages(cities.isEmpty() ? 0 : 1)
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }
}
