package com.creditcard.application.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.creditcard.application.dto.ApplicationRequest;
import com.creditcard.application.dto.ApplicationResponse;
import com.creditcard.application.service.ApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<ApplicationResponse> submit(@Valid @RequestBody ApplicationRequest request) {
        ApplicationResponse response = applicationService.submit(request);
        return ResponseEntity.created(URI.create("/api/v1/applications/" + response.applicationId()))
                .body(response);
    }

    @GetMapping("/{applicationId}")
    public ApplicationResponse getStatus(@PathVariable String applicationId) {
        return applicationService.getStatus(applicationId);
    }
}