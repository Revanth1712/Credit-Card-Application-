package com.creditcard.application.service;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.creditcard.application.dto.ApplicationRequest;
import com.creditcard.application.dto.ApplicationResponse;
import com.creditcard.application.entity.Application;
import com.creditcard.application.entity.ApplicationStatus;
import com.creditcard.application.entity.CardType;
import com.creditcard.application.entity.Customer;
import com.creditcard.application.exception.ApplicationNotFoundException;
import com.creditcard.application.exception.DuplicateApplicationException;
import com.creditcard.application.kafka.CardApprovalEvent;
import com.creditcard.application.repository.ApplicationRepository;
import com.creditcard.application.repository.CustomerRepository;

@Service
public class ApplicationService {

    private final CustomerRepository customerRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationIdGenerator idGenerator;

    public ApplicationService(CustomerRepository customerRepository,
                              ApplicationRepository applicationRepository,
                              ApplicationIdGenerator idGenerator) {
        this.customerRepository = customerRepository;
        this.applicationRepository = applicationRepository;
        this.idGenerator = idGenerator;
    }

    @Transactional
    public ApplicationResponse submit(ApplicationRequest request) {
        if (alreadyApplied(request)) {
            throw new DuplicateApplicationException();
        }
        Customer customer = customerRepository.save(toCustomer(request));
        Application application = applicationRepository.save(
                new Application(idGenerator.generate(), customer));
        return ApplicationResponse.from(application);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getStatus(String applicationId) {
        return applicationRepository.findByApplicationId(applicationId)
                .map(ApplicationResponse::from)
                .orElseThrow(() -> new ApplicationNotFoundException(applicationId));
    }

    @Transactional
    public void recordDecision(CardApprovalEvent event) {
        Application application = applicationRepository.findByApplicationId(event.applicationId())
                .orElseThrow(() -> new ApplicationNotFoundException(event.applicationId()));
        if (application.getStatus() != ApplicationStatus.PENDING) {
            return; // Kafka can deliver a message twice, and the first decision stands
        }
        ApplicationStatus decision = ApplicationStatus.valueOf(event.status());
        CardType cardType = event.cardType() == null
                ? null
                : CardType.valueOf(event.cardType().toUpperCase(Locale.ROOT));
        application.recordDecision(decision, event.creditScore(), cardType, event.creditLimit());
    }

    private boolean alreadyApplied(ApplicationRequest request) {
        return customerRepository.existsByEmail(request.email())
                || customerRepository.existsByDocumentTypeAndDocumentNumber(
                        request.documentType(), request.documentNumber());
    }

    private Customer toCustomer(ApplicationRequest request) {
        return new Customer(request.fullName(), request.email(), request.phone(),
                request.employmentType(), request.annualSalary(), request.existingCreditCards(),
                request.documentType(), request.documentNumber());
    }
}