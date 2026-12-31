package com.creditcard.application.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.creditcard.application.entity.Customer;
import com.creditcard.application.entity.DocumentType;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);

    boolean existsByDocumentTypeAndDocumentNumber(DocumentType documentType, String documentNumber);
}