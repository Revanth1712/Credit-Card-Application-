package com.creditcard.application.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class GlobalExceptionHandlerTest {

    private static final String URL = "/api/v1/applications";

    private static final String VALID_JSON = """
            {
              "fullName": "Ravi Kumar",
              "email": "ravi@example.com",
              "phone": "9876543210",
              "employmentType": "Salaried",
              "annualSalary": 75000,
              "existingCreditCards": 0,
              "documentType": "Passport",
              "documentNumber": "R1234567"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void namesEachInvalidField() throws Exception {
        submit(VALID_JSON.replace("ravi@example.com", "not-an-email").replace("9876543210", "123"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("Enter a valid email address"))
                .andExpect(jsonPath("$.errors.phone").value("Enter a valid phone number"));
    }

    @Test
    void rejectsAnUnknownDropdownValue() throws Exception {
        submit(VALID_JSON.replace("Salaried", "Astronaut"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or has an invalid value"));
    }

    @Test
    void explainsADuplicateApplication() throws Exception {
        submit(VALID_JSON).andExpect(status().isCreated());
        submit(VALID_JSON)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("An application already exists for this email or identity document"));
    }

    @Test
    void explainsAnUnknownApplicationId() throws Exception {
        mockMvc.perform(get(URL + "/APP-UNKNOWN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No application found with ID APP-UNKNOWN"));
    }

    @Test
    void usesTheSameFormatForAWrongHttpMethod() throws Exception {
        mockMvc.perform(delete(URL))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.message").value("Method Not Allowed"));
    }

    private ResultActions submit(String json) throws Exception {
        return mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
