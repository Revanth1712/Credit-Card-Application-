package com.creditflow.rating.repository;

import com.creditflow.rating.entity.CreditScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CreditScoreRepository
        extends JpaRepository<CreditScore, Long> {

    Optional<CreditScore> findByCustomerId(String customerId);

    boolean existsByCustomerId(String customerId);
}