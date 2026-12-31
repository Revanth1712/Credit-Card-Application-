package com.creditcard.application.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum DocumentType {
    @JsonProperty("National ID") NATIONAL_ID,
    @JsonProperty("Passport") PASSPORT,
    @JsonProperty("Other Government ID") OTHER_GOVERNMENT_ID
}