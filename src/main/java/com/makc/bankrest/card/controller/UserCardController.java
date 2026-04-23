package com.makc.bankrest.card.controller;

import com.makc.bankrest.card.dto.CardBalanceResponse;
import com.makc.bankrest.card.dto.CardBlockRequest;
import com.makc.bankrest.card.dto.CardFilterRequest;
import com.makc.bankrest.card.dto.CardResponse;
import com.makc.bankrest.card.service.CardService;
import com.makc.bankrest.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/cards")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER','ADMIN')")
@Tag(name = "User Cards", description = "User cards API")
public class UserCardController {

    private final CardService cardService;

    @GetMapping
    @Operation(summary = "Get current user cards with filters and pagination")
    public ResponseEntity<Page<CardResponse>> getMyCards(
            @ModelAttribute CardFilterRequest filter,
            Pageable pageable
    ) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        return ResponseEntity.ok(cardService.getMyCards(filter, pageable, currentUserId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get current user card by id")
    public ResponseEntity<CardResponse> getMyCard(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        return ResponseEntity.ok(cardService.getMyCard(id, currentUserId));
    }

    @GetMapping("/{id}/balance")
    @Operation(summary = "Get current user card balance")
    public ResponseEntity<CardBalanceResponse> getMyCardBalance(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        return ResponseEntity.ok(cardService.getMyCardBalance(id, currentUserId));
    }

    @PostMapping("/{id}/block-request")
    @Operation(summary = "Request card blocking")
    public ResponseEntity<CardResponse> requestBlockCard(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) CardBlockRequest request
    ) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        return ResponseEntity.ok(cardService.requestBlockCard(id, currentUserId, request));
    }
}