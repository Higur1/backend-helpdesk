package io.github.higur.helpdesk.service.mail;

public interface EmailService {
    void send(String to, String subject, String body);
}
