package com.makc.bankrest.transfer.service;

import com.makc.bankrest.card.entity.Card;
import com.makc.bankrest.card.service.CardService;
import com.makc.bankrest.card.service.impl.CardServiceImpl;
import com.makc.bankrest.common.enums.CardStatus;
import com.makc.bankrest.common.exception.BusinessException;
import com.makc.bankrest.common.exception.InsufficientBalanceException;
import com.makc.bankrest.transfer.dto.TransferRequest;
import com.makc.bankrest.transfer.entity.Transfer;
import com.makc.bankrest.transfer.mapper.TransferMapper;
import com.makc.bankrest.transfer.repository.TransferRepository;
import com.makc.bankrest.transfer.service.impl.TransferServiceImpl;
import com.makc.bankrest.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private TransferRepository transferRepository;

    @Mock
    private TransferMapper transferMapper;

    @Mock
    private CardServiceImpl cardService;

    @InjectMocks
    private TransferServiceImpl transferService;

    @Test
    void transferBetweenOwnCards_shouldTransferSuccessfully() {
        User user = User.builder().id(1L).build();

        Card fromCard = Card.builder()
                .id(1L)
                .maskedNumber("**** **** **** 1111")
                .expiryDate(LocalDate.now().plusYears(1))
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(1000))
                .user(user)
                .build();

        Card toCard = Card.builder()
                .id(2L)
                .maskedNumber("**** **** **** 2222")
                .expiryDate(LocalDate.now().plusYears(1))
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(100))
                .user(user)
                .build();

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(200));

        when(cardService.getOwnedActiveCardForTransfer(1L, 1L)).thenReturn(fromCard);
        when(cardService.getOwnedActiveCardForTransfer(2L, 1L)).thenReturn(toCard);
        when(transferRepository.save(any(Transfer.class))).thenAnswer(invocation -> {
            Transfer transfer = invocation.getArgument(0);
            ReflectionTestUtils.setField(transfer, "id", 99L);
            return transfer;
        });

        assertDoesNotThrow(() -> transferService.transferBetweenOwnCards(request, 1L));

        assertEquals(BigDecimal.valueOf(800), fromCard.getBalance());
        assertEquals(BigDecimal.valueOf(300), toCard.getBalance());

        verify(transferRepository).save(any(Transfer.class));
        verify(transferMapper).toResponse(any(Transfer.class), eq(BigDecimal.valueOf(800)), eq(BigDecimal.valueOf(300)));
    }

    @Test
    void transferBetweenOwnCards_shouldThrow_whenSameCardUsed() {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(1L);
        request.setAmount(BigDecimal.valueOf(100));

        BusinessException ex =
                assertThrows(BusinessException.class, () -> {
                    transferService.transferBetweenOwnCards(request, 1L);
                });

        assertEquals("Source and destination cards must be different", ex.getMessage());
    }

    @Test
    void transferBetweenOwnCards_shouldThrow_whenInsufficientBalance() {
        User user = User.builder().id(1L).build();

        Card fromCard = Card.builder()
                .id(1L)
                .maskedNumber("**** **** **** 1111")
                .expiryDate(LocalDate.now().plusYears(1))
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(50))
                .user(user)
                .build();

        Card toCard = Card.builder()
                .id(2L)
                .maskedNumber("**** **** **** 2222")
                .expiryDate(LocalDate.now().plusYears(1))
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(100))
                .user(user)
                .build();

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(200));

        when(cardService.getOwnedActiveCardForTransfer(1L, 1L)).thenReturn(fromCard);
        when(cardService.getOwnedActiveCardForTransfer(2L, 1L)).thenReturn(toCard);

        assertThrows(InsufficientBalanceException.class,
                () -> transferService.transferBetweenOwnCards(request, 1L));
    }
}