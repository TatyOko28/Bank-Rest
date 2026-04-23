package com.makc.bankrest.blockrequest.service;

import com.makc.bankrest.blockrequest.entity.CardBlockRequest;
import com.makc.bankrest.blockrequest.repository.CardBlockRequestRepository;
import com.makc.bankrest.card.entity.Card;
import com.makc.bankrest.card.repository.CardRepository;
import com.makc.bankrest.common.enums.BlockRequestStatus;
import com.makc.bankrest.common.enums.CardStatus;
import com.makc.bankrest.common.exception.BusinessException;
import com.makc.bankrest.common.exception.ResourceNotFoundException;
import com.makc.bankrest.user.entity.User;
import com.makc.bankrest.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CardBlockRequestService {

    private final CardBlockRequestRepository cardBlockRequestRepository;
    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    @Transactional
    public CardBlockRequest createRequest(Long cardId, Long userId, String reason) {
        Card card = cardRepository.findByIdAndUserId(cardId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Card not found for current user with id: " + cardId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId));

        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new BusinessException("Card is already blocked");
        }

        if (cardBlockRequestRepository.existsByCardIdAndStatus(cardId, BlockRequestStatus.PENDING)) {
            throw new BusinessException("A pending block request already exists for this card");
        }

        CardBlockRequest request = CardBlockRequest.builder()
                .card(card)
                .requestedBy(user)
                .status(BlockRequestStatus.PENDING)
                .reason(reason)
                .build();

        return cardBlockRequestRepository.save(request);
    }

    @Transactional
    public CardBlockRequest approveRequest(Long requestId) {
        CardBlockRequest request = cardBlockRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Block request not found with id: " + requestId));

        if (request.getStatus() != BlockRequestStatus.PENDING) {
            throw new BusinessException("Only pending block requests can be approved");
        }

        Card card = request.getCard();
        card.setStatus(CardStatus.BLOCKED);

        request.setStatus(BlockRequestStatus.APPROVED);
        cardRepository.save(card);

        return cardBlockRequestRepository.save(request);
    }

    @Transactional
    public CardBlockRequest rejectRequest(Long requestId) {
        CardBlockRequest request = cardBlockRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Block request not found with id: " + requestId));

        if (request.getStatus() != BlockRequestStatus.PENDING) {
            throw new BusinessException("Only pending block requests can be rejected");
        }

        request.setStatus(BlockRequestStatus.REJECTED);
        return cardBlockRequestRepository.save(request);
    }

    @Transactional(readOnly = true)
    public List<CardBlockRequest> getMyRequests(Long userId) {
        return cardBlockRequestRepository.findAllByRequestedById(userId);
    }

    @Transactional(readOnly = true)
    public List<CardBlockRequest> getPendingRequests() {
        return cardBlockRequestRepository.findAllByStatus(BlockRequestStatus.PENDING);
    }
}