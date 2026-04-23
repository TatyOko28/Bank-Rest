package com.makc.bankrest.card.repository;

import com.makc.bankrest.card.entity.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long>, JpaSpecificationExecutor<Card> {

    Optional<Card> findByIdAndUserId(Long id, Long userId);

    Page<Card> findAllByUserId(Long userId, Pageable pageable);

    boolean existsByEncryptedNumber(String encryptedNumber);
}