package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @Test
    void sendPasswordEmail_ShouldBuildMessageAndCallSender() {

        String to = "user@example.com";
        String password = "TmpP@ss-123";

        emailService.sendPasswordEmail(to, password);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertArrayEquals(new String[]{to}, msg.getTo());
        assertEquals("Your temporary password", msg.getSubject());
        assertEquals("Hello! Your temporary password at UniversitySchedule is: " + password,
                msg.getText());
        assertEquals("email@gmail.com", msg.getFrom());
    }

    @Test
    void sendPasswordEmail_ShouldPropagateMailException() {

        String to = "user@example.com";
        String password = "pass";
        doThrow(new MailSendException("SMTP error")).when(mailSender).send(any(SimpleMailMessage.class));

        assertThrows(MailSendException.class, () -> emailService.sendPasswordEmail(to, password));
        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
