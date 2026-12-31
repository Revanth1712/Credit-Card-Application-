package com.creditcard.application.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.creditcard.application.entity.Application;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Optional<Application> findByApplicationId(String applicationId);
}