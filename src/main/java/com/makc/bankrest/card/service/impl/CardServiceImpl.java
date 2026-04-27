package com.makc.bankrest.card.service.impl;

import com.makc.bankrest.blockrequest.service.CardBlockRequestService;
import com.makc.bankrest.card.dto.*;
import com.makc.bankrest.card.entity.Card;
import com.makc.bankrest.card.mapper.CardMapper;
import com.makc.bankrest.card.repository.CardRepository;
import com.makc.bankrest.card.service.CardSecurityService;
import com.makc.bankrest.card.service.CardService;
import com.makc.bankrest.card.specification.CardSpecification;
import com.makc.bankrest.common.enums.CardStatus;
import com.makc.bankrest.common.exception.BusinessException;
import com.makc.bankrest.common.exception.CardExpiredException;
import com.makc.bankrest.common.exception.ResourceNotFoundException;
import com.makc.bankrest.user.entity.User;
import com.makc.bankrest.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Default implementation of card management service.
 */
@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardMapper cardMapper;
    private final CardSecurityService cardSecurityService;
    private final CardBlockRequestService cardBlockRequestService;

    /**
     * Creates a new bank card for a user.
     *
     * @param request card creation request
     * @return created card response
     */
    @Override
    @Transactional
    public CardResponse createCard(CreateCardRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + request.getUserId()));

        validateExpiryDate(request.getExpiryDate());

        String normalizedNumber = cardSecurityService.normalize(request.getCardNumber());
        String encryptedNumber = cardSecurityService.encrypt(normalizedNumber);
        String maskedNumber = cardSecurityService.mask(normalizedNumber);

        Card card = Card.builder()
                .encryptedNumber(encryptedNumber)
                .maskedNumber(maskedNumber)
                .ownerName(request.getOwnerName())
                .expiryDate(request.getExpiryDate())
                .status(CardStatus.ACTIVE)
                .balance(request.getInitialBalance())
                .user(user)
                .build();

        return cardMapper.toResponse(cardRepository.save(card));
    }

    /**
     * Returns all cards for admin with filters and pagination.
     *
     * @param filter card filters
     * @param pageable pagination information
     * @return page of card responses
     */
    @Override
    @Transactional(readOnly = true)
    public Page<CardResponse> getAllCardsForAdmin(CardFilterRequest filter, Pageable pageable) {
        return cardRepository.findAll(CardSpecification.withFilters(filter, null), pageable)
                .map(cardMapper::toResponse);
    }

    /**
     * Returns card by id for admin.
     *
     * @param cardId card id
     * @return card response
     */
    @Override
    @Transactional(readOnly = true)
    public CardResponse getCardByIdForAdmin(Long cardId) {
        return cardMapper.toResponse(findCardByIdOrThrow(cardId));
    }

    /**
     * Returns current user's cards with filters and pagination.
     *
     * @param filter card filters
     * @param pageable pagination information
     * @param currentUserId authenticated user id
     * @return page of cards
     */
    @Override
    @Transactional(readOnly = true)
    public Page<CardResponse> getMyCards(
            CardFilterRequest filter,
            Pageable pageable,
            Long currentUserId
    ) {
        requireCurrentUserId(currentUserId);

        return cardRepository.findAll(CardSpecification.withFilters(filter, currentUserId), pageable)
                .map(cardMapper::toResponse);
    }

    /**
     * Returns current user's card by id.
     *
     * @param cardId card id
     * @param currentUserId authenticated user id
     * @return card response
     */
    @Override
    @Transactional(readOnly = true)
    public CardResponse getMyCard(Long cardId, Long currentUserId) {
        requireCurrentUserId(currentUserId);
        return cardMapper.toResponse(findCardByIdAndUserIdOrThrow(cardId, currentUserId));
    }

    /**
     * Returns current user's card balance.
     *
     * @param cardId card id
     * @param currentUserId authenticated user id
     * @return card balance response
     */
    @Override
    @Transactional(readOnly = true)
    public CardBalanceResponse getMyCardBalance(Long cardId, Long currentUserId) {
        requireCurrentUserId(currentUserId);
        return cardMapper.toBalanceResponse(findCardByIdAndUserIdOrThrow(cardId, currentUserId));
    }

    /**
     * Updates card status.
     *
     * @param cardId card id
     * @param request status update request
     * @return updated card response
     */
    @Override
    @Transactional
    public CardResponse updateCardStatus(Long cardId, UpdateCardStatusRequest request) {
        Card card = findCardByIdOrThrow(cardId);

        if (isExpired(card.getExpiryDate())) {
            card.setStatus(CardStatus.EXPIRED);
            throw new CardExpiredException("Expired card status cannot be changed");
        }

        card.setStatus(request.getStatus());
        return cardMapper.toResponse(cardRepository.save(card));
    }

    /**
     * Blocks a card.
     *
     * @param cardId card id
     * @return blocked card response
     */
    @Override
    @Transactional
    public CardResponse blockCard(Long cardId) {
        Card card = findCardByIdOrThrow(cardId);
        card.setStatus(CardStatus.BLOCKED);
        return cardMapper.toResponse(cardRepository.save(card));
    }

    /**
     * Activates a card if it is not expired.
     *
     * @param cardId card id
     * @return activated card response
     */
    @Override
    @Transactional
    public CardResponse activateCard(Long cardId) {
        Card card = findCardByIdOrThrow(cardId);

        if (isExpired(card.getExpiryDate())) {
            card.setStatus(CardStatus.EXPIRED);
            throw new CardExpiredException("Expired card cannot be activated");
        }

        card.setStatus(CardStatus.ACTIVE);
        return cardMapper.toResponse(cardRepository.save(card));
    }

    /**
     * Deletes a card.
     *
     * @param cardId card id
     */
    @Override
    @Transactional
    public void deleteCard(Long cardId) {
        cardRepository.delete(findCardByIdOrThrow(cardId));
    }

    /**
     * Creates a block request for current user's card.
     *
     * @param cardId card id
     * @param currentUserId authenticated user id
     * @param request block request body
     * @return card response
     */
    @Override
    @Transactional
    public CardResponse requestBlockCard(
            Long cardId,
            Long currentUserId,
            CardBlockRequest request
    ) {
        requireCurrentUserId(currentUserId);

        String reason = request != null ? request.getReason() : null;
        cardBlockRequestService.createRequest(cardId, currentUserId, reason);

        return cardMapper.toResponse(findCardByIdAndUserIdOrThrow(cardId, currentUserId));
    }

    /**
     * Returns active card owned by user for transfer operation.
     *
     * @param cardId card id
     * @param currentUserId authenticated user id
     * @return active owned card
     */
    @Override
    @Transactional(readOnly = true)
    public Card getOwnedActiveCardForTransfer(Long cardId, Long currentUserId) {
        requireCurrentUserId(currentUserId);

        Card card = findCardByIdAndUserIdOrThrow(cardId, currentUserId);

        if (isExpired(card.getExpiryDate())) {
            throw new CardExpiredException("Card is expired");
        }

        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new BusinessException("Card must be active for transfer");
        }

        return card;
    }

    private Card findCardByIdOrThrow(Long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));
    }

    private Card findCardByIdAndUserIdOrThrow(Long cardId, Long userId) {
        return cardRepository.findByIdAndUserId(cardId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Card not found for current user with id: " + cardId));
    }

    private void requireCurrentUserId(Long currentUserId) {
        if (currentUserId == null) {
            throw new BusinessException("Authenticated user not found");
        }
    }

    private void validateExpiryDate(LocalDate expiryDate) {
        if (expiryDate == null || expiryDate.isBefore(LocalDate.now())) {
            throw new BusinessException("Expiry date must not be in the past");
        }
    }

    private boolean isExpired(LocalDate expiryDate) {
        return expiryDate.isBefore(LocalDate.now());
    }
}