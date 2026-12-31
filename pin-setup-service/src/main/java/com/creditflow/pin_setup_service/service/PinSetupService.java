package com.creditflow.pin_setup_service.service;

import com.creditflow.pin_setup_service.dto.PinSetupRequest;
import com.creditflow.pin_setup_service.dto.PinSetupResponse;
import com.creditflow.pin_setup_service.entity.PinAudit;
import com.creditflow.pin_setup_service.repository.PinAuditRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PinSetupService {

    private final PinAuditRepository repository;
    private final PasswordEncoder passwordEncoder;

    public PinSetupService(PinAuditRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public PinSetupResponse setupPin(PinSetupRequest request) {
        PinAudit audit = new PinAudit();
        audit.setApplicationId(request.applicationId());
        audit.setMaskedCardNumber(maskCardNumber(request.cardNumber()));
        audit.setPinHash(passwordEncoder.encode(request.newPin()));
        audit.setAction("PIN_SETUP");

        PinAudit saved = repository.save(audit);

        return new PinSetupResponse(
                saved.getApplicationId(),
                saved.getMaskedCardNumber(),
                "SUCCESS",
                "PIN set securely",
                saved.getUpdatedAt()
        );
    }

    public List<PinAudit> getAuditLogs(String applicationId) {
        return repository.findByApplicationIdOrderByUpdatedAtDesc(applicationId);
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return "XXXX";
        return "XXXX-XXXX-XXXX-" + cardNumber.substring(cardNumber.length() - 4);
    }
}