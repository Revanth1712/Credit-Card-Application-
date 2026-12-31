package com.creditcard.application.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum EmploymentType {
    @JsonProperty("Salaried") SALARIED,
    @JsonProperty("Self-Employed") SELF_EMPLOYED,
    @JsonProperty("Business") BUSINESS,
    @JsonProperty("Other") OTHER
}