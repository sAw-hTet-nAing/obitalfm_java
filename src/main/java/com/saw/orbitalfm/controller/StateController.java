package com.saw.orbitalfm.controller;

import com.saw.orbitalfm.model.State;
import com.saw.orbitalfm.model.api.ApiPageResponse;
import com.saw.orbitalfm.model.dto.request.PageRequest;
import com.saw.orbitalfm.service.StateService;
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
@RequestMapping("/api/v1/states")
@RequiredArgsConstructor
@Tag(name = "States", description = "Browse and search states")
public class StateController {
    private final StateService stateService;


    @GetMapping("/{countryId}")
    @Operation(summary = "Get all states by country ID", description = "Retrieve a paginated list of states for a specific country with optional search functionality.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved the list of states for the specified country.")
    public ResponseEntity<ApiPageResponse<State>> getStates(
            @Parameter(description = "Country ID to filter states", example = "1")
            @PathVariable(value = "countryId") Long countryId,
            @Parameter
            @RequestParam(value = "search", required = false) String search,
            @ParameterObject
            @Valid PageRequest page) {
        List<State> states = stateService.getAllStatesByCountryId(countryId, search, page);

        int total = stateService.countAllStatesByCountryId(countryId, search);
        long totalPages = (total + page.getSize() - 1L) / page.getSize();

        ApiPageResponse<State> response = ApiPageResponse.<State>builder().data(states).meta(ApiPageResponse.Meta.builder().page(page.getPage()).limit(page.getSize()).total(total).totalPages(totalPages).build()).build();
        return ResponseEntity.ok(response);
    }


}
