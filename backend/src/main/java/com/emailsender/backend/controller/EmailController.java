package com.emailsender.backend.controller;

import com.emailsender.backend.dto.EmailSendResponse;
import com.emailsender.backend.service.EmailService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Validated
@RestController
@RequestMapping("/api/email")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping(value = "/send-excel", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EmailSendResponse> sendFromExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam("subject") @NotBlank String subject,
            @RequestParam("message") @NotBlank String message,
            @RequestParam(value = "messageHtml", required = false) String messageHtml,
            @RequestParam(value = "attachments", required = false) MultipartFile[] attachments
    ) {
        return ResponseEntity.ok(emailService.sendFromExcel(file, subject, message, messageHtml, attachments));
    }
}
