package com.saw.orbitalfm.controller;

import com.saw.orbitalfm.model.Genre;
import com.saw.orbitalfm.model.api.ApiPageResponse;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import com.saw.orbitalfm.service.GenreService;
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
@RequestMapping("/api/v1/genres")
@RequiredArgsConstructor
@Tag(name = "Genres", description = "Browse and search genres")
public class GenreController {

    private final GenreService genreService;

    @GetMapping
    @Operation(summary = "Get all genres", description = "Retrieve a paginated list of genres with optional search functionality.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of genres.")
    public ResponseEntity<ApiPageResponse<Genre>> getAll(
            @Parameter(description = "Search term for filtering genres by name or slug")
            @RequestParam(value = "search", required = false) String search,
            @ParameterObject @Valid PageRequest page
    ) {
        List<Genre> genres = genreService.getAll(search, page);
        int total = genreService.countAll(search);
        long totalPages = (total + page.getSize() - 1L) / page.getSize();

        ApiPageResponse<Genre> response = ApiPageResponse.<Genre>builder()
                .data(genres)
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
