package com.atl.shippingrequestservice.messaging.demo;

import jakarta.validation.constraints.NotBlank;

public record EmailDemoMessage(
        @NotBlank String recipient,
        @NotBlank String requestCode,
        @NotBlank String message
) {
}
