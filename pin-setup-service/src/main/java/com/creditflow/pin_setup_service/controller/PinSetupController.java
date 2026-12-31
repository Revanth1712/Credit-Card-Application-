package com.creditflow.pin_setup_service.controller;

import com.creditflow.pin_setup_service.dto.PinSetupRequest;
import com.creditflow.pin_setup_service.dto.PinSetupResponse;
import com.creditflow.pin_setup_service.entity.PinAudit;
import com.creditflow.pin_setup_service.service.PinSetupService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pins")
public class PinSetupController {

    private final PinSetupService pinSetupService;

    public PinSetupController(PinSetupService pinSetupService) {
        this.pinSetupService = pinSetupService;
    }

    @PostMapping("/setup")
    public ResponseEntity<PinSetupResponse> setupPin(@Valid @RequestBody PinSetupRequest request) {
        return ResponseEntity.ok(pinSetupService.setupPin(request));
    }

    @GetMapping("/audit/{applicationId}")
    public ResponseEntity<List<PinAudit>> getAuditLogs(@PathVariable String applicationId) {
        return ResponseEntity.ok(pinSetupService.getAuditLogs(applicationId));
    }
}