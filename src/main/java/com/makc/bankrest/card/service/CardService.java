package com.makc.bankrest.card.service;

import com.makc.bankrest.blockrequest.service.CardBlockRequestService;
import com.makc.bankrest.card.dto.*;
import com.makc.bankrest.card.entity.Card;
import com.makc.bankrest.card.mapper.CardMapper;
import com.makc.bankrest.card.repository.CardRepository;
import com.makc.bankrest.card.specification.CardSpecification;
import com.makc.bankrest.common.enums.CardStatus;
import com.makc.bankrest.user.entity.User;
import com.makc.bankrest.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardMapper cardMapper;
    private final CardSecurityService cardSecurityService;
    private final CardBlockRequestService cardBlockRequestService;

    @Transactional
    public CardResponse createCard(CreateCardRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + request.getUserId()));

        validateExpiryDate(request.getExpiryDate());

        String normalizedNumber = cardSecurityService.normalize(request.getCardNumber());
        String encryptedNumber = cardSecurityService.encrypt(normalizedNumber);
        String maskedNumber = cardSecurityService.mask(normalizedNumber);

        Card card = Card.builder()
                .encryptedNumber(encryptedNumber)
                .maskedNumber(maskedNumber)
                .ownerName(request.getOwnerName())
                .expiryDate(request.getExpiryDate())
                .status(resolveInitialStatus(request.getExpiryDate()))
                .balance(request.getInitialBalance())
                .user(user)
                .build();

        Card savedCard = cardRepository.save(card);
        refreshExpiredStatus(savedCard);

        return cardMapper.toResponse(savedCard);
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getAllCardsForAdmin(CardFilterRequest filter, Pageable pageable) {
        return cardRepository.findAll(CardSpecification.withFilters(filter, null), pageable)
                .map(card -> {
                    refreshExpiredStatusIfNeeded(card);
                    return cardMapper.toResponse(card);
                });
    }

    @Transactional(readOnly = true)
    public CardResponse getCardByIdForAdmin(Long cardId) {
        Card card = findCardByIdOrThrow(cardId);
        refreshExpiredStatusIfNeeded(card);
        return cardMapper.toResponse(card);
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getMyCards(CardFilterRequest filter, Pageable pageable, Long currentUserId) {
        requireCurrentUserId(currentUserId);

        return cardRepository.findAll(CardSpecification.withFilters(filter, currentUserId), pageable)
                .map(card -> {
                    refreshExpiredStatusIfNeeded(card);
                    return cardMapper.toResponse(card);
                });
    }

    @Transactional(readOnly = true)
    public CardResponse getMyCard(Long cardId, Long currentUserId) {
        requireCurrentUserId(currentUserId);

        Card card = findCardByIdAndUserIdOrThrow(cardId, currentUserId);
        refreshExpiredStatusIfNeeded(card);
        return cardMapper.toResponse(card);
    }

    @Transactional(readOnly = true)
    public CardBalanceResponse getMyCardBalance(Long cardId, Long currentUserId) {
        requireCurrentUserId(currentUserId);

        Card card = findCardByIdAndUserIdOrThrow(cardId, currentUserId);
        refreshExpiredStatusIfNeeded(card);
        return cardMapper.toBalanceResponse(card);
    }

    @Transactional
    public CardResponse updateCardStatus(Long cardId, UpdateCardStatusRequest request) {
        Card card = findCardByIdOrThrow(cardId);

        if (isExpired(card.getExpiryDate())) {
            card.setStatus(CardStatus.EXPIRED);
        } else {
            card.setStatus(request.getStatus());
        }

        Card updatedCard = cardRepository.save(card);
        return cardMapper.toResponse(updatedCard);
    }

    @Transactional
    public CardResponse blockCard(Long cardId) {
        Card card = findCardByIdOrThrow(cardId);
        card.setStatus(CardStatus.BLOCKED);
        return cardMapper.toResponse(cardRepository.save(card));
    }

    @Transactional
    public CardResponse activateCard(Long cardId) {
        Card card = findCardByIdOrThrow(cardId);

        if (isExpired(card.getExpiryDate())) {
            card.setStatus(CardStatus.EXPIRED);
            throw new IllegalStateException("Expired card cannot be activated");
        }

        card.setStatus(CardStatus.ACTIVE);
        return cardMapper.toResponse(cardRepository.save(card));
    }

    @Transactional
    public void deleteCard(Long cardId) {
        Card card = findCardByIdOrThrow(cardId);
        cardRepository.delete(card);
    }

    @Transactional
    public CardResponse requestBlockCard(Long cardId, Long currentUserId, com.makc.bankrest.card.dto.CardBlockRequest request) {
        requireCurrentUserId(currentUserId);

        String reason = request != null ? request.getReason() : null;
        cardBlockRequestService.createRequest(cardId, currentUserId, reason);

        Card card = findCardByIdAndUserIdOrThrow(cardId, currentUserId);
        return cardMapper.toResponse(card);
    }

    @Transactional(readOnly = true)
    public Card getOwnedActiveCardForTransfer(Long cardId, Long currentUserId) {
        requireCurrentUserId(currentUserId);

        Card card = findCardByIdAndUserIdOrThrow(cardId, currentUserId);
        refreshExpiredStatusIfNeeded(card);

        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalStateException("Card must be active for transfer");
        }

        return card;
    }

    private Card findCardByIdOrThrow(Long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found with id: " + cardId));
    }

    private Card findCardByIdAndUserIdOrThrow(Long cardId, Long userId) {
        return cardRepository.findByIdAndUserId(cardId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found for current user with id: " + cardId));
    }

    private void requireCurrentUserId(Long currentUserId) {
        if (currentUserId == null) {
            throw new IllegalStateException("Authenticated user not found");
        }
    }

    private void validateExpiryDate(LocalDate expiryDate) {
        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date must not be null");
        }

        if (expiryDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Expiry date must not be in the past");
        }
    }

    private CardStatus resolveInitialStatus(LocalDate expiryDate) {
        return isExpired(expiryDate) ? CardStatus.EXPIRED : CardStatus.ACTIVE;
    }

    private boolean isExpired(LocalDate expiryDate) {
        return expiryDate.isBefore(LocalDate.now());
    }

    private void refreshExpiredStatus(Card card) {
        if (isExpired(card.getExpiryDate()) && card.getStatus() != CardStatus.EXPIRED) {
            card.setStatus(CardStatus.EXPIRED);
            cardRepository.save(card);
        }
    }

    private void refreshExpiredStatusIfNeeded(Card card) {
        if (isExpired(card.getExpiryDate()) && card.getStatus() != CardStatus.EXPIRED) {
            card.setStatus(CardStatus.EXPIRED);
        }
    }
}