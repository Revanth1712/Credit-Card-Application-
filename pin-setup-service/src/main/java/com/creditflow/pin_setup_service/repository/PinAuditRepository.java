package com.creditflow.pin_setup_service.repository;

import com.creditflow.pin_setup_service.entity.PinAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PinAuditRepository extends JpaRepository<PinAudit, Long> {
    List<PinAudit> findByApplicationIdOrderByUpdatedAtDesc(String applicationId);
}