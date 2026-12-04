package com.viatech.showTalk.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;



import com.viatech.showTalk.DTO.ProgramRequest;
import com.viatech.showTalk.DTO.ProgramResponse;

import com.viatech.showTalk.entites.Status;
import com.viatech.showTalk.service.ProgramService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/programs")
public class ProgramController {


    private final ProgramService programService;

    public ProgramController(ProgramService programService) {
        this.programService = programService;
    }


    @Operation(summary = "Create a program")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "201", description = "Program created")
    @PostMapping
    // JWT stores ROLE_MODERATOR in the scope claim. Spring Security default JWT converter adds the prefix SCOPE_,
    // so the resulting authority is SCOPE_ROLE_MODERATOR
    @PreAuthorize("hasAuthority('SCOPE_ROLE_MODERATOR')")
    public ResponseEntity<ProgramResponse> createProgram(

            //valid check the validation annotations of the dto, requestBody converts json object from front to a java object (ProgramRequest)
            @Valid @RequestBody ProgramRequest request,
            //access to the authenticated JWT and its claims
            @AuthenticationPrincipal Jwt jwt) {

        Long moderatorId = jwt.getClaim("userId");

        ProgramResponse response =
                programService.createProgram(request, moderatorId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @Operation(summary = "List programs with pagination and optional status")
    @ApiResponse(responseCode = "200", description = "Page of programs")
    @GetMapping
    public ResponseEntity<Page<ProgramResponse>> getPrograms(@RequestParam(required = false) Status status,
                                                             @PageableDefault(size = 20, sort = {"startTime", "id"})  @ParameterObject Pageable pageable) {

        Page<ProgramResponse> response;

        if (status == null) {
            response = programService.getPrograms(pageable);
        } else {
            response = programService.searchProgramsByStatus(status, pageable);
        }

        return ResponseEntity.ok(response);
    }


    @Operation(summary = "Update your program")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Program updated")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_MODERATOR')")
    public ResponseEntity<ProgramResponse> updateProgram(
            @PathVariable Long id,
            @Valid @RequestBody ProgramRequest request , @AuthenticationPrincipal Jwt jwt) {

        ProgramResponse response = programService.updateProgram(id, request , jwt.getClaim("userId"));
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get a program")
    @ApiResponse(responseCode = "200", description = "Program details")
    @GetMapping("/{id}")
    public ResponseEntity<ProgramResponse> getProgram(@PathVariable Long id) {
        ProgramResponse program = programService.getProgram(id);
        return ResponseEntity.ok(program);
    }


    @Operation(summary = "Delete your program")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "204", description = "Program deleted; no response body", content = @Content)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_MODERATOR')")
    public ResponseEntity<Void> deleteProgram(@PathVariable Long id , @AuthenticationPrincipal Jwt jwt) {

        programService.deleteProgram(id , jwt.getClaim("userId"));

        return ResponseEntity.noContent().build();
    }



}
