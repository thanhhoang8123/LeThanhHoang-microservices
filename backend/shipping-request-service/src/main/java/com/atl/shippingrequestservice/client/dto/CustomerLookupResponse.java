package com.atl.shippingrequestservice.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerLookupResponse(Long id, Status status) {

    public enum Status {
        ACTIVE,
        INACTIVE
    }
}
