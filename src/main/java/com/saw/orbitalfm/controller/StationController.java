package com.saw.orbitalfm.controller;

import com.saw.orbitalfm.model.Station;
import com.saw.orbitalfm.model.StationStream;
import com.saw.orbitalfm.model.api.ApiPageResponse;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import com.saw.orbitalfm.model.dto.response.StationDetailResponse;
import com.saw.orbitalfm.service.StationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stations")
@RequiredArgsConstructor
@Validated
@Tag(name = "Stations", description = "Discover, search, and play radio stations")
public class StationController {

    private final StationService stationService;

    @GetMapping
    @Operation(summary = "Search and filter stations", description = "Retrieve a paginated list of active radio stations with optional filters.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved stations.")
    public ResponseEntity<ApiPageResponse<Station>> getAll(
            @Parameter(description = "Search term matching station name or alias")
            @RequestParam(value = "search", required = false) String search,
            @Parameter(description = "ISO country code filter", example = "US")
            @RequestParam(value = "countryCode", required = false) String countryCode,
            @Parameter(description = "External city ID filter")
            @RequestParam(value = "cityExternalId", required = false) Long cityExternalId,
            @Parameter(description = "Genre keyword filter", example = "jazz")
            @RequestParam(value = "genre", required = false) String genre,
            @Parameter(description = "Language code filter", example = "en")
            @RequestParam(value = "languageCode", required = false) String languageCode,
            @ParameterObject @Valid PageRequest page
    ) {
        List<Station> stations = stationService.getAll(search, countryCode, cityExternalId, genre, languageCode, page);
        int total = stationService.countAll(search, countryCode, cityExternalId, genre, languageCode);
        return ResponseEntity.ok(buildPageResponse(stations, total, page));
    }

    @GetMapping("/leaderboard")
    @Operation(summary = "Get station leaderboard", description = "Retrieve active stations ordered by global popularity or country-specific popularity.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved station leaderboard.")
    public ResponseEntity<ApiPageResponse<Station>> getLeaderboard(
            @Parameter(description = "Optional ISO country code for country-level popularity ranking", example = "JP")
            @RequestParam(value = "countryCode", required = false) String countryCode,
            @ParameterObject @Valid PageRequest page
    ) {
        List<Station> stations = stationService.getLeaderboard(countryCode, page);
        int total = stationService.countLeaderboard(countryCode);
        return ResponseEntity.ok(buildPageResponse(stations, total, page));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find nearby stations", description = "Retrieve active stations within a radius (km) of the given coordinates.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved nearby stations.")
    public ResponseEntity<ApiPageResponse<Station>> getNearby(
            @Parameter(description = "Latitude (-90 to 90)", example = "35.6762")
            @RequestParam("latitude") @DecimalMin("-90.0") @DecimalMax("90.0") double latitude,
            @Parameter(description = "Longitude (-180 to 180)", example = "139.6503")
            @RequestParam("longitude") @DecimalMin("-180.0") @DecimalMax("180.0") double longitude,
            @Parameter(description = "Search radius in kilometers (1 to 500)", example = "50")
            @RequestParam(value = "radiusKm", defaultValue = "50") @Min(1) @Max(500) double radiusKm,
            @ParameterObject @Valid PageRequest page
    ) {
        List<Station> stations = stationService.getNearby(latitude, longitude, radiusKm, page);
        int total = stationService.countNearby(latitude, longitude, radiusKm);
        return ResponseEntity.ok(buildPageResponse(stations, total, page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get station details", description = "Retrieve a station along with its streams and languages.")
    @ApiResponse(responseCode = "200", description = "Station found.")
    @ApiResponse(responseCode = "404", description = "Station not found.")
    public ResponseEntity<StationDetailResponse> getById(
            @Parameter(description = "Internal station ID", example = "1")
            @PathVariable("id") Long id
    ) {
        return stationService.getDetailById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/streams")
    @Operation(summary = "Get station streams", description = "Retrieve paginated audio streams for a specific station.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved station streams.")
    public ResponseEntity<ApiPageResponse<StationStream>> getStreams(
            @Parameter(description = "Internal station ID", example = "1")
            @PathVariable("id") Long id,
            @ParameterObject @Valid PageRequest page
    ) {
        List<StationStream> streams = stationService.getStreamsByStationId(id, page);
        int total = stationService.countStreamsByStationId(id);
        return ResponseEntity.ok(buildPageResponse(streams, total, page));
    }

    private <T> ApiPageResponse<T> buildPageResponse(List<T> data, int total, PageRequest page) {
        long totalPages = (total + page.getSize() - 1L) / page.getSize();
        return ApiPageResponse.<T>builder()
                .data(data)
                .meta(ApiPageResponse.Meta.builder()
                        .page(page.getPage())
                        .limit(page.getSize())
                        .total(total)
                        .totalPages(totalPages)
                        .build())
                .build();
    }
}
