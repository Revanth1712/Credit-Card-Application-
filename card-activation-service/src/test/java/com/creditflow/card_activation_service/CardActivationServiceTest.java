package com.creditflow.card_activation_service;
import com.creditflow.card_activation_service.dto.CardApprovalEvent;
import com.creditflow.card_activation_service.dto.CreditScoreEvent;
import com.creditflow.card_activation_service.entity.CreditCard;
import com.creditflow.card_activation_service.kafka.CardApprovalProducer;
import com.creditflow.card_activation_service.repository.CreditCardRepository;
import com.creditflow.card_activation_service.service.CardActivationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardActivationServiceTest {

    @Mock
    private CreditCardRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private CardApprovalProducer producer;

    @InjectMocks
    private CardActivationService service;

    @Test
    void processCreditScoreEvent_score500_approvesPlatinum() {
        CreditScoreEvent event = new CreditScoreEvent("APP-1", "CUST-1", "DOC-1", 500);
        when(repository.existsByApplicationId("APP-1")).thenReturn(false);
        when(repository.existsByCardNumber(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed-pin");
        when(repository.save(any(CreditCard.class))).thenAnswer(inv -> inv.getArgument(0));

        service.processCreditScoreEvent(event);

        ArgumentCaptor<CreditCard> cardCaptor = ArgumentCaptor.forClass(CreditCard.class);
        verify(repository).save(cardCaptor.capture());
        CreditCard saved = cardCaptor.getValue();

        assertEquals("APPROVED", saved.getStatus());
        assertEquals("Platinum", saved.getCardType());
        assertEquals(new BigDecimal("40000"), saved.getCreditLimit());
        assertNotNull(saved.getCardNumber());
        assertEquals("hashed-pin", saved.getPinHash());
        verify(producer).publish(any(CardApprovalEvent.class));
    }

    @Test
    void processCreditScoreEvent_score50_requiresAdditionalDocuments() {
        CreditScoreEvent event = new CreditScoreEvent("APP-2", "CUST-2", "DOC-2", 50);
        when(repository.existsByApplicationId("APP-2")).thenReturn(false);
        when(repository.save(any(CreditCard.class))).thenAnswer(inv -> inv.getArgument(0));

        service.processCreditScoreEvent(event);

        ArgumentCaptor<CreditCard> cardCaptor = ArgumentCaptor.forClass(CreditCard.class);
        verify(repository).save(cardCaptor.capture());
        CreditCard saved = cardCaptor.getValue();

        assertEquals("ADDITIONAL_DOCUMENTS_REQUIRED", saved.getStatus());
        assertNull(saved.getCardType());
        assertNull(saved.getCreditLimit());
        verify(producer).publish(any(CardApprovalEvent.class));
    }

    @Test
    void verifyTempPin_allFieldsMatch_returnsTrue() {
        CreditCard card = new CreditCard();
        card.setApplicationId("APP-1");
        card.setCardNumber("4532123456789012");
        card.setIdentityDocumentId("DOC-1");
        card.setPinHash("hashed-pin");

        when(repository.findByApplicationId("APP-1")).thenReturn(Optional.of(card));
        when(passwordEncoder.matches("1234", "hashed-pin")).thenReturn(true);

        assertTrue(service.verifyTempPin("APP-1", "4532123456789012", "DOC-1", "1234"));
    }

    @Test
    void verifyTempPin_wrongIdentityDocumentId_returnsFalse() {
        CreditCard card = new CreditCard();
        card.setApplicationId("APP-1");
        card.setCardNumber("4532123456789012");
        card.setIdentityDocumentId("DOC-1");
        card.setPinHash("hashed-pin");

        when(repository.findByApplicationId("APP-1")).thenReturn(Optional.of(card));

        assertFalse(service.verifyTempPin("APP-1", "4532123456789012", "WRONG-DOC", "1234"));
    }
}