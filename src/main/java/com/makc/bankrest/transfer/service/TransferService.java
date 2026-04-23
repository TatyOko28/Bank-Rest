package com.makc.bankrest.transfer.service;

import com.makc.bankrest.card.entity.Card;
import com.makc.bankrest.card.service.CardService;
import com.makc.bankrest.common.enums.CardStatus;
import com.makc.bankrest.common.exception.InsufficientBalanceException;
import com.makc.bankrest.transfer.dto.TransferRequest;
import com.makc.bankrest.transfer.dto.TransferResponse;
import com.makc.bankrest.transfer.entity.Transfer;
import com.makc.bankrest.transfer.mapper.TransferMapper;
import com.makc.bankrest.transfer.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final TransferRepository transferRepository;
    private final TransferMapper transferMapper;
    private final CardService cardService;

    @Transactional
    public TransferResponse transferBetweenOwnCards(TransferRequest request, Long currentUserId) {
        requireCurrentUserId(currentUserId);
        validateRequest(request);

        if (request.getFromCardId().equals(request.getToCardId())) {
            throw new IllegalArgumentException("Source and destination cards must be different");
        }

        Card fromCard = cardService.getOwnedActiveCardForTransfer(request.getFromCardId(), currentUserId);
        Card toCard = cardService.getOwnedActiveCardForTransfer(request.getToCardId(), currentUserId);

        validateTransferBusinessRules(fromCard, toCard, request.getAmount());

        BigDecimal newSourceBalance = fromCard.getBalance().subtract(request.getAmount());
        BigDecimal newDestinationBalance = toCard.getBalance().add(request.getAmount());

        fromCard.setBalance(newSourceBalance);
        toCard.setBalance(newDestinationBalance);

        Transfer transfer = Transfer.builder()
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(request.getAmount())
                .build();

        Transfer savedTransfer = transferRepository.save(transfer);

        return transferMapper.toResponse(
                savedTransfer,
                newSourceBalance,
                newDestinationBalance
        );
    }

    private void validateRequest(TransferRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Transfer request must not be null");
        }

        if (request.getFromCardId() == null) {
            throw new IllegalArgumentException("Source card id must not be null");
        }

        if (request.getToCardId() == null) {
            throw new IllegalArgumentException("Destination card id must not be null");
        }

        if (request.getAmount() == null) {
            throw new IllegalArgumentException("Transfer amount must not be null");
        }

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero");
        }
    }

    private void validateTransferBusinessRules(Card fromCard, Card toCard, BigDecimal amount) {
        if (fromCard.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalStateException("Source card is not active");
        }

        if (toCard.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalStateException("Destination card is not active");
        }

        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance on source card");
        }
    }

    private void requireCurrentUserId(Long currentUserId) {
        if (currentUserId == null) {
            throw new IllegalStateException("Authenticated user not found");
        }
    }
}