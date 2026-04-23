package com.makc.bankrest.card.controller;

import com.makc.bankrest.card.dto.CardFilterRequest;
import com.makc.bankrest.card.dto.CardResponse;
import com.makc.bankrest.card.dto.CreateCardRequest;
import com.makc.bankrest.card.dto.UpdateCardStatusRequest;
import com.makc.bankrest.card.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/cards")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Cards", description = "Admin cards management API")
public class AdminCardController {

    private final CardService cardService;

    @PostMapping
    @Operation(summary = "Create a new card")
    public ResponseEntity<CardResponse> createCard(@Valid @RequestBody CreateCardRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.createCard(request));
    }

    @GetMapping
    @Operation(summary = "Get all cards with filters and pagination")
    public ResponseEntity<Page<CardResponse>> getAllCards(
            @ModelAttribute CardFilterRequest filter,
            Pageable pageable
    ) {
        return ResponseEntity.ok(cardService.getAllCardsForAdmin(filter, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get card by id")
    public ResponseEntity<CardResponse> getCardById(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.getCardByIdForAdmin(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update card status")
    public ResponseEntity<CardResponse> updateCardStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCardStatusRequest request
    ) {
        return ResponseEntity.ok(cardService.updateCardStatus(id, request));
    }

    @PatchMapping("/{id}/block")
    @Operation(summary = "Block card")
    public ResponseEntity<CardResponse> blockCard(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.blockCard(id));
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Activate card")
    public ResponseEntity<CardResponse> activateCard(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.activateCard(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete card")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }
}