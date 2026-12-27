package com.saw.obitalfm.controller;


import com.saw.obitalfm.service.CountryIngestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/sync")
@Tag(name = "Sync", description = "Sync data from external sources")
@RequiredArgsConstructor
public class SyncController {
    private final CountryIngestionService countryIngestionService;


    @PostMapping("/countries")
    @Operation(summary = "Sync all countries", description = "Fetch and sync all countries from the external API into the local database.")
    @ApiResponse(responseCode = "200", description = "Successfully synced all countries.")
    public ResponseEntity<Map<String, Object>> syncAllCountries() {
        int count = countryIngestionService.syncAllCountries();
        return ResponseEntity.ok(Map.of("count", count));
    }
}
