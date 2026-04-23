package com.makc.bankrest.blockrequest.repository;

import com.makc.bankrest.blockrequest.entity.CardBlockRequest;
import com.makc.bankrest.common.enums.BlockRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CardBlockRequestRepository extends JpaRepository<CardBlockRequest, Long> {

    boolean existsByCardIdAndStatus(Long cardId, BlockRequestStatus status);

    Optional<CardBlockRequest> findTopByCardIdOrderByCreatedAtDesc(Long cardId);

    List<CardBlockRequest> findAllByRequestedById(Long userId);

    List<CardBlockRequest> findAllByStatus(BlockRequestStatus status);
}