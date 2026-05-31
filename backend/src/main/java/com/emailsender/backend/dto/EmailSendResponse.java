package com.emailsender.backend.dto;

import java.util.List;

public record EmailSendResponse(
        int totalFound,
        int sentCount,
        int attachmentCount,
        List<FailedEmail> failedEmails,
        String message
) {
}
