package com.saw.orbitalfm.controller;

import com.saw.orbitalfm.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/sync")
@Tag(name = "Sync", description = "Sync data from external sources")
@RequiredArgsConstructor
@Validated
public class SyncController {

    private final CountryIngestionService countryIngestionService;
    private final StateIngestionService stateIngestionService;
    private final CityIngestionService cityIngestionService;
    private final LanguageIngestionService languageIngestionService;
    private final GenreIngestionService genreIngestionService;
    private final StationIngestionService stationIngestionService;

    @PostMapping("/countries")
    @Operation(summary = "Sync all countries", description = "Fetch and sync all countries from the external API into the local database.")
    @ApiResponse(responseCode = "200", description = "Successfully synced all countries.")
    public ResponseEntity<Map<String, Object>> syncAllCountries() {
        return ResponseEntity.ok(Map.of("resource", "countries", "synced", countryIngestionService.syncAllCountries()));
    }

    @PostMapping("/states")
    @Operation(summary = "Sync all states", description = "Fetch and sync all states from the external API into the local database.")
    @ApiResponse(responseCode = "200", description = "Successfully synced all states.")
    public ResponseEntity<Map<String, Object>> syncAllStates() {
        return ResponseEntity.ok(Map.of("resource", "states", "synced", stateIngestionService.syncAllStates()));
    }

    @PostMapping("/cities")
    @Operation(summary = "Sync all cities", description = "Fetch and sync all cities from the external API into the local database.")
    @ApiResponse(responseCode = "200", description = "Successfully synced all cities.")
    public ResponseEntity<Map<String, Object>> syncAllCities() {
        return ResponseEntity.ok(Map.of("resource", "cities", "synced", cityIngestionService.syncAllCities()));
    }

    @PostMapping("/languages")
    @Operation(summary = "Sync all languages", description = "Fetch and sync all languages from the external API into the local database.")
    @ApiResponse(responseCode = "200", description = "Successfully synced all languages.")
    public ResponseEntity<Map<String, Object>> syncAllLanguages() {
        return ResponseEntity.ok(Map.of("resource", "languages", "synced", languageIngestionService.syncAllLanguages()));
    }

    @PostMapping("/genres")
    @Operation(summary = "Sync all genres", description = "Fetch and sync all genres from the external API into the local database.")
    @ApiResponse(responseCode = "200", description = "Successfully synced all genres.")
    public ResponseEntity<Map<String, Object>> syncAllGenres() {
        return ResponseEntity.ok(Map.of("resource", "genres", "synced", genreIngestionService.syncAllGenres()));
    }

    @PostMapping("/radios")
    @Operation(summary = "Sync stations (resumable)", description = "Fetch and sync stations in page chunks (default 250 pages) and refresh city radio counts. Stops gracefully on 429 quota limit.")
    @ApiResponse(responseCode = "200", description = "Station sync completed or paused gracefully.")
    public ResponseEntity<StationIngestionService.StationSyncResult> syncAllStations(
            @Parameter(description = "1-based page number to start from", example = "1")
            @RequestParam(value = "startPage", defaultValue = "1") @Min(1) int startPage,
            @Parameter(description = "Maximum number of pages to fetch in this run", example = "250")
            @RequestParam(value = "maxPages", defaultValue = "250") @Min(1) @Max(2000) int maxPages
    ) {
        return ResponseEntity.ok(stationIngestionService.syncStations(startPage, maxPages));
    }

    @PostMapping("/all")
    @Operation(summary = "Sync all resources", description = "Run full ingestion in dependency order: countries, states, cities, languages, genres, and stations.")
    @ApiResponse(responseCode = "200", description = "Successfully synced all resources.")
    public ResponseEntity<Map<String, Object>> syncAll() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("countries", countryIngestionService.syncAllCountries());
        summary.put("states", stateIngestionService.syncAllStates());
        summary.put("cities", cityIngestionService.syncAllCities());
        summary.put("languages", languageIngestionService.syncAllLanguages());
        summary.put("genres", genreIngestionService.syncAllGenres());
        summary.put("stations", stationIngestionService.syncAllStations());
        return ResponseEntity.ok(summary);
    }
}
