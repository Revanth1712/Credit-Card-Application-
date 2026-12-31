package com.creditcard.application.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.creditcard.application.entity.Application;
import com.creditcard.application.entity.ApplicationStatus;
import com.creditcard.application.entity.CardType;
import com.creditcard.application.entity.Customer;
import com.creditcard.application.entity.DocumentType;
import com.creditcard.application.entity.EmploymentType;
import com.creditcard.application.repository.ApplicationRepository;
import com.creditcard.application.repository.CustomerRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CardApprovalListenerTest {

    private static final String APPROVED = """
            {"applicationId":"APP-DECISION-1","customerId":"CUS1001","status":"APPROVED",
             "cardType":"Platinum","creditLimit":40000,
             "maskedCardNumber":"XXXX-XXXX-XXXX-1234","decidedAt":"2026-12-31T13:00:00"}
            """;

    private static final String DOCUMENTS_REQUIRED = """
            {"applicationId":"APP-DECISION-1","customerId":"CUS1001","status":"ADDITIONAL_DOCUMENTS_REQUIRED",
             "cardType":null,"creditLimit":null,"maskedCardNumber":null,"decidedAt":"2026-12-31T13:00:00"}
            """;

    @Autowired
    private CardApprovalListener listener;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @BeforeEach
    void saveAPendingApplication() {
        Customer customer = customerRepository.save(new Customer("Kiran Das", "kiran@example.com", "9876543210",
                EmploymentType.SALARIED, new BigDecimal("250000.00"), 0, DocumentType.PASSPORT, "K1234567"));
        applicationRepository.saveAndFlush(new Application("APP-DECISION-1", customer));
    }

    @Test
    void recordsAnApproval() {
        listener.onCardApproval(APPROVED);

        assertEquals(ApplicationStatus.APPROVED, application().getStatus());
        assertEquals(CardType.PLATINUM, application().getCardType());
        assertEquals(0, new BigDecimal("40000").compareTo(application().getCreditLimit()));
    }

    @Test
    void recordsThatMoreDocumentsAreNeeded() {
        listener.onCardApproval(DOCUMENTS_REQUIRED);

        assertEquals(ApplicationStatus.ADDITIONAL_DOCUMENTS_REQUIRED, application().getStatus());
        assertNull(application().getCardType());
    }

    @Test
    void keepsTheFirstDecision() {
        listener.onCardApproval(APPROVED);
        listener.onCardApproval(DOCUMENTS_REQUIRED);

        assertEquals(ApplicationStatus.APPROVED, application().getStatus());
    }

    private Application application() {
        return applicationRepository.findByApplicationId("APP-DECISION-1").orElseThrow();
    }
}
