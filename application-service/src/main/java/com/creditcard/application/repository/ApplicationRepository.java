package com.creditcard.application.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.creditcard.application.entity.Application;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Optional<Application> findByApplicationId(String applicationId);

    @EntityGraph(attributePaths = "customer")
    List<Application> findTop50BySubmittedEventSentAtIsNullOrderById();

    @Transactional
    @Modifying
    @Query("update Application a set a.submittedEventSentAt = :sentAt where a.id = :id")
    void markSubmittedEventSent(@Param("id") Long id, @Param("sentAt") Instant sentAt);
}