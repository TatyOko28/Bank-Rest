package com.makc.bankrest.transfer.service.impl;

import com.makc.bankrest.card.entity.Card;
import com.makc.bankrest.card.service.CardService;
import com.makc.bankrest.common.enums.CardStatus;
import com.makc.bankrest.common.exception.BusinessException;
import com.makc.bankrest.common.exception.InsufficientBalanceException;
import com.makc.bankrest.transfer.dto.TransferRequest;
import com.makc.bankrest.transfer.dto.TransferResponse;
import com.makc.bankrest.transfer.entity.Transfer;
import com.makc.bankrest.transfer.mapper.TransferMapper;
import com.makc.bankrest.transfer.repository.TransferRepository;
import com.makc.bankrest.transfer.service.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Default implementation of transfer service.
 */
@Service
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final TransferRepository transferRepository;
    private final TransferMapper transferMapper;
    private final CardService cardService;

    /**
     * Transfers money between two active cards owned by the authenticated user.
     *
     * @param request transfer request
     * @param currentUserId authenticated user id
     * @return transfer response
     */
    @Override
    @Transactional
    public TransferResponse transferBetweenOwnCards(
            TransferRequest request,
            Long currentUserId
    ) {
        requireCurrentUserId(currentUserId);
        validateRequest(request);

        if (request.getFromCardId().equals(request.getToCardId())) {
            throw new BusinessException("Source and destination cards must be different");
        }

        Card fromCard = cardService.getOwnedActiveCardForTransfer(
                request.getFromCardId(),
                currentUserId
        );

        Card toCard = cardService.getOwnedActiveCardForTransfer(
                request.getToCardId(),
                currentUserId
        );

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
            throw new BusinessException("Transfer request must not be null");
        }

        if (request.getAmount() == null ||
                request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Transfer amount must be greater than zero");
        }
    }

    private void validateTransferBusinessRules(
            Card fromCard,
            Card toCard,
            BigDecimal amount
    ) {
        if (fromCard.getStatus() != CardStatus.ACTIVE) {
            throw new BusinessException("Source card is not active");
        }

        if (toCard.getStatus() != CardStatus.ACTIVE) {
            throw new BusinessException("Destination card is not active");
        }

        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance on source card");
        }
    }

    private void requireCurrentUserId(Long currentUserId) {
        if (currentUserId == null) {
            throw new BusinessException("Authenticated user not found");
        }
    }
}