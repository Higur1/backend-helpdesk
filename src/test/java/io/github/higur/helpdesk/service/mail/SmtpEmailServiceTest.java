package io.github.higur.helpdesk.service.mail;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class SmtpEmailServiceTest {

    @InjectMocks
    private SmtpEmailService emailService;

    @Mock
    private JavaMailSender mailSender;

    @Test
    void sendBuildsMessageWithConfiguredFrom() {
        ReflectionTestUtils.setField(emailService, "from", "no-reply@helpdesk.local");

        emailService.send("customer@email.com", "Reset your password", "Use this link");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        SimpleMailMessage message = captor.getValue();
        assertEquals("no-reply@helpdesk.local", message.getFrom());
        assertArrayEquals(new String[]{"customer@email.com"}, message.getTo());
        assertEquals("Reset your password", message.getSubject());
        assertEquals("Use this link", message.getText());
    }
}
