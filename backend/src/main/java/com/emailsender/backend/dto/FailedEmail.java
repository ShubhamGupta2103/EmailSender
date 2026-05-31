package com.emailsender.backend.dto;

public record FailedEmail(
        String email,
        String reason
) {
}
