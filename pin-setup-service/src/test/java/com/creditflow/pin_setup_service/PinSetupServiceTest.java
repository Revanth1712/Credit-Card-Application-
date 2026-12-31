package com.creditflow.pin_setup_service;

import com.creditflow.pin_setup_service.dto.PinSetupRequest;
import com.creditflow.pin_setup_service.repository.PinAuditRepository;
import com.creditflow.pin_setup_service.service.PinSetupService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PinSetupServiceTest {

    @Mock
    private PinAuditRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PinSetupService service;

    @Test
    void setupPin_mismatchedPins_throwsException() {
        PinSetupRequest request = new PinSetupRequest(
                "APP-1",
                "4532123456789012",
                "DOC-1",
                "1234",
                "5678",
                "9999"
        );

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.setupPin(request)
        );
        assertEquals("newPin and confirmPin must match", ex.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void getAuditLogs_returnsEmptyListWhenNoneExist() {
        when(repository.findByApplicationIdOrderByUpdatedAtDesc("APP-1"))
                .thenReturn(List.of());

        assertTrue(service.getAuditLogs("APP-1").isEmpty());
    }
}