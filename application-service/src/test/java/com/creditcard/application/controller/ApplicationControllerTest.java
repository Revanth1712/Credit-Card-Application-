package com.creditcard.application.controller;

import static org.hamcrest.Matchers.matchesPattern;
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

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApplicationControllerTest {

    private static final String URL = "/api/v1/applications";

    private static final String VALID_JSON = """
            {
              "fullName": "Asha Rao",
              "email": "asha@example.com",
              "phone": "9876543210",
              "employmentType": "Salaried",
              "annualSalary": 75000,
              "existingCreditCards": 0,
              "documentType": "Passport",
              "documentNumber": "P1234567"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void submitsAnApplicationAndReturnsItsStatus() throws Exception {
        String body = submit(VALID_JSON)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.applicationId", matchesPattern("APP-\\d{8}-[2-9A-HJ-NP-Z]{10}")))
                .andExpect(jsonPath("$.customerId", matchesPattern("CUS\\d+")))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        String applicationId = JsonPath.read(body, "$.applicationId");

        mockMvc.perform(get(URL + "/" + applicationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").value(applicationId))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void rejectsASecondApplicationFromTheSameCustomer() throws Exception {
        submit(VALID_JSON).andExpect(status().isCreated());
        submit(VALID_JSON).andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidDetails() throws Exception {
        submit(VALID_JSON.replace("asha@example.com", "not-an-email")).andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForAnUnknownApplication() throws Exception {
        mockMvc.perform(get(URL + "/APP-UNKNOWN")).andExpect(status().isNotFound());
    }

    private ResultActions submit(String json) throws Exception {
        return mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}