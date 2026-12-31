package com.creditcard.application.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.creditcard.application.entity.Application;
import com.creditcard.application.entity.ApplicationStatus;
import com.creditcard.application.entity.Customer;
import com.creditcard.application.entity.DocumentType;
import com.creditcard.application.entity.EmploymentType;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ApplicationRepositoryTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Test
    void savesApplicationAsPendingAndFindsItByApplicationId() {
        Customer customer = customerRepository.save(customer("asha@example.com", "P1234567"));
        applicationRepository.saveAndFlush(new Application("APP-TEST-1", customer));

        Application found = applicationRepository.findByApplicationId("APP-TEST-1").orElseThrow();

        assertEquals(ApplicationStatus.PENDING, found.getStatus());
        assertEquals("asha@example.com", found.getCustomer().getEmail());
    }

    @Test
    void rejectsTwoCustomersWithTheSameDocument() {
        customerRepository.saveAndFlush(customer("first@example.com", "P7654321"));

        assertThrows(DataIntegrityViolationException.class,
                () -> customerRepository.saveAndFlush(customer("second@example.com", "P7654321")));
    }

    private Customer customer(String email, String documentNumber) {
        return new Customer("Asha Rao", email, "9876543210",
                EmploymentType.SALARIED, new BigDecimal("75000.00"), 1,
                DocumentType.PASSPORT, documentNumber);
    }
}