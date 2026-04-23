package com.makc.bankrest.transfer.controller;

import com.makc.bankrest.security.SecurityUtils;
import com.makc.bankrest.transfer.dto.TransferRequest;
import com.makc.bankrest.transfer.dto.TransferResponse;
import com.makc.bankrest.transfer.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/transfers")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER','ADMIN')")
@Tag(name = "Transfers", description = "Transfers between user's own cards")
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    @Operation(summary = "Transfer money between current user's own cards")
    public ResponseEntity<TransferResponse> transferBetweenOwnCards(
            @Valid @RequestBody TransferRequest request
    ) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        TransferResponse response = transferService.transferBetweenOwnCards(request, currentUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}