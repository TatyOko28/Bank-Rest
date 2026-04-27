package com.makc.bankrest.card.service;

import com.makc.bankrest.card.dto.*;
import com.makc.bankrest.card.entity.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for card management operations.
 */
public interface CardService {

    CardResponse createCard(CreateCardRequest request);

    Page<CardResponse> getAllCardsForAdmin(CardFilterRequest filter, Pageable pageable);

    CardResponse getCardByIdForAdmin(Long cardId);

    Page<CardResponse> getMyCards(CardFilterRequest filter, Pageable pageable, Long currentUserId);

    CardResponse getMyCard(Long cardId, Long currentUserId);

    CardBalanceResponse getMyCardBalance(Long cardId, Long currentUserId);

    CardResponse updateCardStatus(Long cardId, UpdateCardStatusRequest request);

    CardResponse blockCard(Long cardId);

    CardResponse activateCard(Long cardId);

    void deleteCard(Long cardId);

    CardResponse requestBlockCard(Long cardId, Long currentUserId, CardBlockRequest request);

    Card getOwnedActiveCardForTransfer(Long cardId, Long currentUserId);
}