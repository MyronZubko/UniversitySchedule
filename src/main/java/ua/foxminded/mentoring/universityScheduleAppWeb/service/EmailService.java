package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordEmail(String to, String password){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Your temporary password");
        message.setText("Hello! Your temporary password at UniversitySchedule is: " + password);
        message.setFrom("email@gmail.com");

        mailSender.send(message);
    }
}
