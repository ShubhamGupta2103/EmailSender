package com.emailsender.backend.service;

import com.emailsender.backend.dto.EmailSendResponse;
import com.emailsender.backend.dto.FailedEmail;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class EmailService {

    private final ExcelEmailReader excelEmailReader;
    private final JavaMailSender mailSender;
    private final String fromEmail;
    private final String appPassword;

    public EmailService(
            ExcelEmailReader excelEmailReader,
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String fromEmail,
            @Value("${spring.mail.password:}") String appPassword
    ) {
        this.excelEmailReader = excelEmailReader;
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
        this.appPassword = appPassword;
    }

    public EmailSendResponse sendFromExcel(
            MultipartFile file,
            String subject,
            String message,
            String messageHtml,
            MultipartFile[] attachments
    ) {
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("Please enter an email subject.");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Please enter an email message.");
        }

        if (appPassword == null || appPassword.isBlank()) {
            throw new IllegalArgumentException("Gmail app password is missing. Set EMAIL_APP_PASSWORD before starting Spring Boot.");
        }

        Set<String> emails = excelEmailReader.readEmails(file);
        List<MultipartFile> validAttachments = validAttachments(attachments);
        List<FailedEmail> failedEmails = new ArrayList<>();

        for (String email : emails) {
            try {
                sendEmail(email, subject.trim(), message.trim(), messageHtml, validAttachments);
            } catch (Exception exception) {
                failedEmails.add(new FailedEmail(email, rootMessage(exception)));
            }
        }

        int sentCount = emails.size() - failedEmails.size();
        String responseMessage = "Sent " + sentCount + " of " + emails.size() + " emails.";

        return new EmailSendResponse(emails.size(), sentCount, validAttachments.size(), failedEmails, responseMessage);
    }

    private void sendEmail(
            String to,
            String subject,
            String body,
            String htmlBody,
            List<MultipartFile> attachments
    ) throws MessagingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(
                mimeMessage,
                MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                "UTF-8"
        );

        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject(subject);

        if (htmlBody != null && !htmlBody.isBlank()) {
            helper.setText(body, professionalTemplate(subject, htmlBody));
        } else {
            helper.setText(body, false);
        }

        for (MultipartFile attachment : attachments) {
            String filename = attachment.getOriginalFilename();
            if (filename == null || filename.isBlank()) {
                filename = "attachment";
            }

            try {
                String contentType = attachment.getContentType();
                if (contentType == null || contentType.isBlank()) {
                    contentType = "application/octet-stream";
                }
                helper.addAttachment(filename, new ByteArrayResource(attachment.getBytes()), contentType);
            } catch (Exception exception) {
                throw new MessagingException("Could not attach " + filename, exception);
            }
        }

        mailSender.send(mimeMessage);
    }

    private List<MultipartFile> validAttachments(MultipartFile[] attachments) {
        List<MultipartFile> validAttachments = new ArrayList<>();
        if (attachments == null || attachments.length == 0) {
            return validAttachments;
        }

        for (MultipartFile attachment : attachments) {
            if (attachment != null && !attachment.isEmpty()) {
                validAttachments.add(attachment);
            }
        }

        return validAttachments;
    }

    private String professionalTemplate(String subject, String bodyHtml) {
        return """
                <!doctype html>
                <html>
                  <body style="margin:0;padding:0;background:#f4f7f6;font-family:Arial,Helvetica,sans-serif;color:#1f2933;">
                    <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="background:#f4f7f6;padding:28px 0;">
                      <tr>
                        <td align="center">
                          <table role="presentation" width="640" cellspacing="0" cellpadding="0" style="width:640px;max-width:94%%;background:#ffffff;border:1px solid #dfe7e4;border-radius:8px;overflow:hidden;">
                            <tr>
                              <td style="background:#0f7a63;color:#ffffff;padding:20px 28px;font-size:20px;font-weight:700;">
                                %s
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:28px;font-size:15px;line-height:1.7;color:#263632;">
                                %s
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:18px 28px;background:#f7faf9;border-top:1px solid #e2ebe7;color:#667a75;font-size:12px;line-height:1.5;">
                                Resume and supporting documents are attached for review.
                              </td>
                            </tr>
                          </table>
                        </td>
                      </tr>
                    </table>
                  </body>
                </html>
                """.formatted(escapeHtml(subject), bodyHtml);
    }

    private String escapeHtml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String rootMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null) {
            current = current.getCause();
        }

        String message = current.getMessage();
        if (message == null || message.isBlank()) {
            return current.getClass().getSimpleName();
        }

        return message;
    }
}
