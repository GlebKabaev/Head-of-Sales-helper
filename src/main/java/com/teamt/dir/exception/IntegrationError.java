package com.teamt.dir.exception;

import java.time.OffsetDateTime;

public record IntegrationError(
        String system,
        String endpoint,
        int status,
        String message,
        String responseBody,
        OffsetDateTime timestamp
) {}