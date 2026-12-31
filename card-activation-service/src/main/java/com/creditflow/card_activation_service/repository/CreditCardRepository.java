package com.creditflow.card_activation_service.repository;

import com.creditflow.card_activation_service.entity.CreditCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CreditCardRepository extends JpaRepository<CreditCard, Long> {
    boolean existsByApplicationId(String applicationId);
    boolean existsByCardNumber(String cardNumber);
    Optional<CreditCard> findByApplicationId(String applicationId);
    Optional<CreditCard> findByCardNumber(String cardNumber);
}