
package com.campusfind.claimservice.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.campusfind.claimservice.models.Claim;
import com.campusfind.claimservice.models.ClaimStatus;
import com.campusfind.claimservice.service.ClaimService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(
    name = "Claims",
    description = "Manage claims submitted by students for lost or found items"
)
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    @Operation(
        summary = "Submit a new claim",
        description = "Creates a claim for an existing item. The item is verified through communication with Item Service using OpenFeign."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Claim successfully created"),
        @ApiResponse(responseCode = "400", description = "Invalid claim data"),
        @ApiResponse(responseCode = "404", description = "Referenced item does not exist")
    })
    public ResponseEntity<Claim> createClaim(@Valid @RequestBody Claim claim) {
        return ResponseEntity.status(201).body(claimService.createClaim(claim));
    }

    @GetMapping
    @Operation(
        summary = "Retrieve all claims",
        description = "Returns the complete list of claims stored in the database."
    )
    @ApiResponse(responseCode = "200", description = "Claims successfully retrieved")
    public ResponseEntity<List<Claim>> getAllClaims() {
        return ResponseEntity.ok(claimService.getAllClaims());
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Retrieve a claim by ID",
        description = "Finds a specific claim using its unique MongoDB identifier."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Claim successfully retrieved"),
        @ApiResponse(responseCode = "404", description = "Claim not found")
    })
    public ResponseEntity<Claim> getClaimById(
            @Parameter(description = "Unique identifier of the claim", example = "6b181ff1cf2a80a2167dcd82")
            @PathVariable String id) {
        return ResponseEntity.ok(claimService.getClaimById(id));
    }

    @GetMapping("/item/{itemId}")
    @Operation(
        summary = "Retrieve claims for an item",
        description = "Returns all claims associated with a specific item ID."
    )
    @ApiResponse(responseCode = "200", description = "Claims successfully retrieved")
    public ResponseEntity<List<Claim>> getClaimsByItemId(
            @Parameter(description = "ID of the item", example = "1")
            @PathVariable Long itemId) {
        return ResponseEntity.ok(claimService.getClaimsByItemId(itemId));
    }

    @GetMapping("/student")
    @Operation(
        summary = "Retrieve claims by student email",
        description = "Returns all claims submitted using the specified student email address."
    )
    @ApiResponse(responseCode = "200", description = "Claims successfully retrieved")
    public ResponseEntity<List<Claim>> getClaimsByStudentEmail(
            @Parameter(description = "Email address of the student", example = "student@iit.tn")
            @RequestParam String email) {
        return ResponseEntity.ok(claimService.getClaimsByStudentEmail(email));
    }

    @PutMapping("/{id}/status")
    @Operation(
        summary = "Update claim status",
        description = "Changes the status of an existing claim, for example to APPROVED or REJECTED."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Claim status successfully updated"),
        @ApiResponse(responseCode = "404", description = "Claim not found")
    })
    public ResponseEntity<Claim> updateClaimStatus(
            @Parameter(description = "Unique identifier of the claim")
            @PathVariable String id,

            @Parameter(description = "New status of the claim", example = "APPROVED")
            @RequestParam ClaimStatus status) {
        return ResponseEntity.ok(claimService.updateClaimStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete a claim",
        description = "Permanently deletes a claim using its unique identifier."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Claim successfully deleted"),
        @ApiResponse(responseCode = "404", description = "Claim not found")
    })
    public ResponseEntity<Void> deleteClaim(
            @Parameter(description = "Unique identifier of the claim")
            @PathVariable String id) {
        claimService.deleteClaim(id);
        return ResponseEntity.noContent().build();
    }
}
