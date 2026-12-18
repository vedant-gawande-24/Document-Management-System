package com.document.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class MailConfig {
    private static final Logger log = LoggerFactory.getLogger(MailConfig.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public void sendShareNotification(String toEmail, String docTitle, String shareLink, String sharedBy) {
        if (mailSender == null) {
            log.info("MailSender not configured; skipping share email to {}", toEmail);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(toEmail);
            msg.setSubject("DOCMANAGER: Document Shared With You — " + docTitle);
            msg.setText(sharedBy + " shared " + docTitle + " with you via DOCMANAGER.\n\n"
                    + "Access Link: " + shareLink + "\n\n"
                    + "If you did not expect this document, you may ignore this email.");
            mailSender.send(msg);
        } catch (Exception ex) {
            log.warn("Could not dispatch share notification email to {}: {}", toEmail, ex.getMessage());
        }
    }
}
