package com.creditcard.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.creditcard.application.dto.ApplicationRequest;
import com.creditcard.application.dto.ApplicationResponse;
import com.creditcard.application.entity.Application;
import com.creditcard.application.entity.Customer;
import com.creditcard.application.exception.ApplicationNotFoundException;
import com.creditcard.application.exception.DuplicateApplicationException;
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