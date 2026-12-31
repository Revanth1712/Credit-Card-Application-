package com.creditflow.pin_setup_service.service;

import com.creditflow.pin_setup_service.dto.PinSetupRequest;
import com.creditflow.pin_setup_service.dto.PinSetupResponse;
import com.creditflow.pin_setup_service.entity.PinAudit;
import com.creditflow.pin_setup_service.repository.PinAuditRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class PinSetupService {

    private final PinAuditRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final RestClient restClient;

    public PinSetupService(PinAuditRepository repository,
                           PasswordEncoder passwordEncoder,
                           @Value("${card.activation.url:http://localhost:8083}") String cardActivationUrl) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.restClient = RestClient.builder()
                .baseUrl(cardActivationUrl)
                .build();
    }

    @Transactional
    public PinSetupResponse setupPin(PinSetupRequest request) {
        if (!request.newPin().equals(request.confirmPin())) {
            throw new IllegalArgumentException("newPin and confirmPin must match");
        }

        boolean verified = verifyTempPinWithCardService(
                request.applicationId(),
                request.cardNumber(),
                request.identityDocumentId(),
                request.tempPin()
        );
        if (!verified) {
            throw new IllegalArgumentException("Invalid applicationId, cardNumber, identityDocumentId, or temporary PIN");
        }

        String action = repository.findByApplicationIdOrderByUpdatedAtDesc(request.applicationId()).isEmpty()
                ? "PIN_SETUP"
                : "PIN_CHANGED";

        PinAudit audit = new PinAudit();
        audit.setApplicationId(request.applicationId());
        audit.setMaskedCardNumber(maskCardNumber(request.cardNumber()));
        audit.setPinHash(passwordEncoder.encode(request.newPin()));
        audit.setAction(action);

        PinAudit saved = repository.save(audit);

        return new PinSetupResponse(
                saved.getApplicationId(),
                saved.getMaskedCardNumber(),
                "SUCCESS",
                action.equals("PIN_SETUP") ? "PIN set securely" : "PIN changed securely",
                saved.getUpdatedAt()
        );
    }

    public List<PinAudit> getAuditLogs(String applicationId) {
        return repository.findByApplicationIdOrderByUpdatedAtDesc(applicationId);
    }

    private boolean verifyTempPinWithCardService(String applicationId,
                                                 String cardNumber,
                                                 String identityDocumentId,
                                                 String tempPin) {
        Map<String, Object> response = restClient.post()
                .uri("/api/cards/verify-temp-pin")
                .body(Map.of(
                        "applicationId", applicationId,
                        "cardNumber", cardNumber,
                        "identityDocumentId", identityDocumentId,
                        "tempPin", tempPin
                ))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return response != null && Boolean.TRUE.equals(response.get("verified"));
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return "XXXX";
        return "XXXX-XXXX-XXXX-" + cardNumber.substring(cardNumber.length() - 4);
    }
}