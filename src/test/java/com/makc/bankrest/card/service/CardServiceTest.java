package com.makc.bankrest.card.service;

import com.makc.bankrest.card.dto.CreateCardRequest;
import com.makc.bankrest.card.dto.UpdateCardStatusRequest;
import com.makc.bankrest.card.entity.Card;
import com.makc.bankrest.card.mapper.CardMapper;
import com.makc.bankrest.card.repository.CardRepository;
import com.makc.bankrest.card.service.impl.CardServiceImpl;
import com.makc.bankrest.common.enums.CardStatus;
import com.makc.bankrest.common.enums.Role;
import com.makc.bankrest.common.exception.CardExpiredException;
import com.makc.bankrest.user.entity.User;
import com.makc.bankrest.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CardMapper cardMapper;

    @Mock
    private com.makc.bankrest.blockrequest.service.CardBlockRequestService cardBlockRequestService;

    private CardSecurityService cardSecurityService;

    private CardServiceImpl cardService;;

    @BeforeEach
    void setUp() {
        cardSecurityService = new CardSecurityService(
                "12345678901234567890123456789012",
                "deadbeefcafebabe"
        );

        cardService = new CardServiceImpl(
                cardRepository,
                userRepository,
                cardMapper,
                cardSecurityService,
                cardBlockRequestService
        );
    }

    @Test
    void createCard_shouldCreateCardSuccessfully() {
        User user = User.builder()
                .id(1L)
                .username("john")
                .email("john@mail.com")
                .password("encoded")
                .role(Role.USER)
                .build();

        CreateCardRequest request = new CreateCardRequest();
        request.setUserId(1L);
        request.setCardNumber("4111111111111111");
        request.setOwnerName("John Doe");
        request.setExpiryDate(LocalDate.now().plusYears(2));
        request.setInitialBalance(BigDecimal.valueOf(500.00));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> {
            Card card = invocation.getArgument(0);
            card.setId(10L);
            return card;
        });

        assertDoesNotThrow(() -> cardService.createCard(request));

        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void updateCardStatus_shouldSetBlockedStatus() {
        User user = User.builder()
                .id(1L)
                .username("john")
                .email("john@mail.com")
                .password("encoded")
                .role(Role.USER)
                .build();

        Card card = Card.builder()
                .id(1L)
                .encryptedNumber("enc")
                .maskedNumber("**** **** **** 1111")
                .ownerName("John Doe")
                .expiryDate(LocalDate.now().plusYears(1))
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(100))
                .user(user)
                .build();

        UpdateCardStatusRequest request = new UpdateCardStatusRequest();
        request.setStatus(CardStatus.BLOCKED);

        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() -> cardService.updateCardStatus(1L, request));
        assertEquals(CardStatus.BLOCKED, card.getStatus());
    }

    @Test
    void activateCard_shouldThrowException_whenCardExpired() {
        User user = User.builder()
                .id(1L)
                .username("john")
                .email("john@mail.com")
                .password("encoded")
                .role(Role.USER)
                .build();

        Card card = Card.builder()
                .id(2L)
                .encryptedNumber("enc")
                .maskedNumber("**** **** **** 2222")
                .ownerName("John Doe")
                .expiryDate(LocalDate.now().minusDays(1))
                .status(CardStatus.BLOCKED)
                .balance(BigDecimal.valueOf(100))
                .user(user)
                .build();

        when(cardRepository.findById(2L)).thenReturn(Optional.of(card));

        CardExpiredException exception =
                assertThrows(CardExpiredException.class, () -> cardService.activateCard(2L));

        assertEquals("Expired card cannot be activated", exception.getMessage());
        assertEquals(CardStatus.EXPIRED, card.getStatus());
    }
}