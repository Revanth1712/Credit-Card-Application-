package com.creditcard.application.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.creditcard.application.entity.DocumentType;
import com.creditcard.application.entity.EmploymentType;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tools.jackson.databind.json.JsonMapper;

class ApplicationRequestTest {

    private static final String VALID_JSON = """
            {
              "fullName": "Asha Rao",
              "email": "Asha@Example.com",
              "phone": "+919876543210",
              "employmentType": "Self-Employed",
              "annualSalary": 75000,
              "existingCreditCards": 0,
              "documentType": "National ID",
              "documentNumber": " ab-12345 "
            }
            """;

    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsAndCleansWhatTheFormSends() {
        ApplicationRequest request = read(VALID_JSON);

        assertEquals(Set.of(), invalidFields(request));
        assertEquals(EmploymentType.SELF_EMPLOYED, request.employmentType());
        assertEquals(DocumentType.NATIONAL_ID, request.documentType());
        assertEquals("asha@example.com", request.email());
        assertEquals("AB-12345", request.documentNumber());
    }

    @Test
    void reportsEveryMissingField() {
        assertEquals(
                Set.of("fullName", "email", "phone", "employmentType", "annualSalary",
                        "existingCreditCards", "documentType", "documentNumber"),
                invalidFields(read("{}")));
    }

    @ParameterizedTest
    @CsvSource({
            "Asha Rao,          Al,           fullName",
            "Asha@Example.com,  not-an-email, email",
            "+919876543210,     12345,        phone",
            "75000,             0,            annualSalary",
            "' ab-12345 ',      A1,           documentNumber"
    })
    void rejectsBadValues(String goodValue, String badValue, String field) {
        assertEquals(Set.of(field), invalidFields(read(VALID_JSON.replace(goodValue, badValue))));
    }

    private ApplicationRequest read(String json) {
        return jsonMapper.readValue(json, ApplicationRequest.class);
    }

    private Set<String> invalidFields(ApplicationRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}