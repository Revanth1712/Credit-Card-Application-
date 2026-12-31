package com.creditcard.application.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.creditcard.application.entity.Customer;
import com.creditcard.application.entity.DocumentType;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByDocumentTypeAndDocumentNumber(DocumentType documentType, String documentNumber);
}